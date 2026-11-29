package Carpet29Addition.commands;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.commands.helpers.PlayerEntityTypeHelpers;
import Carpet29Addition.commands.helpers.RequiresHelpers;
import Carpet29Addition.commands.helpers.SuggestionHelpers;
import Carpet29Addition.utils.CommandRegistrar;
import Carpet29Addition.utils.rules.InputIntervalIteratorInterface;

import carpet.patches.EntityPlayerMPFake;
import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
import static net.minecraft.commands.SharedSuggestionProvider.suggest;

/*
 * 注册指令
 * 两个模式：
 * 1.控制假人模式：
 *   控制指定的假人右键间隔遍历[begin,end]gt，每个间隔的右键次数可调整，不可调遍历步数
 *   例如[4,100]gt，每个间隔的右键次数为10次，那假人会以4gt间隔右键10次，然后5gt间隔右键10次，直至100gt间隔右键10次结束
 *   /inputIntervalIterator fakePlayerUse <fakePlayer> <beginInterval> <endInterval> <useTimes>
 * 2.生成掉落物模式：
 *   生成掉落物，生成间隔遍历[begin,end]gt，每个间隔的生成次数可调整，每次生成的掉落物数量可调整
 *   /inputIntervalIterator summonItem <item> <beginInterval> <endInterval> <summonTimes> <itemCount>
 * 两个模式的遍历都以n n n n+1 n+1 n+1 n+2 ... 为遍历序列
 */
public class InputIntervalIteratorCommands implements CommandRegistrar
{
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> inputIntervalIteratorCommand = literal("inputIntervalIterator")
                .requires(
                        c
                                -> RegistrationRules.inputIntervalIterator//需要规则开启
                                && RequiresHelpers.opCanUse(c)//玩家是创造模式且权限等级 >= 2
                         );
        //  /inputIntervalIterator fakePlayerUse <fakePlayer> <beginInterval> <endInterval> <useTimes>
        inputIntervalIteratorCommand.then
                (
                literal("fakePlayerUse") //假人右键遍历模式（指令只负责传行为数据不负责遍历右键，因为这里没有tick方法）
                        .then(
                                argument("fakePlayer", StringArgumentType.word())
                                .suggests((c, b)
                                        -> suggest(SuggestionHelpers.getFakePlayerSuggestions(c.getSource().getServer()), b)//限定为非shadow假人，不要玩家
                                         )
                                .then(argument("beginInterval", IntegerArgumentType.integer(4))//开始间隔最小值为4gt，侦测器最小周期是4gt，小于这个周期也没用
                                        .then(argument("endInterval", IntegerArgumentType.integer(4))//结束间隔最小值为4gt，需大于等于开始间隔
                                                .then(argument("useTimes", IntegerArgumentType.integer(1))//点击次数最小值为1次，为0无意义
                                                        .executes(c
                                                                -> iterateFakePlayerUse
                                                                        (
                                                                                c.getSource(),
                                                                                c.getArgument("fakePlayer", String.class),
                                                                                c.getArgument("beginInterval", Integer.class),
                                                                                c.getArgument("endInterval", Integer.class),
                                                                                c.getArgument("useTimes", Integer.class)
                                                                        )
                                                                 )
                                                     )
                                              )
                                     )

                            )
                             .then(literal("status")
                                     .then(argument("fakePlayer", StringArgumentType.word())
                                             .suggests((c, b)
                                                     -> suggest(SuggestionHelpers.getFakePlayerSuggestions(c.getSource().getServer()), b)
                                              )
                                             .executes(c -> broadcastProgress(c.getSource(), c.getArgument("fakePlayer", String.class))
                                              )
                                     )
                                  )
                             .then(literal("stop")
                                     .then(argument("fakePlayer", StringArgumentType.word())
                                             .suggests((c, b)
                                                     -> suggest(SuggestionHelpers.getFakePlayerSuggestions(c.getSource().getServer()), b)
                                                      )
                                             .executes(c
                                                     -> stopIterator(c.getSource(), c.getArgument("fakePlayer", String.class))
                                                      )
                                          )
                                   )
                );
        dispatcher.register(inputIntervalIteratorCommand);
    }

    //遍历状态挂在假人身上，所以要查的是假人，不是执行指令的玩家
    private int broadcastProgress(CommandSourceStack source, String fakePlayerName)
    {
        ServerPlayer player = source.getServer().getPlayerList().getPlayer(fakePlayerName);
        if(!(player instanceof EntityPlayerMPFake))
        {
            Messenger.m(source, "rb " + fakePlayerName , "r 不是假人，请重新输入！");
            return 0;
        }
        ((InputIntervalIteratorInterface) player).broadcast_29_addition$progress(source, false);//status 只回执给执行指令的玩家
        return 1;
    }
    //停止指定假人的遍历
    private int stopIterator(CommandSourceStack source, String fakePlayerName)
    {
        ServerPlayer player = source.getServer().getPlayerList().getPlayer(fakePlayerName);
        //判断目标是否存在
        if(!PlayerEntityTypeHelpers.isPlayerEntityExist(source, fakePlayerName))return 0;
        if(!(player instanceof EntityPlayerMPFake))
        {
            Messenger.m(source, "rb " + fakePlayerName , "r 不是假人，请重新输入！");
            return 0;
        }
        if(!PlayerEntityTypeHelpers.isFakePlayerExceptShadow(source, fakePlayerName))return 0;
        ((InputIntervalIteratorInterface) player).carpet_29_addition$stopIterator(source);
        return 1;
    }

    //执行指令的方法
    public int iterateFakePlayerUse(CommandSourceStack source, String fakePlayerName, int beginInterval, int endInterval, int useTimes)
    {
        ServerPlayer fakePlayerEntity = source.getServer().getPlayerList().getPlayer(fakePlayerName);
        //限制开始间隔必须小于结束间隔，否则没有意义（先判断遍历的间隔是否合法，这样在如果不合法了可以少创建一个变量）
        if(beginInterval > endInterval)
        {
            Messenger.m(source, "r 末尾间隔不等小于初始间隔，请重新输入！");
            return 0;
        }
        //判断目标是否存在
        if(!PlayerEntityTypeHelpers.isPlayerEntityExist(source, fakePlayerName))return 0;
        //判断目标是否为非假人
        if(!(fakePlayerEntity instanceof EntityPlayerMPFake fake))
        {
            Messenger.m(source, "rb " + fakePlayerName , "r 不是假人，请重新输入！");
            return 0;
        }
        //判断目标是否为非shadow假人
        if(!PlayerEntityTypeHelpers.isFakePlayerExceptShadow(source, fakePlayerName))return 0;
        int totalTime = 0;//遍历所需的总时长，用于后面输出遍历进度
        //每个间隔i占 i * useTimes 刻（p次点击 + 最后一次点击之后那一整个间隔窗口），
        //所以总时长就是 Σ(i * useTimes)，不做任何末尾修正
        for(int interval = beginInterval; interval <= endInterval; interval++)
        {
            totalTime += interval * useTimes;
        }
        int totalClicks = (endInterval - beginInterval + 1) * useTimes;//总右键次数，用于核对
        //条件判断完参数合法就开始传给接口，接口把数据再给mixin，再由mixin混入到tick方法进行遍历
        //计时由 mixin 用玩家自己的 tick 次数来做，这里不再传服务器 tick
        ((InputIntervalIteratorInterface) fake).carpet_29_addition$startIntervalLoop(beginInterval, endInterval, useTimes, totalTime, source, fakePlayerName);
        Messenger.m(source, "c 遍历已开始！请等待……共 " + totalClicks + " 次右键，预计等待 " + totalTime + "gt");
        return 1;//表示成功，返回0表示失败
    }
}
//        MinecraftServer server = fake.level().getServer();
//    wssb，这里不能遍历，不然只会执行最后一个间隔的间隔右键n次
//    因为ap.start()只是负责把假人行为的数据发过去，真正执行的是ServerPlayer的tick方法，下面的代码得在mixin里写
//    int initialTick;//遍历开始时的服务器游戏刻
//    int totalUseTimes;//总的右键次数
//    boolean FakePlayerUse = false;//该模式是否开启
//        //下面开始遍历假人右键间隔
//        FakePlayerUse = true;
//
//        totalUseTimes = (endInterval - beginInterval + 1) * useTimes;//总的右键次数
//        for(int interval = beginInterval; interval <= endInterval; interval++)//遍历范围内的所有间隔
//        {
//            //当前间隔右键完输入的次数所需的游戏刻数
//            int currentIntervalDuration = interval * useTimes;
//            EntityPlayerActionPack ap = ((ServerPlayerInterface) fake).getActionPack();//用接口强转拿到action pack
//            ap.start(EntityPlayerActionPack.ActionType.USE, EntityPlayerActionPack.Action.interval(interval));//开始以当前的间隔右键
//        }