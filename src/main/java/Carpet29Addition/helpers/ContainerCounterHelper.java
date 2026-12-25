package Carpet29Addition.helpers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
//? if >=26.1
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

/**
 * 读取潜影盒物品里的内容。

 * 以前的写法是每次 new 一个 27 格的 SimpleContainer，再用 copyInto 把整份内容拷进去。
 * 漏斗计数器每进来一个盒子就要走一遍，扫描 1000 个盒子 = 1000 个容器对象 + 27000 次 ItemStack 拷贝。

 * 现在直接读物品的 CONTAINER 组件（{@link DataComponents#CONTAINER}）：
 * 组件里的内容本身就是“槽位 -> 物品模板”的紧凑存储，遍历 {@code nonEmptyItems()} 就能拿到
 * 物品模板（item + count + 组件补丁），零对象分配、零拷贝。

 * 注意：nonEmptyItems() 只给**非空**槽位，顺序仍然按槽位顺序。
 */
public class ContainerCounterHelper
{
    /** 潜影盒固定 27 格、单格上限固定 64（SimpleContainer 的 getMaxStackSize() 就是 64） */
    private static final int BOX_SLOTS = ShulkerBoxBlockEntity.CONTAINER_SIZE;
    private static final int BOX_MAX_STACK = 64;

    private ContainerCounterHelper() {}

    /**
     * 直接取出盒子物品内容，不复制。
     * 盒子是空的时候会拿到 {@link ItemContainerContents#EMPTY} 这个共享常量。
     */
    public static ItemContainerContents getBoxContents(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    }

    /**
     * 盒子的填充度，对应原版红石信号的三个区间：
     * EMPTY = 0、PARTIAL = 1~14、FULL = 15。
     */
    public enum Fill { EMPTY, PARTIAL, FULL }

    /**
     * 一次遍历判断填充度，不再需要造 Container 去调原版红石信号方法。
     * <p>
     * 原版公式（27 格、单格上限 64 的容器）：
     * <pre>
     * f = Σ(count / 64) / 27
     * signal = floor(f * 14) + (非空槽位数 > 0 ? 1 : 0)
     * </pre>
     * 分母固定，所以 signal 只取决于物品总数：
     * 总数 0 → 0；总数达到 64×27 → 15；其余 → 1~14。
     */
    public static Fill fillOf(ItemContainerContents contents)
    {
        int nonEmptySlots = 0;
        long totalCount = 0;
        //? if <26.1{
        /*for (ItemStack stack : contents.nonEmptyItems())
        {
            nonEmptySlots++;
            totalCount += stack.getCount();
        }
        *///?}else{
        for (ItemStackTemplate template : contents.nonEmptyItems())
        {
            nonEmptySlots++;
            totalCount += template.count();
        }
        //?}
        if (nonEmptySlots == 0) return Fill.EMPTY;
        if (totalCount >= (long) BOX_MAX_STACK * BOX_SLOTS) return Fill.FULL;
        return Fill.PARTIAL;
    }

    /**
     * 判断两个物品模板是不是“同物品、同组件”（数量不参与比较）。
     * <p>
     * 对应原版的 {@code ItemStack.isSameItemSameComponents}。这里比较的是组件补丁
     * （只记录被改动的组件），而不是生效后的完整组件表，所以极少数“显式写入默认值”的盒子
     * 可能会被判成不同物品——正常游戏里不会遇到。
     */
    //? if <26.1{
    /*public static boolean isSameItemAndComponents(ItemStack a, ItemStack b)
    {
        return ItemStack.isSameItemSameComponents(a, b);
    }
    *///?}else{
    public static boolean isSameItemAndComponents(ItemStackTemplate a, ItemStackTemplate b)
    {
        return a.item().equals(b.item()) && a.components().equals(b.components());
    }
    //?}
    //? if <26.1{
    /*public static SimpleContainer getContainerFromBoxItem(ItemStack stack)
    {
        //可能需要前置判断是否为盒子
        SimpleContainer container = new SimpleContainer(ShulkerBoxBlockEntity.CONTAINER_SIZE);//新建一个与潜影盒槽位数量相同的容器
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(container.getItems());//把物品形式的盒子里的物品都“复制”到容器里
        return container;
    }
    *///?}
}
