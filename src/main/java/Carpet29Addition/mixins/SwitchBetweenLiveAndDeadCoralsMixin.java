package Carpet29Addition.mixins;

import Carpet29Addition.helpers.CoralConvertHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


/*
右键切换珊瑚类死活

想要右键珊瑚起效就得混入ServerPlayerGameMode类的useItemOn方法，这样服务器才知道玩家右键了珊瑚类
还得写切换死活的逻辑，限制条件为创造模式的玩家右键，然后保持颜色不变的情况下死变活，活变死
参考仙人掌扳手的代码，他是把切换的逻辑包装成一个类然后在这调用，mixin的类里只有条件判断和调用方法
感觉可以学一下，这样看上去清爽一点，方便后面其他规则来调用
仙人掌扳手的切换逻辑还有把更新抑制掉的功能，这个也得加，因为这是创造里用的功能，没抑制更新的话会很麻烦
这样还没有应用切换，算出来的数据都还在内存里没有应用到世界，需要把算出的数据变成世界中的方块
这里感觉也可以直接抄仙人掌扳手的代码
*/
@Mixin(ServerPlayerGameMode.class)
public class SwitchBetweenLiveAndDeadCoralsMixin
{
    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void switchBetweenLiveAndDeadCorals(ServerPlayer player, Level level, ItemStack itemStack, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir)
    {
        if (hand != InteractionHand.MAIN_HAND) {return;}//必须有这条，不然会处理副手的交互（处理右键交互的时候是循环主副手的），主手副手各一次，又切回去了
        BlockPos pos = hitResult.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (CoralConvertHelper.DeadAliveConvertCreative(state, level, player, hitResult)) //触发切换
        {
            cir.setReturnValue(InteractionResult.SUCCESS);
        }
    }
}