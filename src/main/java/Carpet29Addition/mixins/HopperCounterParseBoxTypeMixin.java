package Carpet29Addition.mixins;

import Carpet29Addition.RegistrationRules;
import Carpet29Addition.utils.rules.HopperCounterParseBoxTypeInterface;
import carpet.CarpetSettings;
import carpet.helpers.HopperCounter;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HopperCounter.class)
public class HopperCounterParseBoxTypeMixin implements HopperCounterParseBoxTypeInterface
{
    @Unique
    int[] boxType = {0, 0, 0, 0, 0, 0};//{盒子总数（0）、空盒（1）、不满盒（2）、满盒（3）、纯盒（4）、杂盒（5）}总共6个数据
    @Inject(method = "add", at = @At("HEAD"))
    private void Parse(MinecraftServer server, ItemStack stack, CallbackInfo ci)
    {
        if (!(RegistrationRules.hopperCounterParseBoxType && CarpetSettings.hopperCounters)) return;
        if(stack.is(ItemTags.SHULKER_BOXES))
        {
            boxType[0]++;
            SimpleContainer box = getContainerFromBoxItem(stack);//把物品形式的盒子转变成抽象的相同槽位数的容器，方便后面判断填充度和纯杂
            //从容器里获取红石信号[0,15]，然后判断空盒、不满盒、满盒
            switch (AbstractContainerMenu.getRedstoneSignalFromContainer(box))
            {
                case 0: boxType[1]+=stack.getCount();break; //空盒
                case 15: boxType[3]+=stack.getCount();break; //满盒
                default: boxType[2]+=stack.getCount();break; //不满盒
            }
            //1.先找第一个有物品的槽位，将其设置为key，然后判断后面的非空槽位的物品是否跟key的物品类型相同
            //2.若任意一个槽位有与key不同的物品，说明是杂盒
            //3.如果遍历了所有槽位都与key相等，说明纯盒
            ItemStack key = null;
            boolean pure = true;
            for(int i =0;i<ShulkerBoxBlockEntity.CONTAINER_SIZE;i++)
            {
                ItemStack slot = box.getItem(i);
                if(key == null)//第一步
                {
                    if(!(slot.isEmpty()))
                    {
                        key = slot;
                    }
                }
                else
                {
                    if(slot.isEmpty()) continue;//如果是空槽位直接进入下一次循环，也就是判断下一个槽位的物品
                    if
                    (
                            ItemStack.isSameItemSameComponents(key, slot)
                            //原写法没法判断附魔书
//                            !key.getHoverName().getString().equals//排除同物品不同名的情况
//                                    (slot.getHoverName().getString())
//                            || !key.getItem().equals(slot.getItem())//排除同名不同物品的情况
                    )//第二步
                    {
                        boxType[5]+=stack.getCount();//杂盒
                        pure = false;
                        break;
                    }
                }
            }
            //遍历完了还没找到与key不同类型的物品，说明是纯盒（需把空盒的情况（即key从未被赋值）排除出去）
            if(key != null && pure) boxType[4]+=stack.getCount();//第三步判断纯盒
        }
    }
    @Unique
    private static SimpleContainer getContainerFromBoxItem(ItemStack stack)
    {
        SimpleContainer container = new SimpleContainer(ShulkerBoxBlockEntity.CONTAINER_SIZE);//新建一个与潜影盒槽位数量相同的容器
        stack.getOrDefault(DataComponents.CONTAINER,ItemContainerContents.EMPTY).copyInto(container.items);//把物品形式的盒子里的物品都“复制”到容器里
        return container;
    }

    @Override
    public int[] Carpet29Addition$boxType() {
        return this.boxType;
    }
}
