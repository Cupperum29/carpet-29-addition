package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static Carpet29Addition.RegistrationRules.itemAlarmForContainer;
import static Carpet29Addition.utils.Translator.get29StyledTranslationComponent;
import static carpet.script.value.NBTSerializableValue.getInventoryAt;
import static net.minecraft.ChatFormatting.*;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
//? if < 26.4
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
//? else
//import static net.minecraft.commands.arguments.IntegerArgument.integer;
//? if >= 1.21.11
import net.minecraft.resources.Identifier;
//? else
//import net.minecraft.resources.ResourceLocation;



//  功能概述：三个模式，一个黑名单一个白名单一个数量检测
//           黑名单模式：容器进入指定的物品即报警
//                      /itemAlarmForContainer blacklist <pos> <item>
//           白名单模式：容器进入非指定的物品即报警
//                      /itemAlarmForContainer whitelist <pos> <item>
//           数量检测模式：再细分四个模式，一个等于指定数量则报警，一个不等于指定数量则报警，一个大于指定数量则报警，一个小于指定数量则报警
//                      /itemAlarmForContainer <capacityMode> <pos> <item>  <capacity>
//           周期：修改与获取当前检测周期
//                 修改周期：
//                      /itemAlarmForContainer cycle <tick>
//                 获取当前周期：
//                      /itemAlarmForContainer cycle
//           停止：停止检测
//                      /itemAlarmForContainer stop
//           状态：获取当前检测状态
//                      /itemAlarmForContainer status
public class ItemAlarmForContainerCommands implements CommandRegistrar
{
    public static class Alarm
    {
        private UUID playerUUID;//玩家的UUID
        private int mode;//警报器的模式
        private Level level;//所在的维度
        private BlockPos pos;//检测的容器的坐标
        //? if >= 1.21.11{
        private Identifier itemId;//指令输入的物品，例如白色混凝土->white_concrete
        //? }else{
        /*private ResourceLocation itemId;//指令输入的物品，例如白色混凝土->white_concrete
        *///? }
        private int capacity;//数量模式的数量阈值
        public int cycle = 1;//指令输入的周期，默认1gt
        private int offset;//检测周期的偏移值
        private float startTick;//报警器启动的gametick
        private boolean stop = false;//true时关闭
        public Alarm(){}
        public void setBlacklist(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick)
        {
            this.playerUUID = playerUUID;
            this.mode = 1;//黑名单
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemId.item
                    //? if>=26.1
                            ()
                    .value());
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
        }
        public void setWhitelist(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick)
        {
            this.playerUUID = playerUUID;
            this.mode = 2;//白名单
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemId.item
                    //? if>=26.1
                    ()
                    .value());
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
        }
        public void setGreater(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 3;//大于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemId.item
                    //? if>=26.1
                            ()
                    .value());
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
            this.capacity = capacity;
        }
        public void setLess(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 4;//小于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemId.item
                    //? if>=26.1
                            ()
                    .value());
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
            this.capacity = capacity;
        }
        public void setEqual(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 5;//等于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemId.item
                    //? if>=26.1
                            ()
                    .value());
            this.startTick = startTick;
            this.offset = (int)(startTick / this.cycle) * this.cycle - (int)startTick;
            this.capacity = capacity;
        }
        public void setNotEqual(UUID playerUUID, Level level, BlockPos pos, ItemInput itemId, long startTick, int capacity)
        {
            this.playerUUID = playerUUID;
            this.mode = 6;//不等于
            this.level = level;
            this.pos = pos;
            this.itemId = BuiltInRegistries.ITEM.getKey(itemId.item
                    //? if>=26.1
                            ()
                    .value());
            this.startTick = startTick;
            this.offset = (int)((startTick / this.cycle) * this.cycle - startTick);
            this.capacity = capacity;
        }
        public void modifyCycle(int cycle)
        {
            this.cycle = cycle;
        }
        public void stop()//检测到终止时
        {
            this.stop = true;
            MinecraftServer server = this.level.getServer();
            assert server != null;//正常这个永远不会触发空指针
            PlayerList playerList = server.getPlayerList();
            ServerPlayer player = playerList.getPlayer(playerUUID);
            if(player == null)return;
            player.sendSystemMessage(Messenger.c(get29StyledTranslationComponent("stop.head", YELLOW, pos.getX(), pos.getY(), pos.getZ()), get29StyledTranslationComponent("stop.body", YELLOW, get29StyledTranslationComponent("modeNames." + (mode >= 1 && mode <= 6 ? mode : 0), YELLOW))));
        }
        public void finish()//检测到触发警报时
        {
            this.stop = true;
        }
        public boolean duplicate(Alarm alarm)
        {
            boolean flag = false;
            if(this.mode == alarm.mode && this.itemId.equals(alarm.itemId) && this.pos == alarm.pos && this.level == alarm.level)
            {
                if(this.mode == 1 || this.mode == 2)flag = true;
                else if( this.mode >=3 && this.mode <= 6 && this.capacity == alarm.capacity)flag = true;
            }
            return flag;
        }
    }
    public static final Map<UUID, Alarm> runningAlarm = new HashMap<>();

    public static void onTick(MinecraftServer server)
    {
        if(!itemAlarmForContainer)return;
        runningAlarm.forEach((uuid, alarm) ->
        {
            try{check(alarm);}
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        });
        runningAlarm.entrySet().removeIf(entry -> entry.getValue().stop);
    }
    private static void check(Alarm alarm) throws CommandSyntaxException
    {
        if ((alarm.level.getGameTime() - alarm.offset) % alarm.cycle != 0) return;
        if (!(alarm.level.getBlockEntity(alarm.pos) instanceof Container))
        {
            alarm.stop();
            return;
        }
        Container container = getInventoryAt((ServerLevel) alarm.level, alarm.pos);//双箱也能正常检测另一个箱子
        int total = 0;
        boolean isTriggered = false;
        ItemStack keyItem = null;
        for (int i = 0; i < container.getContainerSize(); i++)
        {
            ItemStack slot = container.getItem(i);
            if (slot.isEmpty()) continue;
            boolean isKeyItem = BuiltInRegistries.ITEM.getKey(slot.getItem()).equals(alarm.itemId);
            if (alarm.mode == 1 && isKeyItem || alarm.mode == 2 && !isKeyItem)//黑名单/白名单模式
            {
                alarm.finish();
                isTriggered = true;
                keyItem = slot;
            } else if(isKeyItem)total += slot.getCount();//容量模式
        }
        if (isTriggered || alarm.mode == 3 && total > alarm.capacity || alarm.mode == 4 && total < alarm.capacity || alarm.mode == 5 && total == alarm.capacity || alarm.mode == 6 && total != alarm.capacity)//大于模式
        {
            alarm.finish();
            MinecraftServer server = alarm.level.getServer();
            assert server != null;//正常这个永远不会触发空指针
            ServerPlayer player = server.getPlayerList().getPlayer(alarm.playerUUID);
            if (player != null)
            {
                long gameTick = alarm.level.getGameTime();
                player.sendSystemMessage(Messenger.c(get29StyledTranslationComponent("triggered.0.head", YELLOW, gameTick, alarm.pos.getX(), alarm.pos.getY(), alarm.pos.getZ()), get29StyledTranslationComponent("triggered.0.body", YELLOW, get29StyledTranslationComponent("modeNames." + alarm.mode, YELLOW))));
                assert keyItem != null;
                //? if >= 1.21.2
                player.sendSystemMessage(Messenger.c(get29StyledTranslationComponent("triggered." + alarm.mode, YELLOW, alarm.mode <= 2 ? keyItem.getHoverName() : new ItemStack(BuiltInRegistries.ITEM.getValue(alarm.itemId)).getHoverName(), alarm.mode <= 2 ? "" : alarm.capacity)));//woc怎么这么长
                //? else
                //player.sendSystemMessage(Messenger.c(get29StyledTranslationComponent("triggered." + alarm.mode, YELLOW, alarm.mode <= 2 ? keyItem.getHoverName() : new ItemStack(BuiltInRegistries.ITEM.get(alarm.itemId)).getHoverName(), alarm.mode <= 2 ? "" : alarm.capacity)));
            }
        }
    }
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher){}

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context)
    {
        LiteralArgumentBuilder<CommandSourceStack> itemAlarmForContainerCommands = literal("itemAlarmForContainer")
                .requires(Requires.booleanRulesAndOps(() -> itemAlarmForContainer));
        //stop
        itemAlarmForContainerCommands.then(literal("stop")
                .executes(c -> stop(c.getSource())));
        //黑名单模式 /itemAlarmForContainer blacklist <pos> <item>
        itemAlarmForContainerCommands.then(literal("blacklist")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .executes(c ->
                                        blacklist(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "blockPos"), c.getArgument("item", ItemInput.class))))));
        //白名单模式 /itemAlarmForContainer whitelist <pos> <item>
        itemAlarmForContainerCommands.then(literal("whitelist")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .executes(c ->
                                        whitelist(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "blockPos"), c.getArgument("item", ItemInput.class))))));
        //大于模式 /itemAlarmForContainer greater <pos> <item> <capacity>
        itemAlarmForContainerCommands.then(literal("greater")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                greater(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "blockPos"), c.getArgument("item", ItemInput.class), c.getArgument("capacity", Integer.class)))))));
        //小于模式
        itemAlarmForContainerCommands.then(literal("less")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                less(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "blockPos"), c.getArgument("item", ItemInput.class), c.getArgument("capacity", Integer.class)))))));
        //等于模式
        itemAlarmForContainerCommands.then(literal("equal")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                                //? }else{
                                /*.then(argument("item", ItemArgument.item())
                                *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                equal(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "blockPos"), c.getArgument("item", ItemInput.class), c.getArgument("capacity", Integer.class)))))));
        //不等于模式
        itemAlarmForContainerCommands.then(literal("notEqual")
                .then(argument("blockPos", BlockPosArgument.blockPos())
                        //? if < 26.4{
                        .then(argument("item", ItemArgument.item(context))
                        //? }else{
                        /*.then(argument("item", ItemArgument.item())
                        *///? }
                                .then(argument("capacity", integer(1))
                                        .executes(c ->
                                                notEqual(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "blockPos"), c.getArgument("item", ItemInput.class), c.getArgument("capacity", Integer.class)))))));
        //获取检测周期和修改检测周期
        itemAlarmForContainerCommands.then(literal("cycle")
                .executes(c -> getCycle(c.getSource()))
                .then(argument("cycle", integer(1))
                        .executes(c ->
                                modifyCycle(c.getSource(), c.getArgument("cycle", Integer.class)))));
        //获取状态
        itemAlarmForContainerCommands.then(literal("status")
                .executes(c -> status(c.getSource())));
        dispatcher.register(itemAlarmForContainerCommands);
    }
    //无容器提示
    private static final SimpleCommandExceptionType noPlayerExceptionType =
            new SimpleCommandExceptionType(get29StyledTranslationComponent("NOT_PLAYER"));
    private static final SimpleCommandExceptionType noContainerExceptionType =
            new SimpleCommandExceptionType(get29StyledTranslationComponent("NOT_CONTAINER"));
    private static final SimpleCommandExceptionType noAlarmExceptionType =
            new SimpleCommandExceptionType(get29StyledTranslationComponent("NO_ALARM"));
    public ServerPlayer isContainerAndFromPlayer(CommandSourceStack source, BlockPos pos) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if(player == null)throw noPlayerExceptionType.create();
        Level level = source.getLevel();
        BlockEntity be = level.getBlockEntity(pos);
        if(!(be instanceof Container container))throw noContainerExceptionType.create();
        return player;
    }
    public void overrideAlarm(CommandSourceStack source, UUID playerUUID, Alarm alarm)
    {
        if(!runningAlarm.containsKey(playerUUID))return;
        Alarm alarmTask = runningAlarm.get(playerUUID);
        if(alarmTask.duplicate(alarm))
        {
            source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("OVERRIDE",AQUA)),false);
        }
    }

    public int stop(CommandSourceStack source) throws CommandSyntaxException
    {
        if(source.getPlayer() == null)throw noPlayerExceptionType.create();
        UUID playerUUID = source.getPlayer().getUUID();
        Alarm alarmTask = runningAlarm.get(playerUUID);
        if(alarmTask == null)throw noAlarmExceptionType.create();
        BlockPos pos = alarmTask.pos;
        alarmTask.stop();
        return 1;
    }
    public int blacklist(CommandSourceStack source, BlockPos pos, ItemInput itemId) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setBlacklist(playerUUDI, level, pos, itemId, level.getGameTime());
        overrideAlarm(source, playerUUDI, alarm);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try
            {
                return Messenger.c(get29StyledTranslationComponent("set.1", AQUA, pos.getX(), pos.getY(), pos.getZ()),"c ["+
                    //? if<26.1{
                    /*itemId.createItemStack(1,false)
                            *///?}else{
                            itemId.createItemStack(1)
                             //?}
                            .getHoverName() + "]！");
            }
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int whitelist(CommandSourceStack source, BlockPos pos, ItemInput itemId) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setWhitelist(playerUUDI, level, pos, itemId, level.getGameTime());
        overrideAlarm(source, playerUUDI, alarm);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try
            {
                return Messenger.c(get29StyledTranslationComponent("set.2", AQUA, pos.getX(), pos.getY(), pos.getZ()),"c ["+
                    //? if<26.1{
                    /*itemId.createItemStack(1,false)
                     *///?}else{
                    itemId.createItemStack(1)
                            //?}
                            .getHoverName() + "]！");
            }
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int greater(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setGreater(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        overrideAlarm(source, playerUUDI, alarm);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try
            {
                return  Messenger.c(get29StyledTranslationComponent("set.3", AQUA, pos.getX(), pos.getY(), pos.getZ(),
                        //? if<26.1
                        //itemId.createItemStack(1,false)
                        //? else
                        itemId.createItemStack(1).getHoverName()
                        ,capacity));
            }
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int less(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setLess(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        overrideAlarm(source, playerUUDI, alarm);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try
            {
                return  Messenger.c(get29StyledTranslationComponent("set.4", AQUA, pos.getX(), pos.getY(), pos.getZ(),
                        //? if<26.1
                        //itemId.createItemStack(1,false)
                        //? else
                        itemId.createItemStack(1).getHoverName()
                        ,capacity));
            }
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int equal(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setEqual(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        overrideAlarm(source, playerUUDI, alarm);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try
            {
                return  Messenger.c(get29StyledTranslationComponent("set.5", AQUA, pos.getX(), pos.getY(), pos.getZ(),
                        //? if<26.1
                        //itemId.createItemStack(1,false)
                        //? else
                        itemId.createItemStack(1).getHoverName()
                        ,capacity));
            }
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int notEqual(CommandSourceStack source, BlockPos pos, ItemInput itemId, int capacity) throws CommandSyntaxException
    {
        UUID playerUUDI = isContainerAndFromPlayer(source, pos).getUUID();
        Level level = source.getLevel();
        Alarm alarm = new Alarm();
        alarm.setNotEqual(playerUUDI, level, pos, itemId, level.getGameTime(), capacity);
        overrideAlarm(source, playerUUDI, alarm);
        runningAlarm.put(playerUUDI, alarm);
        source.sendSuccess(() ->
        {
            try
            {
                return  Messenger.c(get29StyledTranslationComponent("set.6", AQUA, pos.getX(), pos.getY(), pos.getZ(),
                        //? if<26.1
                        //itemId.createItemStack(1,false)
                        //? else
                        itemId.createItemStack(1).getHoverName()
                        ,capacity));
            }
            catch(CommandSyntaxException e){throw new RuntimeException(e);}
        }, false);
        return 1;
    }
    public int getCycle(CommandSourceStack source) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if(player == null)throw noPlayerExceptionType.create();
        if(!runningAlarm.containsKey(player.getUUID()))throw noAlarmExceptionType.create();
        int cycle = runningAlarm.get(player.getUUID()).cycle;
        source.sendSuccess(() -> get29StyledTranslationComponent("cycle.current", AQUA, cycle), false);
        return 1;
    }
    public int modifyCycle(CommandSourceStack source, int cycle) throws CommandSyntaxException
    {
        ServerPlayer player = source.getPlayer();
        if(player == null)throw noPlayerExceptionType.create();
        if(!runningAlarm.containsKey(player.getUUID()))throw noAlarmExceptionType.create();
        runningAlarm.get(player.getUUID()).cycle = cycle;
        source.sendSuccess(() -> get29StyledTranslationComponent("cycle.set", AQUA, cycle), false);
        return 1;
    }
    public int status(CommandSourceStack source) throws CommandSyntaxException
    {
        //输出格式
        /*
        当前进行中的容器物品警报
        开启时间：xxx 游戏刻
        坐标：[x,y,z]
        模式：xxx模式
        检测物品：xxx物品
        限制数量：xxx数量（黑名单和白名单模式没有这句）
        周期：x gt周期
        */
        ServerPlayer player = source.getPlayer();
        if(player == null)throw noPlayerExceptionType.create();
        if(!runningAlarm.containsKey(player.getUUID()))throw noAlarmExceptionType.create();
        Alarm alarm = runningAlarm.get(player.getUUID());
        source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("status.head", WHITE)), false);
        source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("status.time", WHITE, alarm.startTick)), false);
        source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("status.pos", WHITE, alarm.pos.toShortString())), false);
        //? if >= 1.21.2
        source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("status.item", WHITE, new ItemStack(BuiltInRegistries.ITEM.getValue(alarm.itemId)).getHoverName())), false);
        //? else
        //source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("status.item", WHITE, new ItemStack(BuiltInRegistries.ITEM.get(alarm.itemId)).getHoverName())), false);
        source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("status.cycle", WHITE, alarm.cycle)), false);
        source.sendSuccess(() -> Messenger.c(get29StyledTranslationComponent("status.capacity" ,WHITE, alarm.capacity)), false);
        return 1;
    }
}