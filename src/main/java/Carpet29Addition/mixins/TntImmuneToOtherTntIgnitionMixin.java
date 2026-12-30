package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;
import net.minecraft.core.BlockPos;

import net.minecraft.world.level.Explosion;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TntBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >= 1.21.4
import net.minecraft.server.level.ServerLevel;
//? else
//import net.minecraft.world.level.Level;
@Mixin(TntBlock.class)
public class TntImmuneToOtherTntIgnitionMixin extends Block
{
    public TntImmuneToOtherTntIgnitionMixin(Properties properties)
    {
        super(properties);
    }
    @Inject(method = "wasExploded", at = @At("HEAD"), cancellable = true)
    //? if >= 1.21.4
    public void immuneTNT(ServerLevel level, BlockPos pos, Explosion explosion, CallbackInfo ci)
    //? else
    //public void immuneTNT(Level level, BlockPos blockPos, Explosion explosion, CallbackInfo ci)
    {
        if(RegistrationRules.tntImmuneToOtherTntIgnition)ci.cancel();
    }
}
