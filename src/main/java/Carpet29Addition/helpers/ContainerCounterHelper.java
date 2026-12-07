package Carpet29Addition.helpers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

public class ContainerCounterHelper
{
    public static SimpleContainer getContainerFromBoxItem(ItemStack stack)
    {
        //可能需要前置判断是否为盒子
        SimpleContainer container = new SimpleContainer(ShulkerBoxBlockEntity.CONTAINER_SIZE);//新建一个与潜影盒槽位数量相同的容器
        stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(container.items);//把物品形式的盒子里的物品都“复制”到容器里
        return container;
    }
}
