package Carpet29Addition.mixins;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/*
*   为什么需要这个 mixin：
*   指令的 .requires() 只在"给玩家下发指令树"那一刻求值，之后客户端一直用那份旧树判断指令是否存在
*   （补全、红色"未知指令"、可点击指令的校验都靠它）。原版只在登录、权限等级变化（op/deop）、
*   /reload 这些时机重新下发指令树——唯独不包含游戏模式变化。
*   而本模组的指令大多用 Requires.canUse / opCanUse 把"创造模式"写进了 requires：
*   玩家先用生存模式登录（此时指令树里没有这些指令），之后再切成创造模式，
*   客户端那份旧树里指令仍然是"不存在"的，只能靠开关一次规则
*   （触发 Carpet29AdditionServer 里的 ruleObserver 重发指令树）才救得回来——
*   这就是"规则明明默认开启，指令却要开关一次规则才能用"的原因。
*   这里在游戏模式变化成功后立刻给该玩家重发一次指令树，把这块缺口补上。
*   至此 requires 的三个输入全部有了对应的指令树刷新时机：
*       规则变化 -> ruleObserver（Carpet29AdditionServer）
*       权限变化 -> 原版自带
*       游戏模式变化 -> 本 mixin
* */
@Mixin(ServerPlayer.class)
public abstract class GamemodeCommandSyncMixin
{
    @Shadow @Final private MinecraftServer server;

    @Inject(method = "setGameMode", at = @At("RETURN"))
    private void carpet_29_addition$resyncCommandsOnGameModeChange(GameType mode, CallbackInfoReturnable<Boolean> cir)
    {
        if (!cir.getReturnValueZ()) return;//游戏模式没有真的变化，不用重发
        ServerPlayer self = (ServerPlayer)(Object)this;//这里的报错不用管
        if (self.connection == null) return;//登录读档阶段玩家还没挂上连接，登录流程自己会下发指令树
        this.server.getCommands().sendCommands(self);//重发指令树，让取决于创造模式的指令即时显隐
    }
}
