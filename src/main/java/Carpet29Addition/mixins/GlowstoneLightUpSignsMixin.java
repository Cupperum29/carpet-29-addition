package Carpet29Addition.mixins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
//? if >=26.3{
import net.minecraft.world.level.block.entity.SignTextSlot;
//?}
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
//? if >1.21.8
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static Carpet29Addition.RegistrationRules.glowstoneDustLightUpSigns;

@Mixin(SignBlock.class)
public class GlowstoneLightUpSignsMixin implements SignApplicator
{
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    public void useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir)
    {
        //这五句判断合起来会被编译器误判恒为true，所以我就全分开写了
        if (!glowstoneDustLightUpSigns) return;
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!(level.getBlockEntity(pos) instanceof SignBlockEntity sign)) return;
        if (sign.isWaxed()) return;
        if (((SignBlock) (Object) this).otherPlayerIsEditingSign(player, sign)) return;
        if(itemStack.is(Items.GLOWSTONE_DUST))
        {
            //? if >=26.3{
            SignTextSlot slot = sign.getSlotPlayerIsFacing(player);
            if(this.canApplyToSign(sign.getText(slot), itemStack, player) && this.tryApplyToSign(serverLevel, sign, slot, itemStack, player))
            {
                sign.executeClickCommandsIfPresent(serverLevel, player, pos, slot);
            //?}else{
            /*boolean isFrontText = sign.isFacingFrontText(player);
            if (this.canApplyToSign(sign.getText(isFrontText)
                    //? if >= 26.1
                    , itemStack
                    , player) && this.tryApplyToSign(serverLevel, sign, isFrontText
                    //? if >= 26.1
                    , itemStack
                    , player))
            {
                //? if > 1.21.4
                sign.executeClickCommandsIfPresent(serverLevel, player, pos, isFrontText);
                //? else
                //sign.executeClickCommandsIfPresent(player, level, pos, isFrontText);
            *///?}
                player.awardStat(Stats.ITEM_USED.get(itemStack.getItem()));
                serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, sign.getBlockPos(), GameEvent.Context.of(player, sign.getBlockState()));
                itemStack.consume(1, player);
                //? if >= 1.21.4
                cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
                //? else
                //cir.setReturnValue(InteractionResult.SUCCESS);
            }
            //? if >= 1.21.4
            else cir.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);//第二次点击的结果
            //? else
            //else cir.setReturnValue(InteractionResult.SUCCESS_NO_ITEM_USED);
        }
    }
    //? if>=26.3{
    @Override
    public boolean tryApplyToSign(@NonNull Level level, @NonNull SignBlockEntity sign, @NonNull SignTextSlot slot, @NonNull ItemStack item, @NonNull Player player)
    {
        if (sign.updateText(text -> text.withGlowingText(true), slot))
        {
            level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else return false;
    }
    //?}else{
    /*//? if >=26.1{
    @Override
    public boolean tryApplyToSign(@NonNull Level level, @NonNull SignBlockEntity sign, boolean isFrontText, @NonNull ItemStack item, @NonNull Player player)
    {
        if (sign.updateText((text) -> text.setHasGlowingText(true), isFrontText))
        {
            level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else return false;
    }
    //? }else{
    /^@Override
    //? if >1.21.8
    public boolean tryApplyToSign(@NonNull Level level, @NonNull SignBlockEntity sign, boolean isFrontText, @NonNull Player player)
    //? else
    //public boolean tryApplyToSign(Level level, SignBlockEntity sign, boolean isFrontText, Player player)
    {
        if (sign.updateText((text) -> text.setHasGlowingText(true), isFrontText))
        {
            level.playSound(null, sign.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
            return true;
        } else return false;
    }
    ^///? }
    *///?}
}
