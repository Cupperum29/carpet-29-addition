package Carpet29Addition.commands.helpers;

import carpet.patches.EntityPlayerMPFake;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class SuggestionHelpers
{
    //参数的建议项为假人并且不是玩家shadow出来的假人（非限制）
    //想要限制还得再execute里判断 player instanceof EntityPlayerMPFake fake && !fake.isAShadow
    public static Collection<String> getFakePlayerSuggestions(MinecraftServer server)
    {
        Set<String> fakePlayers = new LinkedHashSet<>(List.of("Steve", "Alex", "1", "Test"));
        for(ServerPlayer player: server.getPlayerList().getPlayers())
        {
            if(player instanceof EntityPlayerMPFake fake && !fake.isAShadow)
            {
                fakePlayers.add(player.getName().getString());
            }
        }
        return fakePlayers;
    }
}
