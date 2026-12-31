//? if >= 26.2{
package Carpet29Addition.mixins;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.cubemob.AbstractCubeMob;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static Carpet29Addition.RegistrationRules.sulfurCubeWithBlockNotImmuneToExplosion;

@Mixin(SulfurCube.class)
public abstract class SulfurCubeWithBlockNotImmuneToExplosionMixin extends AbstractCubeMob
{
    protected SulfurCubeWithBlockNotImmuneToExplosionMixin(EntityType<? extends AbstractCubeMob> type, Level level){super(type, level);}

    @Inject(method = "hurtServer", at = @At(value = "INVOKE", target = "net/minecraft/world/damagesource/DamageSource.is(Lnet/minecraft/tags/TagKey;)Z",ordinal = 2), cancellable = true)
    private void notImmuneToExplosion(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir)
    {
        if(!sulfurCubeWithBlockNotImmuneToExplosion) return;
        if(source.is(DamageTypeTags.IS_EXPLOSION)) cir.setReturnValue(super.hurtServer(level, source, damage));
    }
}
//? }
