package Carpet29Addition.mixins;

import carpet.patches.EntityPlayerMPFake;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import static Carpet29Addition.RegistrationRules.phantomIgnorePlayer;

@Mixin(targets = "net.minecraft.world.entity.monster.Phantom$PhantomSweepAttackGoal")
public class PhantomIgnorePlayerMixin
{
    @WrapOperation(method = "canContinueToUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;isCreative()Z"))
    private boolean attackOnlySurvivalFakePlayer(Player player, Operation<Boolean> original)
    {
        return original.call(player) || (phantomIgnorePlayer && !(player instanceof EntityPlayerMPFake && isSurvival(player)));
    }
    @Unique
    //判断玩家/假人是否为生存模式
    private static boolean isSurvival(Player player)
    {
        //? if > 1.21.4{
        return player.gameMode() == GameType.SURVIVAL;
        //?} else{
        /*if(player instanceof ServerPlayer serverPlayer)
        {
            return serverPlayer.gameMode.getGameModeForPlayer() == GameType.SURVIVAL;
        }
        return false;
        *///?}
    }
}