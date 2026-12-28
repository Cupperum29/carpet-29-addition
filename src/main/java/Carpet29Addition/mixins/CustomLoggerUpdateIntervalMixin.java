package Carpet29Addition.mixins;

import carpet.logging.HUDController;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import static Carpet29Addition.RegistrationRules.customLoggerUpdateInterval;

@Mixin(HUDController.class)
public class CustomLoggerUpdateIntervalMixin
{
    @ModifyConstant(method = "update_hud",constant = @Constant(intValue = 20))
    private static int changeUpdateInterval(int original)
    {
        if(original != 20)return original;
        return customLoggerUpdateInterval;
    }
}
