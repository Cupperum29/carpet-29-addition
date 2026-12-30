package Carpet29Addition.mixins;

import Carpet29Addition.Carpet29AdditionServer;

import carpet.api.settings.SettingsManager;
import carpet.utils.Messenger;

import net.minecraft.commands.CommandSourceStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static Carpet29Addition.utils.Translator.fullTranslationComponent;
import static net.minecraft.ChatFormatting.*;

@Mixin(SettingsManager.class)
public abstract class ModVersionDisplayMixin
{
    @Inject(method = "listAllSettings", at = @At(value = "INVOKE", target = "java/util/ArrayList.<init>()V"))
    private void showModVersion(CommandSourceStack source, CallbackInfoReturnable<Integer> cir)
    {
        Messenger.m(source, fullTranslationComponent("Carpet29Addition.mixins.ModVersionDisplayMixin.version", GRAY, Carpet29AdditionServer.MOD_FANCY_NAME, Carpet29AdditionServer.getVersion()));
    }
}
