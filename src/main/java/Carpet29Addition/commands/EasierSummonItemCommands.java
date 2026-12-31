package Carpet29Addition.commands;

import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import static Carpet29Addition.RegistrationRules.easierSummonItemCommands;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;
//? if < 26.4
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
//? else
//import static net.minecraft.commands.arguments.IntegerArgument.integer;

/*更简单的生成物品指令
* /summonItem ?<pos> <item> -> 召唤对应物品
* /summonItem ?<pos> <item> <count> -> 召唤对应物品指定数量
* 没坐标就默认指令源的位置的下面一格，解决用命令方块生成物品时掉落物被命令方块挤飞的问题
* */
public class EasierSummonItemCommands  implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher){}

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context)
    {
        LiteralArgumentBuilder<CommandSourceStack> summonItemCommands = literal("summonItem")
                .requires(Requires.booleanRulesAndOps(() -> easierSummonItemCommands));
        //不带位置
        summonItemCommands.then(
                        //? if < 26.4
                argument("item", ItemArgument.item(context))
                        //? else
                        //argument("item", ItemArgument.item())
                        .executes(c -> summonItem(c.getSource(), c.getArgument("item", ItemInput.class), 1))
                        .then(argument("count", integer(1))
                                .executes(c ->
                                        summonItem(c.getSource(), c.getArgument("item", ItemInput.class), c.getArgument("count", Integer.class)))));

        dispatcher.register(summonItemCommands);
    }
    //指令执行的方法
    public static int summonItem(CommandSourceStack source, ItemInput itemInput, int count)
    {
        Vec3 pos = source.getPosition().subtract(0, 1, 0);//向下移动一格
        Level level = source.getLevel();
        //?if >=26.1
        ItemStack stack = new ItemStack(itemInput.item(), count);
        //?else
        //ItemStack stack = new ItemStack(itemInput.getItem(), count);
        //下面抄生物掉落物的逻辑
        ItemEntity droppedItem = new ItemEntity(level, pos.x, pos.y, pos.z, stack, 0, 0, 0);//三个0取消随机动量
        droppedItem.setNoPickUpDelay();
        level.addFreshEntity(droppedItem);
        return 1;
    }
    public static int summonItem(CommandSourceStack source, Vec3 pos, ItemInput itemInput, int count)
    {
        Level level = source.getLevel();
        //?if >=26.1
        ItemStack stack = new ItemStack(itemInput.item(), count);
        //?else
        //ItemStack stack = new ItemStack(itemInput.getItem(), count);
        //下面抄生物掉落物的逻辑
        ItemEntity droppedItem = new ItemEntity(level, pos.x, pos.y, pos.z, stack, 0, 0, 0);//三个0取消随机动量
        droppedItem.setNoPickUpDelay();
        level.addFreshEntity(droppedItem);
        return 1;
    }
}
