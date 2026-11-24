package carpet29Addition.helpers;

import carpet.CarpetSettings;
import carpet29Addition.registeringRules;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Map;

public class CoralConvert
{

//死活转换
    public static boolean DeadAliveConvertCreative(BlockState instance, Level level, Player player, BlockHitResult blockHitResult)
    {
        //排除非创造玩家、非空手的玩家和规则未开启的情况
        if(!player.isCreative() || !registeringRules.SwitchBetweenLiveAndDeadCorals || !player.getMainHandItem().isEmpty()){return false;}
        boolean previousSkipUpdates = CarpetSettings.impendingFillSkipUpdates.get();//Carpet自己也会在useItemOn期间设置这个标志，先记住原值
        CarpetSettings.impendingFillSkipUpdates.set(true);//转换期间抑制更新
        boolean result = DeadAlive(instance, level, blockHitResult);
        CarpetSettings.impendingFillSkipUpdates.set(previousSkipUpdates);//还原成进入前的值，避免影响原版交互流程
        return result;
    }
    public static boolean DeadAlive(BlockState state, Level level, BlockHitResult hit)
    {
        Block block = state.getBlock();
        BlockPos pos = hit.getBlockPos();
        //珊瑚块死活转换表
        final Map<Block, Block> coralBlocksDeadAlive = Map.ofEntries
                (
                        Map.entry(Blocks.TUBE_CORAL_BLOCK, Blocks.DEAD_TUBE_CORAL_BLOCK),
                        Map.entry(Blocks.BRAIN_CORAL_BLOCK, Blocks.DEAD_BRAIN_CORAL_BLOCK),
                        Map.entry(Blocks.BUBBLE_CORAL_BLOCK, Blocks.DEAD_BUBBLE_CORAL_BLOCK),
                        Map.entry(Blocks.FIRE_CORAL_BLOCK, Blocks.DEAD_FIRE_CORAL_BLOCK),
                        Map.entry(Blocks.HORN_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL_BLOCK),
                        Map.entry(Blocks.DEAD_FIRE_CORAL_BLOCK, Blocks.FIRE_CORAL_BLOCK),
                        Map.entry(Blocks.DEAD_BUBBLE_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK),
                        Map.entry(Blocks.DEAD_BRAIN_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK),
                        Map.entry(Blocks.DEAD_TUBE_CORAL_BLOCK, Blocks.TUBE_CORAL_BLOCK),
                        Map.entry(Blocks.DEAD_HORN_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK)
                );
        //珊瑚植物死活转换表（Map.of最多10个参数，也就是5对键值对，下面不能直接一直写下去，得用Map.entry()）
        final Map<Block, Block> coralPlantsDeadAlive = Map.ofEntries
                (
                        //活珊瑚转死珊瑚
                        Map.entry(Blocks.TUBE_CORAL, Blocks.DEAD_TUBE_CORAL),
                        Map.entry(Blocks.BRAIN_CORAL, Blocks.DEAD_BRAIN_CORAL),
                        Map.entry(Blocks.BUBBLE_CORAL, Blocks.DEAD_BUBBLE_CORAL),
                        Map.entry(Blocks.FIRE_CORAL, Blocks.DEAD_FIRE_CORAL),
                        Map.entry(Blocks.HORN_CORAL, Blocks.DEAD_HORN_CORAL),
                        //死珊瑚转活珊瑚
                        Map.entry(Blocks.DEAD_FIRE_CORAL, Blocks.FIRE_CORAL),
                        Map.entry(Blocks.DEAD_BUBBLE_CORAL, Blocks.BUBBLE_CORAL),
                        Map.entry(Blocks.DEAD_BRAIN_CORAL, Blocks.BRAIN_CORAL),
                        Map.entry(Blocks.DEAD_TUBE_CORAL, Blocks.TUBE_CORAL),
                        Map.entry(Blocks.DEAD_HORN_CORAL, Blocks.HORN_CORAL),
                        //活珊瑚扇转死珊瑚扇
                        Map.entry(Blocks.TUBE_CORAL_FAN, Blocks.DEAD_TUBE_CORAL_FAN),
                        Map.entry(Blocks.BRAIN_CORAL_FAN, Blocks.DEAD_BRAIN_CORAL_FAN),
                        Map.entry(Blocks.BUBBLE_CORAL_FAN, Blocks.DEAD_BUBBLE_CORAL_FAN),
                        Map.entry(Blocks.FIRE_CORAL_FAN, Blocks.DEAD_FIRE_CORAL_FAN),
                        Map.entry(Blocks.HORN_CORAL_FAN, Blocks.DEAD_HORN_CORAL_FAN),
                        //死珊瑚扇转活珊瑚扇
                        Map.entry(Blocks.DEAD_FIRE_CORAL_FAN, Blocks.FIRE_CORAL_FAN),
                        Map.entry(Blocks.DEAD_BUBBLE_CORAL_FAN, Blocks.BUBBLE_CORAL_FAN),
                        Map.entry(Blocks.DEAD_BRAIN_CORAL_FAN, Blocks.BRAIN_CORAL_FAN),
                        Map.entry(Blocks.DEAD_TUBE_CORAL_FAN, Blocks.TUBE_CORAL_FAN),
                        Map.entry(Blocks.DEAD_HORN_CORAL_FAN, Blocks.HORN_CORAL_FAN),
                        //活珊瑚墙扇转死珊瑚墙扇
                        Map.entry(Blocks.TUBE_CORAL_WALL_FAN, Blocks.DEAD_TUBE_CORAL_WALL_FAN),
                        Map.entry(Blocks.BRAIN_CORAL_WALL_FAN, Blocks.DEAD_BRAIN_CORAL_WALL_FAN),
                        Map.entry(Blocks.BUBBLE_CORAL_WALL_FAN, Blocks.DEAD_BUBBLE_CORAL_WALL_FAN),
                        Map.entry(Blocks.FIRE_CORAL_WALL_FAN, Blocks.DEAD_FIRE_CORAL_WALL_FAN),
                        Map.entry(Blocks.HORN_CORAL_WALL_FAN, Blocks.DEAD_HORN_CORAL_WALL_FAN),
                        //死珊瑚墙扇转活珊瑚墙扇
                        Map.entry(Blocks.DEAD_FIRE_CORAL_WALL_FAN, Blocks.FIRE_CORAL_WALL_FAN),
                        Map.entry(Blocks.DEAD_BUBBLE_CORAL_WALL_FAN, Blocks.BUBBLE_CORAL_WALL_FAN),
                        Map.entry(Blocks.DEAD_BRAIN_CORAL_WALL_FAN, Blocks.BRAIN_CORAL_WALL_FAN),
                        Map.entry(Blocks.DEAD_TUBE_CORAL_WALL_FAN, Blocks.TUBE_CORAL_WALL_FAN),
                        Map.entry(Blocks.DEAD_HORN_CORAL_WALL_FAN, Blocks.HORN_CORAL_WALL_FAN)
                );
        //先查珊瑚块的表，查不到再查珊瑚植物的表，都查不到说明不是珊瑚，直接退出
        //注意：失活的珊瑚块注册时是普通Block，不是CoralBlock，所以这里不能用instanceof判断
        Block newBlock = coralBlocksDeadAlive.get(block);
        if(newBlock == null)
        {
              newBlock = coralPlantsDeadAlive.get(block);
        }
        if(newBlock == null){return false;}
        //以新方块的默认状态为底，把原状态里的属性（WATERLOGGED、FACING等）尽量照抄过来
        BlockState newState = newBlock.defaultBlockState().withPropertiesOf(state);
        level.setBlock(pos, newState, Block.UPDATE_CLIENTS); //只同步客户端，不引发邻居更新
        level.setBlocksDirty(pos, state, newState);
        return true;
    }

}