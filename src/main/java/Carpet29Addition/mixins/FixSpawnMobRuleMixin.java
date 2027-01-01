//? if >= 1.21.9{
package Carpet29Addition.mixins;

import net.minecraft.server.MinecraftServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >= 1.21.11{
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

import static Carpet29Addition.RegistrationRules.fixSpawnMobRule;

//?} else {
/*import net.minecraft.world.level.GameRules;
*///?}
@Mixin(MinecraftServer.class)
public class FixSpawnMobRuleMixin
{
    @Inject(method = "onGameRuleChanged", at = @At("TAIL"))
    //? if >= 1.21.11
    private void recalcOnSpawnMobsChanged(GameRule<?> rule, Object value, CallbackInfo ci)
    //? else
    //private void recalcOnSpawnMobsChanged(String string, GameRules.Value<?> value, CallbackInfo ci)
    {
        if(!fixSpawnMobRule)return;
        //? if >= 1.21.11
        if (rule == GameRules.SPAWN_MOBS)
        //? else
        //if (string.equals(GameRules.RULE_DOMOBSPAWNING.toString()))
        {
            ((MinecraftServer) (Object) this).updateMobSpawningFlags();
        }
    }
}
//?}