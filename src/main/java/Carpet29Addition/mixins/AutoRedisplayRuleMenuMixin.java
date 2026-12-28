package Carpet29Addition.mixins;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.SettingsManager;

import net.minecraft.commands.CommandSourceStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SettingsManager.class)
public class AutoRedisplayRuleMenuMixin
{
    @Mixin(SettingsManager.class)
    public interface DisplayRuleMenuInvoker
    {
        @SuppressWarnings("UnusedReturnValue")//这个本来是指令树要的返回值，这里用不到，所以就忽略警告
        @Invoker("displayRuleMenu")
        int Carpet29Addition$displayRuleMenu(CommandSourceStack source, CarpetRule<?> rule);
    }
    @Inject(method = "notifyRuleChanged", at = @At("TAIL"))
    public void onNotifyRuleChanged(CommandSourceStack source, CarpetRule<?> rule, String userInput, CallbackInfo ci)
    {
        DisplayRuleMenuInvoker invoker = (DisplayRuleMenuInvoker) this;
        invoker.Carpet29Addition$displayRuleMenu(source, rule);
    }
}
