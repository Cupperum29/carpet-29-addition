package Carpet29Addition.mixins.vaultNoCooldown;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.VaultBlock;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static Carpet29Addition.RegistrationRules.vaultNoCooldown;

@Mixin(VaultBlock.class)
public abstract class VaultNoCooldownVaultBlockMixin
{
    @ModifyReturnValue(method = "useItemOn", at = @At("RETURN"))
    private InteractionResult useItemOn(InteractionResult original)
    {return vaultNoCooldown ? InteractionResult.SUCCESS_SERVER : original;}
}
