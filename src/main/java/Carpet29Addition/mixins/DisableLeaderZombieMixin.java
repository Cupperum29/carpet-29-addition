package Carpet29Addition.mixins;
//? if >=26.1{
import net.minecraft.world.entity.EntitySpawnReason;
//? }

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static Carpet29Addition.RegistrationRules.disableLeaderZombie;
//? if >= 1.21.11{
import net.minecraft.world.entity.monster.zombie.Zombie;
//? }else{
/*import net.minecraft.world.entity.monster.Zombie;
*///? }
@Mixin(Zombie.class)
public class DisableLeaderZombieMixin
{
    @Inject(method ="handleAttributes", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F"), cancellable = true)
    //? if <26.1{
    /*private void disableLeaderZombie(float f, CallbackInfo ci)
    *///? }else{
    private void disableLeaderZombie(float difficultyModifier, EntitySpawnReason spawnReason, CallbackInfo ci)
    //? }
    {
        if(disableLeaderZombie)ci.cancel();
    }
}
