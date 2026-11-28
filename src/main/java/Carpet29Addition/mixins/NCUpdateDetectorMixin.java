package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;

import carpet.utils.Messenger;
import carpet.utils.WoolTool;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.redstone.Orientation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

/*方块更新检测器

  以羊毛为媒介，检测羊毛当前坐标是否有nc更新，如果有更新，就发送更新信息给玩家
  实现形式：往发出nc更新的方法的头部混入，先判断更新的方块是否为羊毛
  检测到羊毛就立刻发送更新信息给玩家；
  还是说每种颜色的羊毛分离，允许玩家根据颜色筛选，例如我只关注红色羊毛的更新，就只发送红色羊毛的更新信息（感觉可以借用地毯的/log）
  注意：不能以坐标来去重，否则一个坐标更新了多次，只会计数一次

  信息格式：
     NC：gametick——<gametick> position——<pos>（[x,y,z]） ?time——<time>，total：<total>，cycle——<cycle>
     即哪一游戏刻哪个坐标收到多少NC更新，总数多少，距离上次更新多少游戏刻
     第<gametick>游戏刻，<pos>NC更新了<time>次，总共<total>次，周期<cycle>gt
  因此需要将游戏刻、当前游戏刻的更新次数、更新周期和总的更新次数绑定到坐标上，而坐标在不同维度又互相独立，因此考虑嵌套HashMap
  每个维度每个坐标保存一个 long[4] = {当前统计的游戏刻, 该游戏刻的更新次数, 总更新次数, 上次播报的游戏刻}，
  播报后直接覆盖该游戏刻的数据而不是清除整个表，这样既保住了总数，也保住了下次计算周期需要的历史游戏刻

  清理内存：目前未加载区块的坐标，在其对应的两个map的值不会被清除，需要想办法清除
  /fill调用了net_minecraft_world_level_Level.class里的isLoaded()方法，可以判断当前坐标是否正在被加载，
  可以借助这个方法扫描所有不在加载区块的坐标，间隔一定时长，对所有位于卸载区块内的坐标的两个map中的key-value和嵌套map里的key-value进行清除
  还是说，在播报的时候，检测玩家是否在当前坐标附近，若不在，则清除当前维度该坐标对应的两个map中的key-value和嵌套map里的key-value
*/
@Mixin(BlockBehaviour.BlockStateBase.class)
public class NCUpdateDetectorMixin
{
    @Unique
    //绑定链：维度→坐标→{gametick,time,cycle}，数组里依次存储该坐标正在统计的游戏刻、该游戏刻的更新次数和距离上次更新的间隔
    private static final Map<ResourceKey<Level>, Map<BlockPos, long[]>> broadcastDataExceptTotal = new HashMap<>();
    @Unique
    //存储当前维度当前坐标的总更新次数（绑定链：维度→坐标→当前坐标的总更新次数）
    private static final Map<ResourceKey<Level>, Map<BlockPos, Long>> totalUpdateTimes = new HashMap<>();
    @Inject(method = "handleNeighborChanged", at = @At("HEAD"))
    private void DetectNCUpdates(Level level, BlockPos pos, Block block, Orientation orientation, boolean movedByPiston, CallbackInfo ci)
    {
        if (!(level instanceof ServerLevel serverLevel)) return;//排除客户端，否则会运行两次
        if(!RegistrationRules.NCUpdateDetector)//规则关闭则清空map
        {
            if(!broadcastDataExceptTotal.isEmpty())broadcastDataExceptTotal.clear();//玩家可能在看到播报消息后关掉规则，因此必须考虑到这个情况
            if(!totalUpdateTimes.isEmpty())totalUpdateTimes.clear();
            return;
        }
        long newGameTick = level.getGameTime();//获取当前游戏刻
        ResourceKey<Level> dimension = level.dimension();//获取当前所在的维度

        Map<BlockPos, long[]> broadcastDataLevel = broadcastDataExceptTotal
                .computeIfAbsent(dimension, k -> new HashMap<>());//获取或新建当前维度的pos -> {gametick,time,cycle}数组的Map
        Map<BlockPos, Long> totalUpdateTimesLevel = totalUpdateTimes
                .computeIfAbsent(dimension, k -> new HashMap<>());//获取或新建当前维度的pos -> 总更新次数的Map
        if(WoolTool.getWoolColorAtPosition(level, pos) == null)//若非羊毛，则清空当前维度该坐标的{gametick,time,cycle}和总更新次数
        {
            broadcastDataLevel.remove(pos);//删除当前维度该坐标的{gametick,time,cycle}
            totalUpdateTimesLevel.remove(pos);//删除当前维度该坐标的总更新次数
            return;
        }
        long[] arr = broadcastDataLevel.computeIfAbsent(pos, k -> new long[]{newGameTick, 0L, 0L});//当前维度当前坐标的{gametick,time,cycle}数组
        //该坐标首次收到NC更新
        if(arr[0] == newGameTick)//同一游戏刻，则累加更新次数
        {
            arr[1]++;
            return;
        }
        //下一游戏刻
        long total = totalUpdateTimesLevel.getOrDefault(pos, 0L) + arr[1];//把上一游戏刻的更新次数累加进总数
        totalUpdateTimesLevel.put(pos, total);//把当前维度当前坐标的总更新次数赋值给当前维度当前坐标
        arr[2] = newGameTick - arr[0];//获取周期
        BroadcastNCUpdates(serverLevel, pos, arr[1], arr[0], total, arr[2]);//播报给一定范围内的玩家
        arr[0] = newGameTick;//替换至新的游戏刻
        arr[1] = 1;//本次更新计入新游戏刻
    }
    @Unique
    private void BroadcastNCUpdates(ServerLevel level, BlockPos pos, long time, long gametick, long total, long cycle)
    {
        //输出格式
        Component message = Messenger.c
                (
                        "y " + gametick + "gt",
                        "gi " + ",",
                        "l " + "[" + pos.toShortString() + "]",
                        "gi " + ",",
                        "w  NC",
                        Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.update").withStyle(ChatFormatting.WHITE),
                        "wb " + time,
                        Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.time").withStyle(ChatFormatting.WHITE),
                        "gi " + ",",
                        Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.total").withStyle(ChatFormatting.WHITE),
                        "wb " + total,
                        Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.time").withStyle(ChatFormatting.WHITE),
                        cycle == 0 ? "" : "gi " + ",",
                        cycle == 0 ? "" : Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.cycle").withStyle(ChatFormatting.WHITE),
                        cycle == 0 ? "" : "w " + cycle + "gt"
                );
        int radius = RegistrationRules.NCUpdateDetectorBroadcastRadius;//球形播报半径
        //都加0.5得到方块中心坐标
        double x = pos.getX() + 0.5;
        double y = pos.getY() + 0.5;
        double z = pos.getZ() + 0.5;
        for(ServerPlayer player : level.players())
        {
            if(player.distanceToSqr(x, y, z) <= radius * radius)Messenger.m(player, message); //给一定范围内的玩家发送更新信息
        }
    }
}