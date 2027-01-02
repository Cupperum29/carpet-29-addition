//? if >=1.21.4{
package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ServerboundPickItemFromEntityPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >= 1.21.6{
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;
//?}
//? if >= 1.21.9
import net.minecraft.world.item.component.TypedEntityData;
//? else
//import net.minecraft.world.item.component.CustomData;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CopyEntityContainerMixin extends ServerCommonPacketListenerImpl
{
    public CopyEntityContainerMixin(MinecraftServer server, Connection connection, CommonListenerCookie cookie){super(server, connection, cookie);}

    @Shadow public ServerPlayer player;
    @Shadow public void tryPickItem(final ItemStack itemStack){}//@shadow的方法不用写方法体

    @Inject(method = "handlePickItemFromEntity", at = @At(value = "INVOKE", target = "net/minecraft/server/network/ServerGamePacketListenerImpl.tryPickItem (Lnet/minecraft/world/item/ItemStack;)V"))
    private void handlePickItemFromEntity(ServerboundPickItemFromEntityPacket packet, CallbackInfo ci, @Local Entity entity,@Local ItemStack itemStack,@Local ServerLevel level)
    {
        if (!RegistrationRules.copyEntityContainer)return;
        boolean includeData = this.player.hasInfiniteMaterials() && packet.includeData();
        if((entity instanceof ContainerEntity) && includeData) addEntityDataToItem(itemStack, entity);
    }
    @Unique
    private static void addEntityDataToItem(final ItemStack itemStack, final Entity entity)
    {
        //? if >= 1.21.6{
        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(entity.problemPath(), LOGGER))
        {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, entity.registryAccess());
            entity.saveWithoutId(output);
            CompoundTag entityTag = output.buildResult();
            //?} else {
            /*CompoundTag entityTag = entity.saveWithoutId(new CompoundTag());
            boolean ok = entity.save(entityTag);
            *///?}
            entityTag.remove("UUID");
            entityTag.remove("Pos");
            entityTag.remove("Motion");
            entityTag.remove("Passengers");
            if(entityTag.isEmpty())return;
            //? if >= 1.21.9
            itemStack.set(DataComponents.ENTITY_DATA, TypedEntityData.of(entity.getType(), entityTag));
            //? else
            //itemStack.set(DataComponents.ENTITY_DATA, CustomData.of(entityTag));
        //? if >= 1.21.6
        }
    }
}
//?}