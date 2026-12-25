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
        if(source.getServer().getPlayerList().getPlayer(playerEntityName) == null)
        {
            Messenger.m(source, get29StyledTranslationComponent("PLAYER_NOT_EXIST", ChatFormatting.RED, playerEntityName));
            return false;
        }
        return true;
    }
    //玩家实体是否为假人（需先确认存在，否则文案会显示"不是假人"）
    public static boolean isPlayerEntityFake(CommandSourceStack source, String playerEntityName)
    {
        if(!(source.getServer().getPlayerList().getPlayer(playerEntityName) instanceof EntityPlayerMPFake))
        {
            Messenger.m(source, get29StyledTranslationComponent("NOT_BOT", ChatFormatting.RED, playerEntityName));
            return false;
        }
        return true;
    }
    //判断假人是否为shadow（-1 不提醒 / 0 提醒但放行 / 1 拒绝），需先确认目标是假人
    public static boolean isFakePlayerEntityShadow(CommandSourceStack source, String playerEntityName, int shadow)
    {
        if(!(source.getServer().getPlayerList().getPlayer(playerEntityName) instanceof EntityPlayerMPFake fake) || !fake.isAShadow)
        {
            return true;//不是 shadow 假人
        }
        return switch (shadow)
        {
            case 1 ->
            {
                Messenger.m(source, get29StyledTranslationComponent("warn.SHADOW_BOT", ChatFormatting.RED, playerEntityName));
                //Messenger.m(source, "rb 假人 " + playerEntityName, "r 是玩家shadow出来的假人，请重新输入！");
                yield false;
            }
            case 0 ->
            {
                Messenger.m(source, get29StyledTranslationComponent("hint.SHADOW_BOT", ChatFormatting.YELLOW, playerEntityName));
                //Messenger.m(source, "y 假人 " + playerEntityName + " 是玩家shadow出来的假人，请注意！");
                yield true;
            }
            case -1 -> true;
            default -> throw new IllegalArgumentException("shadow 只能是 -1、0、1，实际传入：" + shadow);
        };
    }
    //是否为非shadow假人
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public static boolean isFakePlayerExceptShadow(CommandSourceStack source, String playerEntityName)
    {
        return isPlayerEntityExist(source, playerEntityName)
                && isPlayerEntityFake(source, playerEntityName)
                && isFakePlayerEntityShadow(source, playerEntityName, 1);
    }
}
//这个类用来判断参数的玩家的类型，输入玩家id和命令源，判断玩家实体类型和给指令发起者播报提醒

// String类型的fakePlayerName转成ServerPlayer类，反过来是String name = player.getName().getString();
// 这样才能跟EntityPlayerMPFake比较判断是否为非shadow假人
//public class PlayerEntityType
//{
//    private ServerPlayer playerEntity;
//    //玩家实体是否存在
//    public boolean isPlayerEntityExist(CommandSourceStack source,String playerEntityName)
//    {
//        playerEntity = source.getServer().getPlayerList().getPlayer(playerEntityName);
//        if(playerEntity == null)
//        {
//            Messenger.m(source, "rb " + playerEntityName , "r 不存在，请重新输入！");
//            return false;
//        }
//        return true;
//    }
//    //玩家实体是否为假人
//    public boolean isPlayerEntityFake(CommandSourceStack source, String playerEntityName)
//    {
//        playerEntity = source.getServer().getPlayerList().getPlayer(playerEntityName);
//        if(!(playerEntity instanceof EntityPlayerMPFake fake))
//        {
//            Messenger.m(source, "rb " + playerEntityName , "r 不是假人，请重新输入！");
//            return false;
//        }
//        return true;
//    }
//    //判断假人是否为shadow
//    //变量shadow用来控制是不提醒玩家假人为shadow（-1）还是提醒玩家假人为shadow（0）还是限制输入不能为shadow假人（1）
//    public boolean isFakePlayerEntityShadow(CommandSourceStack source, String playerEntityName, int shadow)
//    {
//        playerEntity = source.getServer().getPlayerList().getPlayer(playerEntityName);
//        if((playerEntity instanceof EntityPlayerMPFake fake) && fake.isAShadow)
//        {
//            if(shadow == 1)//1表示禁止输入shadow假人
//            {
//                Messenger.m(source, "rb " + playerEntityName , "r 是玩家shadow出来的假人，请重新输入！");
//                return false;
//            }
//            else if(shadow == 0)//0表示仅提醒玩家假人为shadow不限制
//            {
//                Messenger.m(source, "y " + playerEntityName + "是玩家shadow出来的假人，请注意！");
//            }
//            return true;
//        }
//        return true;
//    }
//    //是否为非shadow假人
//    public boolean isFakePlayerExceptShadow(CommandSourceStack source, String playerEntityName)
//    {
//        return isPlayerEntityExist(source, playerEntityName)
//                && isPlayerEntityFake(source, playerEntityName)
//                && isFakePlayerEntityShadow(source, playerEntityName, 1);
//    }
//    //判断是否为假人（，并且提醒是否为shadow假人）
//    public boolean isFakePlayerShadow(CommandSourceStack source, String playerEntityName,int shadow)
//    {
//        return isPlayerEntityExist(source,playerEntityName)
//                && isPlayerEntityFake(source, playerEntityName)
//                && isFakePlayerEntityShadow(source,playerEntityName, shadow);
//    }
//}