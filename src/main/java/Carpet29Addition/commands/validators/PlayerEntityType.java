package Carpet29Addition.commands.validators;

import carpet.patches.EntityPlayerMPFake;
import carpet.utils.Messenger;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;

import static Carpet29Addition.utils.Translator.get29StyledTranslationComponent;

public class PlayerEntityType
{
    //玩家实体是否存在
    public static boolean isPlayerEntityExist(CommandSourceStack source, String playerEntityName)
    {
        if(source.getServer().getPlayerList().getPlayerByName(playerEntityName) == null)
        {
            Messenger.m(source, get29StyledTranslationComponent("PLAYER_NOT_EXIST", ChatFormatting.RED, playerEntityName));
            return false;
        }
        return true;
    }
    //玩家实体是否为假人（需先确认存在，否则文案会显示"不是假人"）
    public static boolean isPlayerEntityFake(CommandSourceStack source, String playerEntityName)
    {
        if(!(source.getServer().getPlayerList().getPlayerByName(playerEntityName) instanceof EntityPlayerMPFake))
        {
            Messenger.m(source, get29StyledTranslationComponent("NOT_BOT", ChatFormatting.RED, playerEntityName));
            return false;
        }
        return true;
    }
    //判断假人是否为shadow（-1 不提醒 / 0 提醒但放行 / 1 拒绝），需先确认目标是假人
    public static boolean isFakePlayerEntityShadow(CommandSourceStack source, String playerEntityName, int shadow)
    {
        if(!(source.getServer().getPlayerList().getPlayerByName(playerEntityName) instanceof EntityPlayerMPFake fake) || !fake.isAShadow)
        {
            return true;//不是 shadow 假人
        }
        return switch (shadow)
        {
            case 1 ->
            {
                Messenger.m(source, get29StyledTranslationComponent("warn.SHADOW_BOT", ChatFormatting.RED, playerEntityName));
                yield false;
            }
            case 0 ->
            {
                Messenger.m(source, get29StyledTranslationComponent("hint.SHADOW_BOT", ChatFormatting.YELLOW, playerEntityName));
                yield true;
            }
            case -1 -> true;
            default -> throw new IllegalArgumentException("shadow 只能是 -1、0、1，实际传入：" + shadow);
        };
    }
    //是否为非shadow假人
    public static boolean isFakePlayerExceptShadow(CommandSourceStack source, String playerEntityName)
    {
        return isPlayerEntityExist(source, playerEntityName)
                && isPlayerEntityFake(source, playerEntityName)
                && isFakePlayerEntityShadow(source, playerEntityName, 1);
    }
}