package Carpet29Addition.mixins;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.commands.KillCommand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.*;
import java.util.List;

import static Carpet29Addition.RegistrationRules.detailedKillCommandFeedback;
import static Carpet29Addition.utils.Translator.fullTranslationComponent;
import static org.spongepowered.asm.mixin.injection.At.Shift.AFTER;

@Mixin(KillCommand.class)
public class DetailedKillCommandFeedbackMixin
{
    //往方法的头部注入一个map，用于记录所有被杀的实体，key为实体的翻译键名，value为数量
    @Inject(method = "kill", at = @At("HEAD"))
    private static void createEntityCountMap(CommandSourceStack source, Collection<? extends Entity> victims, CallbackInfoReturnable<Integer> cir, @Share("entityCountMap") LocalRef<HashMap<String, Integer>> entityCountMap)
    {
        if(!detailedKillCommandFeedback)return;
        entityCountMap.set(new HashMap<>());
    }
    //? if >= 1.21.4{
                                                                                                 //往调用kill处的后面注入，因为26.2以及以下没有tracker.track(entity);
    @Inject(method = "kill", at = @At(value = "INVOKE", target = "net/minecraft/world/entity/Entity.kill(Lnet/minecraft/server/level/ServerLevel;)V", shift = AFTER))
    //?} else
    //@Inject(method = "kill", at = @At(value = "INVOKE", target = "net/minecraft/world/entity/Entity.kill()V", shift = AFTER))
    private static void addEntityCount(CommandSourceStack source, Collection<? extends Entity> victims, CallbackInfoReturnable<Integer> cir, @Share("entityCountMap") LocalRef<HashMap<String, Integer>> entityCountMap, @Local Entity entity)
    {
        if(!detailedKillCommandFeedback)return;
        HashMap<String, Integer> entityAmountMap = entityCountMap.get();
        String keyString = entity instanceof ItemEntity itemEntity ? itemEntity.getItem().getItem().getDescriptionId() : entity.getType().getDescriptionId();
        int count = entity instanceof ItemEntity itemEntity ? itemEntity.getItem().getCount() : 1;
        entityAmountMap.put(keyString, entityAmountMap.getOrDefault(keyString, 0) + count);
    }
    @Inject(method = "kill", at = @At("TAIL"))
    private static void printEntityCountMap(CommandSourceStack source, Collection<? extends Entity> victims, CallbackInfoReturnable<Integer> cir, @Share("entityCountMap") LocalRef<HashMap<String, Integer>> entityCountMap)
    {
        if(!detailedKillCommandFeedback)return;
        HashMap<String, Integer> entityAmountMap = entityCountMap.get();
        //指令自带数实体数量，这里就不用写了嘿嘿
        //降序输出
        List<Map.Entry<String, Integer>> sortedList = entityAmountMap.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).toList();
        //不能直接把翻译后的文本放进当作输出参数，因为他的语言是根据服务端的，单人档看不出来，服务端只能看到英文//get29StyledTranslationComponent(custom,color)
        sortedList.forEach(e ->source.sendSuccess(() -> fullTranslationComponent("Carpet29Addition.mixins.DetailedKillCommandFeedbackMixin.list", Component.translatable(e.getKey()), e.getValue()),false));
    }
}
