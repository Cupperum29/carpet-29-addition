//? if <= 1.21.3{
/*package Carpet29Addition.client.mixins;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.network.registration.PickEntityContainer;

import com.llamalad7.mixinextras.sugar.Local;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class CopyEntityContainerMixin
{
    @Inject(method = "pickBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getPickResult()Lnet/minecraft/world/item/ItemStack;"), cancellable = true)
    private void carpet29Addition$pickEntityContainer(CallbackInfo ci, @Local Entity entity)
    {
        if(!RegistrationRules.copyEntityContainer)return;
        if(!Screen.hasControlDown())return;
        if(!(entity instanceof ContainerEntity))return;
        ClientPlayNetworking.send(new PickEntityContainer.Payload(entity.getId()));//只把实体ID发给服务端，让服务端用服务端实体的真实数据来拼物品
        ci.cancel();
    }
}
*///?}
