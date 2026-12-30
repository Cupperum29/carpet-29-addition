package Carpet29Addition.mixins;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static Carpet29Addition.RegistrationRules.snowGolemFreezeWater;
//? if >= 1.21.11{
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
//?} else{
/*import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.animal.SnowGolem;
*///?}
@Mixin(SnowGolem.class)
public abstract class SnowGolemFreezeWaterMixin extends AbstractGolem
{
    protected SnowGolemFreezeWaterMixin(EntityType<? extends AbstractGolem> type, Level level){super(type, level);}
    //1.21.11的混淆导致开发环境和实际游玩时的参数不同，导致Mixin失效
    //开发环境用的是mojmap映射，对应之前写的jkl
    //实际游玩时用的是官方混淆jar + intermediary，对应$$3、$$4、$$5
    //原本WaterToIce方法的参数@local写死的jkl，所以到实际游玩对应补上$$3、$$4、$$5，于是就mixin失败了
    @Inject(method = "aiStep", at = @At(value = "INVOKE", target = "net/minecraft/world/level/Level.getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private void WaterToIce(CallbackInfo ci, @Local BlockPos snowPos)
    {
        if (!snowGolemFreezeWater) return;
        BlockPos icePos = snowPos.below();
        if (level().getBlockState(icePos).is(Blocks.WATER))
        {
            level().setBlockAndUpdate(icePos, Blocks.ICE.defaultBlockState());
        }
    }
}
