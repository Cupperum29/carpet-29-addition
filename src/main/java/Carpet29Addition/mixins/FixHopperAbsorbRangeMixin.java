/*
package Carpet29Addition.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.phys.AABB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import static Carpet29Addition.RegistrationRules.fixHopperAbsorbRange;

@Mixin(Hopper.class)
public interface FixHopperAbsorbRangeMixin extends Container
{
    @ModifyReturnValue(method = "getSuckAabb",at = @At("RETURN"))
    default AABB fixAbsorbRange(AABB original)
    {
        //? if > 1.21.4
        return fixHopperAbsorbRange && original == Hopper.SUCK_AABB ? Block.column(16.0F-8E-7, 11.0F, 32.0F).toAabbs().getFirst() : original;
        //? else
        //return fixHopperAbsorbRange && original == Hopper.SUCK_AABB ? Block.box(0F, 11.0F, 0F, 16.0F-8E-7, 32.0F, 16.0F-8E-7).toAabbs().getFirst() : original;
    }
}
 */
