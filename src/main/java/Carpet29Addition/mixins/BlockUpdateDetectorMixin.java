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

*/
@Mixin(BlockBehaviour.BlockStateBase.class)
public class BlockUpdateDetectorMixin
{
    @Unique
    //long[] = {gametick,time,cycle}，数组里依次存储游戏刻、该游戏刻的更新次数和距离上次更新的间隔，播报/播报失败完就清除（绑定链：维度→坐标→游戏刻→当前游戏刻的更新次数&更新间隔）
    private static final Map<ResourceKey<Level>, HashMap<BlockPos, Long[]>> broadcastDataExceptTotal = new HashMap<>();
    @Unique
    //存储当前维度当前坐标的总更新次数（绑定链：维度→坐标→当前坐标的总更新次数）
    private static final Map<ResourceKey<Level>, HashMap<BlockPos, Long>> totalUpdateTimes = new HashMap<>();
    @Unique
    long oldGameTick = 0;//上一次的游戏刻
    @Inject(method = "handleNeighborChanged", at = @At("HEAD"))
    private void DetectNCUpdates(Level level, BlockPos pos, Block block, Orientation orientation, boolean movedByPiston, CallbackInfo ci)
    {
        if(!RegistrationRules.NCUpdateDetector)//规则关闭则清空map
        {
            if(!broadcastDataExceptTotal.isEmpty())broadcastDataExceptTotal.clear();//玩家可能在看到播报消息后关掉规则，因此必须考虑到这个情况
            if(!totalUpdateTimes.isEmpty())totalUpdateTimes.clear();
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) return;//排除客户端，否则会运行两次
        long newGameTick = level.getGameTime();//获取当前游戏刻
        long time=0;//更新次数
        long cycle;//更新周期
        ResourceKey<Level> dimension = level.dimension();//获取当前所在的维度
        HashMap<BlockPos, Long[]> broadcastDataLevel = broadcastDataExceptTotal.computeIfAbsent(dimension, k -> new HashMap<>());//获取存储的当前维度的当前坐标的{gametick,time,cycle}，第一次取时为null
        Long total =totalUpdateTimes.computeIfAbsent(dimension, k -> new HashMap<>()).getOrDefault(pos, 0L);//获取存储的当前维度的当前坐标的总更新次数，第一次取时为0
        /*
        要实现：
               1.若非羊毛，则清空当前维度该羊毛坐标的{gametick,time,cycle}和总更新次数
               1.更新次数+1
               2.若为不同游戏刻，则计算周期，将更新次数加进更新总次数中，并且存储好当前维度当前坐标的{gametick,time,cycle}，而后播报给一定范围内的玩家
        */
        if(WoolTool.getWoolColorAtPosition(level, pos) == null)//若非羊毛，则清空当前维度该羊毛坐标的{gametick,time,cycle}和总更新次数
        {
            broadcastDataLevel.remove(pos);
            totalUpdateTimes.get(dimension).remove(pos);
            return;
        }
        time++;//累加更新次数
        if(oldGameTick ==0){oldGameTick = newGameTick;}
        if(oldGameTick != newGameTick)
        {
            total=total+time;//把次数加给总数
            cycle = newGameTick - oldGameTick;//计算周期
            oldGameTick = newGameTick;//将上一次更新的游戏刻更新为当前游戏刻，以供下次使用
            //把{gametick,time,cycle}赋给当前维度当前坐标
            broadcastDataLevel.put(pos, new Long[]{newGameTick, time, cycle});
            //把当前维度当前坐标的总更新次数赋给当前维度当前坐标
            totalUpdateTimes.get(dimension).put(pos, total);
        }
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
/*        忘了给数据绑定到坐标和维度上了，wssb，全都重写
          if(!RegistrationRules.NCUpdateDetector)//需要规则开启
        {
            everyGameTick.clear();
            everyGameTickDimension.clear();
            oldGameTick = 0;
            newGameTick = 0;这个一直有赋值所以不用清
            time = 0;
            total = 0;
            cycle = 0;
            return;
        }
        if (!(level instanceof ServerLevel serverLevel)) return;//只在服务器端运行，否则会运行两次
        if (WoolTool.getWoolColorAtPosition(level, pos) == null)//检测羊毛
        {
            everyGameTick.remove(level.dimension());
            return;
        }
        newGameTick = level.getGameTime();
        time++;
        if(oldGameTick != newGameTick)
        {
            total=total+time;
            cycle = newGameTick - oldGameTick;
            oldGameTick = newGameTick;
            everyGameTickDimension.put(pos, total);
            everyGameTick.put(level.dimension(), everyGameTickDimension);
            Component message = Messenger.c
                    (
                            "y " + newGameTick + "gt",
                            "gi " + ",",
                            "l " + "[" + pos.toString() + "]",
                            "gi " + ",",
                            "w  NC",
                            Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.update").withStyle(ChatFormatting.WHITE),
                            "wb " + time,
                            Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.time").withStyle(ChatFormatting.WHITE),
                            "gi " + ",",
                            Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.total").withStyle(ChatFormatting.WHITE),
                            "wb " + total,
                            Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.time").withStyle(ChatFormatting.WHITE),
                            "gi " + ",",
                            Component.translatable("Carpet29Addition.mixin.BlockUpdateDetectorMixin.message.cycle").withStyle(ChatFormatting.WHITE),
                            "w " + cycle + "gt"
                    );
            time = 0;//清空当前gt的更新次数
            int radius = 64;//球形播报半径
            //都加0.5得到方块中心坐标
            double x = pos.getX() + 0.5;
            double y = pos.getY() + 0.5;
            double z = pos.getZ() + 0.5;
            for(ServerPlayer player : serverLevel.players())
            {
                if(player.distanceToSqr(x, y, z) <= radius * radius)Messenger.m(player, message); //给一定范围内的玩家发送更新信息
            }
        }
        下面的写法感觉不太好，注释掉用于把有用的部分搬过来
        if(RegistrationRules.blockUpdateDetector)
        {
            Map<ResourceKey<Level>,Map<BlockPos,Long>> everyGameTick = new HashMap<>();//每个坐标被更新的总次数
              Map<BlockPos,Long> everyGameTickDimension = new HashMap<>();//每个坐标被更新的总次数
            DyeColor woolColor = WoolTool.getWoolColorAtPosition(level, pos); //获取当前世界当前坐标的羊毛颜色，不是羊毛就返回null
            if(woolColor != null) //更新的是任意羊毛
            {
                long newGameTck = level.getGameTime();//此次更新的游戏刻
                if(newGameTck == oldGameTck) //同一个游戏刻内的更新就让次数+1
                {
                    time++;
                }
                else //不同游戏刻内的更新就重置次数为1，用于下次的统计
                {
                    if(oldGameTck != 0)cycle = newGameTck - oldGameTck; //距上次更新的时间，第一次不计算
                    oldGameTck = newGameTck;
                    total=total+time+1;
                    time = 0;
                    Component NC = Component.literal
                            (
                                    "NC：gametick——" + newGameTck +
                                    "， position——" + pos +
                                    "（[" + pos.getX() + "," + pos.getY() + "," + pos.getZ() + "）" +
                                    "，time——" + cycle +
                                    "，total：" + time +
                                    "，cycle——" + cycle
                            );
                }

            }
            else
            {
                //不是羊毛就清掉当前坐标的更新次数
            }

        }

 */