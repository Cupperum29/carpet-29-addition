package carpet29Addition.mixins;

import java.util.List;

import com.google.common.collect.ImmutableList;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;

import net.minecraft.sounds.SoundEvents;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockTransformers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static carpet29Addition.registeringRules.shovelRightClickToDirt;

/*
想要铲子右键土径变成泥土
要修改的类是transformBlock方法，要往里面加一个土径变泥土的转换逻辑，并且要限制是玩家拿着铲子右键
*/

@Mixin(BlockTransformer.class)
public class shovelRightClickToDirtMixin
{
    @Unique
    private static BlockTransformer carpet29Addition$dirtPathTransformer;

    //土径变泥土的转换逻辑
    @Unique
    private static BlockTransformer carpet29Addition$dirtPathTransformer()
    {
        if (carpet29Addition$dirtPathTransformer == null)
        {
            carpet29Addition$dirtPathTransformer = new BlockTransformer
                    (
                            ImmutableList.of
                                    (
                                            BlockTransformer.BlockTransformData.builder
                                                            (
                                                                    BlockPredicate.matchesBlocks(Blocks.DIRT_PATH), //当前方块为土径
                                                                    Blocks.DIRT //目标方块是泥土
                                                            )
                                                    .sound(SoundEvents.SHOVEL_FLATTEN) //播放铲子铲平音效
                                                    .disallowedFaces(List.of(Direction.DOWN)) //底部右键不生效
                                                    .build() //转化
                                    )
                    );
        }
        return carpet29Addition$dirtPathTransformer;
    }
    //判断触发条件，也就是玩家拿着铲子对着右键
    @Inject
            (
                    method = "transformBlock",
                    at = @At("HEAD"),
                    cancellable = true
            )
    private void carpet29Addition$shovelDirtPathToDirt(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir)
    {
        if (!shovelRightClickToDirt) {return;}//检测规则启动
        BlockTransformer rule = carpet29Addition$dirtPathTransformer();
        if ((Object) this == rule) {return;}//防止自己调自己时无限递归
        ItemStack stack = context.getItemInHand(); //获取主手物品
        Holder<BlockTransformer> transformer = stack.get(DataComponents.BLOCK_TRANSFORMER);
        if (transformer == null || !transformer.is(BlockTransformers.SHOVEL)) {return;}//检测铲子
        Player player = context.getPlayer();
        if (
                player != null //检测玩家
                && context.getHand() == InteractionHand.MAIN_HAND//检测住主手
                && player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS)//检测副手有攻击能力（就是空的意思）
                && !player.isSecondaryUseActive()//检测shift
           )//排除玩家下蹲时右键土径的情况
        {return;}
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.DIRT_PATH)) {return;}//检测土径
        cir.setReturnValue(rule.transformBlock(context)); //走原版的逻辑
    }
}