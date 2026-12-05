package Carpet29Addition.mixins.vaultNoCooldown;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.vault.VaultServerData;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;
import java.util.UUID;

import static Carpet29Addition.RegistrationRules.vaultNoCooldown;

@Mixin(VaultServerData.class)
public class VaultNoCooldownVaultServerDataMixin
{
    @ModifyReturnValue(method = "hasRewardedPlayer", at = @At("RETURN"))
    //打通判定
    private boolean ignoreRewardedPlayer(boolean original) {return !vaultNoCooldown && original;}

    @Inject(method = "addToRewardedPlayers", at = @At("HEAD"), cancellable = true)
    //不往rewardedPlayers添加玩家
    private void addToRewardedPlayers(Player player, CallbackInfo ci) {if (vaultNoCooldown) ci.cancel();}

    //暂停所有动画冷却
    //弹出物品分为5波，每波都至少需要1gt，因此仍然有5gt的冷却，再加上unlocking阶段的1gt，总共6gt，搭配igny的‘瞬间宝库生成战利品规则’，可真正实现无冷却
    @Shadow private long stateUpdatingResumesAt;
    @Inject(method = "pauseStateUpdatingUntil", at = @At("HEAD"), cancellable = true)
    private void noPause(@SuppressWarnings("NameDoesntMatchTargetClass") long resumesAt, CallbackInfo ci)
    {
        if (vaultNoCooldown)
        {
            this.stateUpdatingResumesAt = 0;
            ci.cancel();
        }
    }
    //让getRewardedPlayers返回空Set，而不是直接清空Set
    //这样关掉规则后既能维持原来的冷却，又能在开启规则后无视冷却
    @ModifyReturnValue(method = "getRewardedPlayers", at = @At("RETURN"))
    private Set<UUID> ignoreRewarded(Set<UUID> original) {
        return vaultNoCooldown ? Set.of() : original;
    }
}

