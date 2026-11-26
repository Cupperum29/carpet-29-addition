package Carpet29Addition.utils;

import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundEntityPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

public class SoundPlayer
{
    // 只在 pos 处给 serverPlayer 一个人播放声音，其他人完全收不到
    public static void playTo(ServerPlayer serverPlayer, Holder<SoundEvent> sound, SoundSource source,
                              double x, double y, double z, float volume, float pitch)
    {
        long seed = serverPlayer.level().getRandom().nextLong(); // 原版用 seed 让同一次音效的音调在各客户端一致
        serverPlayer.connection.send(new ClientboundSoundPacket(sound, source, x, y, z, volume, pitch, seed));
    }

    // 声音跟着实体走（实体移动时客户端会继续跟随声源），同样只给一个人
    public static void playAtEntityTo(ServerPlayer serverPlayer, Holder<SoundEvent> sound, SoundSource source,
                                      net.minecraft.world.entity.Entity entity, float volume, float pitch)
    {
        long seed = serverPlayer.level().getRandom().nextLong();
        serverPlayer.connection.send(new ClientboundSoundEntityPacket(sound, source, entity, volume, pitch, seed));
    }
    //给特定玩家报警，坐标为玩家头部中心
    public static void alarmToPlayer(ServerPlayer serverPlayer)
    {
        long seed = serverPlayer.level().getRandom().nextLong(); // 原版用 seed 让同一次音效的音调在各客户端一致
        serverPlayer.connection.send(new ClientboundSoundPacket(SoundEvents.NOTE_BLOCK_BELL, SoundSource.BLOCKS, serverPlayer.getX()+0.5, serverPlayer.getY()+1.5, serverPlayer.getZ()+0.5, 1.0F, 1.0F, seed));
    }
}

/*使用示例
if (player instanceof ServerPlayer serverPlayer)
{
    SoundHelper.playTo(serverPlayer, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS,
                       pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1.0F, 1.0F);
}
*/