package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;

import carpet.commands.PlayerCommand;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import net.minecraft.world.level.GameType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PlayerCommand.class)
public abstract class BotGameModeMixin
{
    @ModifyExpressionValue
            (
                    method = "spawn",
                    at = @At
                            (
                                    value = "INVOKE",
                                    target = "Lnet/minecraft/server/level/ServerPlayerGameMode;getGameModeForPlayer()Lnet/minecraft/world/level/GameType;"
                            //调用的方法的字节码是net/minecraft/server/level/ServerPlayerGameMode.getGameModeForPlayer ()Lnet/minecraft/world/level/GameType;
                                    //        ↑                                              ↑                   ↑
                 //改成target的改法就是：     这里要加上L                                       这里“.”改成“;”       这里空格要去掉
                            )
            )
    private static GameType botGameModeMixin(GameType gamemode)
    {
        return switch(RegistrationRules.botGameMode)
        {
            case "survival" ->  GameType.SURVIVAL;
            case "creative" -> GameType.CREATIVE;
            case "adventure" -> GameType.ADVENTURE;
            case "spectator" -> GameType.SPECTATOR;
            default -> gamemode;
        };
    }
}
