//? if <= 1.21.3{
/*package Carpet29Addition.network.registration;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.network.NetworkRegistrar;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.jetbrains.annotations.NotNull;

import static Carpet29Addition.Carpet29AdditionServer.MOD_ID;

//? if < 1.21.2{
/^import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
 ^///?}else{
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
//?}
public class PickEntityContainer implements NetworkRegistrar
{
    // 客户端 -> 服务端：中键点到了哪个实体（只传实体 id，数据服务端自己读）
    public record Payload(int entityId) implements CustomPacketPayload
    {
        public static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Payload::entityId, Payload::new);
        @Override @NotNull
        public CustomPacketPayload.Type<? extends CustomPacketPayload> type(){return PICK_ENTITY_CONTAINER;}
    }

    public static final CustomPacketPayload.Type<Payload> PICK_ENTITY_CONTAINER = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "pick_entity_container"));

    @Override
    public void registerPayloads(){PayloadTypeRegistry.playC2S().register(PICK_ENTITY_CONTAINER, Payload.CODEC);}

    @Override
    public void registerServerReceivers()
    {
        ServerPlayNetworking.registerGlobalReceiver
                (PICK_ENTITY_CONTAINER, (payload, context) ->
                        {
                            ServerPlayer player = context.player();
                            context.server().execute(() -> pickEntityContainer(player, payload.entityId()));
                        }
                );
    }

    private static void pickEntityContainer(ServerPlayer player, int entityId)
    {
        if(!RegistrationRules.copyEntityContainer)return;
        if(!player.hasInfiniteMaterials())return;
        Entity entity = player.serverLevel().getEntity(entityId);
        if(!(entity instanceof ContainerEntity))return;
        if(!player.canInteractWithEntity(entity, 3.0))return;
        ItemStack stack = entity.getPickResult();
        if(stack == null || stack.isEmpty())return;
        CompoundTag tag = new CompoundTag();
        if(!entity.save(tag))entity.saveWithoutId(tag);
        tag.remove("UUID");
        tag.remove("Pos");
        tag.remove("Motion");
        tag.remove("Passengers");
        stack.set(DataComponents.ENTITY_DATA, CustomData.of(tag));
        Inventory inventory = player.getInventory();
        inventory.setPickedItem(stack);
        //? if < 1.21.2
        //player.connection.send(new ClientboundSetCarriedItemPacket(inventory.selected));
        //?else
        player.connection.send(new ClientboundSetHeldSlotPacket(inventory.selected));
        player.inventoryMenu.broadcastChanges();
    }
    // 公开无参构造器，供 NetworkLoader 反射实例化
    public PickEntityContainer(){}
}
*///?}
