package Carpet29Addition.commands;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.commands.validators.Requires;
import Carpet29Addition.utils.CommandRegistrar;

import carpet.utils.Messenger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import it.unimi.dsi.fastutil.objects.Object2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongMap;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

import java.util.ArrayList;
import java.util.List;

import static Carpet29Addition.helpers.ContainerCounterHelper.getContainerFromBoxItem;
import static carpet.helpers.HopperCounter.guessColor;
import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

//计算指定范围内容器内的物品总数和各物品的数量
//模式：非盒模式和盒模式
// 盒模式：只计算盒子中装的物品的数量，不计算非盒物品的数量——/bulkItemCounter <from> <to> shulker
// 默认模式：同时计算容器内盒子里的物品和容器内物品的数量——/bulkItemCounter <from> <to>
// /bulkItemCounter litematica ?shulker ——使用投影选区计算物品数量
public class BulkItemCounterCommands implements CommandRegistrar
{
    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        LiteralArgumentBuilder<CommandSourceStack> bulkItemCounterCommands = literal("counterContainers")
                .requires(c -> RegistrationRules.bulkItemCounter && Requires.opCanUse(c));
        //盒模式
        bulkItemCounterCommands
                .then(argument("from", BlockPosArgument.blockPos())
                                .then(argument("to", BlockPosArgument.blockPos())
                                        .executes
                                                (c -> countTotalItem
                                                                (
                                                                        c.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                        false,
                                                                        false
                                                                )
                                                )
                                        .then(literal("listAll")
                                                .executes(c ->countTotalItem
                                                        (
                                                                c.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                false,
                                                                true
                                                        )
                                                         )
                                             )
                                        .then(literal("shulker")
                                                        .executes(c -> countTotalItem
                                                                (
                                                                        c.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                        true,
                                                                        false
                                                                )
                                                                 )
                                                .then(literal("listAll")
                                                        .executes(c ->countTotalItem
                                                                (
                                                                        c.getSource(),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "from"),
                                                                        BlockPosArgument.getLoadedBlockPos(c, "to"),
                                                                        true,
                                                                        true
                                                                )
                                                             )
                                                    )
                                             )
                        )
                    );
        dispatcher.register(bulkItemCounterCommands);
    }
    //容器里的盒子内的各物品的数量，照搬地毯的漏斗计数器存储物品和对应数量的写法
    private final Object2LongMap<Item> counter = new Object2LongLinkedOpenHashMap<>();
    //brigadier格式的无物品提示
    private static final SimpleCommandExceptionType noItemExceptionType
            = new SimpleCommandExceptionType(Component.literal("范围内的容器中没有物品！"));
    //无容器提示
    private static final SimpleCommandExceptionType noContainerExceptionType
            = new SimpleCommandExceptionType(Component.literal("范围内的没有容器！"));
    //盒模式执行的方法
    private int countTotalItem
    (CommandSourceStack source, BlockPos posFrom, BlockPos posTo,boolean shulker,boolean listAll)
            throws CommandSyntaxException
    {
        //将角点转化成矩形区域，给两个角点的xyz分别取大和取小，得到顺序固定的两个坐标，pos1为小，pos2为大
        //方便从小到大遍历
        int[] pos1 = new int[]
                {
                        Math.min(posFrom.getX(),posTo.getX()),
                        Math.min(posFrom.getY(), posTo.getY()),
                        Math.min(posFrom.getZ(), posTo.getZ())
                };
        int[] pos2 = new int[]
                {
                        Math.max(posFrom.getX(), posTo.getX()),
                        Math.max(posFrom.getY(), posTo.getY()),
                        Math.max(posFrom.getZ(), posTo.getZ())
                };
//        BlockPos posMin = new BlockPos(pos1[0], pos1[1], pos1[2]);//最小点
//        BlockPos posMax = new BlockPos(pos2[0], pos2[1], pos2[2]);//最大点
        boolean isContainerExist = false;
        for (int x = pos1[0]; x <= pos2[0]; x++)//三个for循环，分别遍历x、y、z轴，进行计数
        {
            for (int y = pos1[1]; y <= pos2[1]; y++)
            {
                for (int z = pos1[2]; z <= pos2[2]; z++)
                {
                    BlockEntity be = source.getLevel().getBlockEntity(new BlockPos(x, y, z));
                    if(be instanceof Container container)
                    {
                        isContainerExist = true;
                        countItemInContainer(container,shulker);
                    }
                }
            }
        }
        if(!isContainerExist) throw noContainerExceptionType.create();
        if(counter.isEmpty()) throw noItemExceptionType.create();
        //输出列表也参考漏斗计数器，先列出总数，然后给value降序排序，再给每个物品添加颜色，最后按一样的格式输出
        List<Component> items = new ArrayList<>();
        items.add(Messenger.c("w 范围内物品的总数","g : " , "w " + counter.values().longStream().sum(),"g ,","w 物品类型数量","g : ","w " + counter.size()));
        if(listAll)
        {
            items.addAll
                    (counter.object2LongEntrySet().stream().sorted((e, f)
                            -> Long.compare(f.getLongValue(), e.getLongValue())).map(e
                            ->
                    {
                        Item item = e.getKey();
                        MutableComponent itemName = Component.translatable(item.getDescriptionId());
                        Style itemStyle = itemName.getStyle();
                        TextColor color = guessColor(item, source.getLevel());
                        itemName.setStyle((color != null) ? itemStyle.withColor(color) : itemStyle.withItalic(true));
                        long count = e.getLongValue();
                        return Messenger.c("g - ", itemName, "g : ", "wb " + count);
                    }).toList());
        }
        for (int i = 0; i < items.size(); i++)
        {
            Component message = items.get(i);
            source.sendSuccess(() -> message, false);
            if(i == 19)
            {
                source.sendSuccess(() -> Messenger.c("w 剩余","b " + (items.size()-20)), false);
                break;
            }
        }
        counter.clear();
        return 1;
    }

    private void countItemInBoxItem(ItemStack stack)
    {
        if(!stack.is(ItemTags.SHULKER_BOXES)) {return;}
        //是盒子就把盒子内的物品数量和物品种类加到counter里
        SimpleContainer box = getContainerFromBoxItem(stack);//先把盒子的物品都“复制”到一个抽象的容器里
        for(int i = 0; i< ShulkerBoxBlockEntity.CONTAINER_SIZE; i++)//遍历所有槽位，累加里面的物品种类和数量
        {
            ItemStack slot = box.getItem(i);
            if(slot.isEmpty()) continue;//1.先判断槽位是否为空，为空则遍历下个槽位
            //不为空
            Item item = slot.getItem();//获取物品类型
            //给对应物品累加数量，依旧照搬地毯的漏斗计数器添加物品的写法，yysy这个写法确实nb
            counter.put(item, counter.getLong(item) + slot.getCount());
        }
    }
    private void countItemInContainer(Container container,boolean shulker)
    {
        for(ItemStack slot : container)
        {
            if(slot.isEmpty()) continue;
            if(!shulker)//默认还要计算容器内的所有物品
            {
                Item item = slot.getItem();
                counter.put(item, counter.getLong(item) + slot.getCount());
            }
            countItemInBoxItem(slot);
        }
    }
}
