package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VaultBlockEntity.Server.class)
public abstract class NoTrialKeyConsumptionMixin
{
    @WrapOperation
            (
                    method = "tryInsertKey",
                    at = @At
                            (
                                    value = "INVOKE",
                                    target = "Lnet/minecraft/world/item/ItemStack;consume(ILnet/minecraft/world/entity/LivingEntity;)V"
                            )
            )
    private static void noKeyConsumption(ItemStack stack, int amount, LivingEntity owner, Operation<Void> original)
    {
        if (!RegistrationRules.noTrialKeyConsumption)
        {
            original.call(stack, amount, owner);
        }
    }

}
