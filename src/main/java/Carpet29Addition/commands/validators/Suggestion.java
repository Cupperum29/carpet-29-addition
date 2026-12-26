package Carpet29Addition.commands.validators;

import carpet.patches.EntityPlayerMPFake;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

//? if >= 26.4{
/*import static net.minecraft.commands.suggestions.SuggestionContext.suggest;
import static net.minecraft.commands.suggestions.SuggestionProviders.serverOnly;
*///?}else{
import static net.minecraft.commands.SharedSuggestionProvider.suggest;
//?}

public class Suggestion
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
    //假人建议列表的 SuggestionProvider（26.4 用 serverOnly 包装成标准类型）
    //? if < 26.4{
    public  static SuggestionProvider<CommandSourceStack> fakePlayerSuggester()
    {
        return (c, b) -> suggest(Suggestion.getFakePlayerSuggestions(c.getSource().getServer()), b);
    }
    //?}else{
    /*public static SuggestionProvider<CommandSourceStack> fakePlayerSuggester()
    {
        return serverOnly((server, c, b) -> suggest(Suggestion.getFakePlayerSuggestions(server), b));
    }
    *///?}
}
