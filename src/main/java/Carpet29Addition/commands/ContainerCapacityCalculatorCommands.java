package Carpet29Addition.commands;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.network.registration.LitematicaSelectionArea;
import Carpet29Addition.utils.CommandRegistrar;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

import java.util.*;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
//? if < 26.4{
import static net.minecraft.commands.SharedSuggestionProvider.suggest;
//?}else{
/*import static net.minecraft.commands.suggestions.SuggestLiteralString.suggestLiteral;
*///?}


/*   实现功能：计算容器容量
*    两个模式：潜影盒模式和非盒模式
*    盒模式：先计算出范围内有多少个容器槽位，相当于有多少个盒子，再计算出盒子的容量
*    散货模式：直接计算出容器的容量
*    注意：1.不同类型的堆叠物品在槽位中能存放的数量不同，
*         例如，64堆叠一个槽位最多放64个，16堆叠一个槽位最多放16个，8堆叠一个槽位最多放8个，不可堆叠一个槽位只能放1个
*         2.盒子中不能装盒子，所以潜影盒模式中要把盒子排除！！！！！！！！！！！
*         3.inventory_size会把大箱子当成54，然后如果直接按坐标遍历，会导致槽位重复计算
*    有两个方法
*        （用方法2）
*        1. 直接一张写死每种容器的槽位数量，
*           例如建一个final hashmap，key是容器类型，value是容器的槽位数量，
*           从世界获取方块的种类，然后统计hashmap中每个key对应的容器类型的总数
*           后直接根据hashmap的key对应的value计算出范围内的槽位总数
*        2. 逐个解析容器的槽位数量，每个坐标做判断是否为容器（两个箱子相连形成的大箱子是否重复计算？会！）
*           然后取其槽位数量（可能会获取到实体（例如漏斗矿车和运输矿车）的槽位数量？），最后相加得到总和
*           tips：要排除实体，要排除大箱子，只算小箱子
*   指令：
*     非盒模式：/containerCapacityCalculator <from> <to> ?<stack_size> -> 计算当前范围容器内能装多少散装物品
*     潜影盒模式：/containerCapacityCalculator <from> <to> ?<stack_size> shulker-> 计算当前范围容器内能装多少盒装物品
*     无stack_size则默认64堆叠的物品
*     输入litematica自动将两个角点构成的区域替换成投影的选区
* */
public class ContainerCapacityCalculatorCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> containerCapacityCalculatorCommand = literal("containerCapacityCalculator")
                .requires
                        (c
                                -> RegistrationRules.containerCapacityCalculator//需要规则开启
                                && Requires.canUse(c)//有作弊权限的玩家和命令方块以及命令方块、控制台能用
                        );
        //手动输入坐标
        containerCapacityCalculatorCommand
                .then(
                        argument("from", BlockPosArgument.blockPos())//角点1
                                .then(
                                        argument("to", BlockPosArgument.blockPos())//角点2
                                                .then(argument("stack_size", IntegerArgumentType.integer())//堆叠数量
                                                           .suggests(
                                                                   //? if < 26.4{
                                                                   (_, suggestionsBuilder)
                                                                    -> suggest(Arrays.stream(new String[]{"1", "16", "64"}), suggestionsBuilder)//只建议，验证得在execute中
                                                                    //?}else{
                                                                   /*suggestLiteral("1", "16", "64")
                                                                    /^^/*///?}
                                                                    ).executes(
                                                                        c
                                                                                -> getCapacity(
                                                                                         c.getSource(),//命令源，用于播报和获取维度
                                                                                                        //用getLoadedBlockPos方法可以检查坐标所在的区块是否被加载
                                                                                         BlockPosArgument.getLoadedBlockPos(c, "from"), //角点1
                                                                                         BlockPosArgument.getLoadedBlockPos(c, "to"), //角点2
                                                                                         c.getArgument("stack_size", Integer.class),//物品是不可堆叠，16还是64堆叠
                                                                                         false //潜影盒模式为否
                                                                                         )
                                                                             ).then(literal("shulker").executes
                                                                        (c
                                                                        -> getCapacity(
                                                                        c.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                        c.getArgument("stack_size", Integer.class),
                                                                        true //潜影盒模式为是
                                                                        )
                                                                ))
                                                    )
                                                //没输入堆叠数量，默认64堆叠
                                                .executes(c
                                                        -> getCapacity
                                                                (
                                                                c.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                64,
                                                                false //潜影盒模式为否
                                                                )
                                                          )
                                                .then(literal("shulker").executes(c
                                                                -> getCapacity(
                                                                c.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                64,
                                                                true //潜影盒模式为是
                                                        )
                                                ))
                                )
                );
            containerCapacityCalculatorCommand
                    .then
                            (
                                    literal("litematica")
                                            .requires(Requires::opCanUse)
                                            .executes(c
                                                    -> getCapacityLitematicaArea(c.getSource(), 64, false) //潜影盒模式为否
                                            )
                                            .then(literal("shulker").executes(c
                                                            -> getCapacityLitematicaArea(c.getSource(), 64, true) //潜影盒模式为是
                                                    ))
                                            .then(argument("stack_size", IntegerArgumentType.integer())//堆叠数量
                                                    .suggests(
                                                            //? if < 26.4{
                                                            (_, suggestionsBuilder)
                                                            -> suggest(Arrays.stream(new String[]{"1", "16", "64"}), suggestionsBuilder)//只建议，验证得在execute中
                                                            //?}else{
                                                            /*suggestLiteral("1", "16", "64")
                                                            *///?}
                                                    ).executes(c
                                                            -> getCapacityLitematicaArea(c.getSource(), c.getArgument("stack_size", Integer.class), false //潜影盒模式为否
                                                            )
                                                    ).then(literal("shulker").executes(c
                                                            -> getCapacityLitematicaArea(c.getSource(), c.getArgument("stack_size", Integer.class), true //潜影盒模式为是
                                                            )
                                                    ))
                                            )
                            );
        dispatcher.register(containerCapacityCalculatorCommand);
    }

    private static final Set<Integer> legalStackSize = Set.of(1, 16, 64);//合法的堆叠数量
    private static final SimpleCommandExceptionType illegalStackSizeException = new SimpleCommandExceptionType(Component.literal("堆叠数量只能是1、16、64！"));

    public void stackSizeValidator (int stackSize) throws CommandSyntaxException
    {if (!legalStackSize.contains(stackSize))throw illegalStackSizeException.create();}

    //只统计当前方块的槽位数量，不统计实体的槽位，并且让大箱子只返回27而不是54，避免重复计算
    public int getBlockInventorySize(CommandSourceStack source, BlockPos pos, boolean shulker)
    {
//        if(Shulker)return 0;     woc我在写什么？？？？？？？应该是shulker模式下不统计shulker的槽位，因为盒子没法套盒子
        BlockEntity be = source.getLevel().getBlockEntity(pos);
        if(shulker && be instanceof ShulkerBoxBlockEntity)
        {
            return 0;
        }
        if (be instanceof Container container)
        {
            return container.getContainerSize();
        }
        return 0;//都不是就不统计，都为0
    }

    //统计范围内所有容器的槽位数量
    public int getTotalInventorySize(CommandSourceStack source, BlockPos posFrom, BlockPos posTo, boolean shulker)
    {
        //将角点转化成矩形区域，给两个角点的xyz分别取大和取小，得到顺序固定的两个坐标，pos1为小，pos2为大
        //方便从小到大遍历
        int[] pos1 = new int[]
                {
                        Math.min(posFrom.getX(),posTo.getX()),
                        Math.min(posFrom.getY(), posTo.getY()),
                        Math.min(posFrom.getZ(), posTo.getZ())
                };
        int[] pos2 = new int[]
                {
                        Math.max(posFrom.getX(), posTo.getX()),
                        Math.max(posFrom.getY(), posTo.getY()),
                        Math.max(posFrom.getZ(), posTo.getZ())
                };
        //遍历矩形区域，判断每个坐标是否为容器，是则取其槽位数量，否则取0
        int totalInventorySize = 0;
        for (int x = pos1[0]; x <= pos2[0]; x++)//三个for循环，分别遍历x、y、z轴，获取槽位数
        {
            for (int y = pos1[1]; y <= pos2[1]; y++)
            {
                for (int z = pos1[2]; z <= pos2[2]; z++)
                {
                    totalInventorySize += getBlockInventorySize(source, new BlockPos(x, y, z), shulker);
                }
            }
        }
        return totalInventorySize;
    }
    //指令方法，计算范围内所有容器的容量总和，考虑堆叠数量和是否为潜影盒模式
    public int getCapacity(CommandSourceStack source, BlockPos posFrom, BlockPos posTo, int stackSize, boolean shulker) throws CommandSyntaxException {
        stackSizeValidator(stackSize);
        long totalCapacity = (long) getTotalInventorySize(source, posFrom, posTo, shulker)
                            * stackSize
                            * (shulker ? ShulkerBoxBlockEntity.CONTAINER_SIZE : 1);//三元表达式true在前false在后
        source.sendSuccess(() ->
                (
                        totalCapacity > 0  //为0则说明范围内没有容器
                        ?
                        Component.literal("范围内所有容器的容量总和为").withStyle(ChatFormatting.WHITE)
                        .append(Component.literal(String.valueOf(totalCapacity)).withStyle(ChatFormatting.GOLD))
                        .append(Component.literal("（" + stackSize + "）").withStyle(ChatFormatting.GOLD))
                        :
                        Component.literal("范围内没有可用容器！")
                        .withStyle(ChatFormatting.RED)
                )
                ,false);//false表示不给所有的op播报，只给命令源和控制台播报
        return 1;
    }
    public int getCapacityLitematicaArea(CommandSourceStack source, int stackSize, boolean shulker) throws CommandSyntaxException
    {
        stackSizeValidator(stackSize);
        ServerPlayer player = source.getPlayerOrException();//这里不用管异常，因为指令的litematica字段已经限制了只有玩家能用
        if(!ServerPlayNetworking.canSend(player, LitematicaSelectionArea.REQUEST_POS))
        {
            source.sendFailure(Component.literal("安装投影模组后方可使用该指令！").withStyle(ChatFormatting.RED));
            return 0;
        }
        ServerPlayNetworking.send(player, new LitematicaSelectionArea.RequestPosPayload(ContainerCapacityCalculatorCommands.class.getSimpleName()));//发包告诉客户端我要你投影选区的两个角点
        //把指令的参数存好，等客户端发回来再计算
        PENDING.put(player.getUUID(), new Pending(stackSize, shulker));//.put()是直接替换value
        //这里只发包不进行计算，不然只会计算第一个发包的玩家给的数据
        return 1;
    }
    //把指令的参数存好，等客户端发回来再计算
    public record Pending(int stackSize, boolean shulker) {}
    //指令的参数区分玩家
    public static final Map<UUID, Pending> PENDING = new HashMap<>();
    //由LitematicaSelectionArea#registerServerReceivers回调：客户端把投影选区的角点发回来了，
    //取出指令发包时暂存在PENDING里的参数（stackSize和shulker），完成容量计算
    public static void finishCapacityCalc(ServerPlayer player, BlockPos pos1, BlockPos pos2) throws CommandSyntaxException
    {
        Pending pending = PENDING.remove(player.getUUID());
        if (pending == null) return;
        //这里的player是SeverPlayer类，方法需要CommandSourceStack类，要用createCommandSourceStack()把SeverPlayer类转换为CommandSourceStack类
        new ContainerCapacityCalculatorCommands().getCapacity
                (
                        player.createCommandSourceStack(),
                        pos1,
                        pos2,
                        pending.stackSize(),
                        pending.shulker()
                );
    }
}