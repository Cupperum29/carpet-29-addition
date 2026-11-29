package Carpet29Addition.mixins;

import carpet.fakes.ServerPlayerInterface;
import carpet.helpers.EntityPlayerActionPack;
import carpet.utils.Messenger;

import Carpet29Addition.utils.rules.InputIntervalIteratorInterface;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;


//遍历间隔因为涉及不同的tick，因此必须在tick方法里进行遍历
//之前写的是另一个方法，用的schedule(new TaskTick())
// 但是schedule不能终止计划中的遍历，想要停下只能把假人下了，重新上线他仍然会继续遍历
//因此换一种方法
@Mixin(ServerPlayer.class)
public abstract class inputIntervalIteratorServerPlayerMixin implements InputIntervalIteratorInterface
{
    @Unique
    private int totalTime = 0;//遍历所需的总时长，用于后面输出遍历进度
    @Unique
    private int currentInterval = 0;//开始遍历的间隔，开始遍历的时候就是正在遍历的间隔
    @Unique
    private int endInterval = 0;//结束遍历的间隔
    @Unique
    private int usedTimesPerInterval = 0;//每个间隔遍历的次数
    @Unique
    private int leftTimesPerInterval = 0 ;//每个间隔剩余遍历的次数，初始化为0表示开始遍历
    @Unique
    private int cooldown = 0;//距离下一次右键还剩几gt，也就是cd
    //计时只用玩家自己的tick次数，不能用服务器tick：
    ///tick freeze 期间，服务器 tickCount 照常增长，但假人根本不 tick（不右键、也不做结束判定），
    //两者一旦脱节，进度和结束判定就全部偏掉
    @Unique
    private int elapsedTicks = 0;//遍历已经进行过的玩家游戏刻数，第一次右键那一tick记为0
    @Unique
    private int finishAtElapsed = -1;//遍历结束时的 elapsedTicks，-1表示尚未安排
    @Unique
    private CommandSourceStack source;//启动遍历的指令来源
    @Unique
    private String fakePlayerName;//执行遍历的假人的名字
    @Unique
    private String starterName;//启动遍历的玩家名字
    //通过接口将指令的参数传过来再注入到tick方法里
    public void carpet_29_addition$startIntervalLoop(int n, int m, int p, int t, CommandSourceStack starter, String fakePlayerName)
    {
        this.totalTime = t;
        this.currentInterval = n;
        this.endInterval = m;
        this.usedTimesPerInterval = p;
        this.leftTimesPerInterval = p;
        this.cooldown = 0;
        this.elapsedTicks = 0;
        this.finishAtElapsed = -1;
        this.source = starter;
        this.fakePlayerName = fakePlayerName;
        this.starterName = starter.getTextName();//启动当刻快照名字，之后 source 置空也不影响播报
    }
    //终止遍历
    public void carpet_29_addition$stopIterator(CommandSourceStack viewer)
    {
        if(leftTimesPerInterval <= 0 && finishAtElapsed < 0)//为0表示遍历已完成\已停止\未开启
        {
            send(viewer, true, "r " + namePrefix() + "目前无进行中的遍历！");
            return;
        }
        this.leftTimesPerInterval = 0;//停止遍历
        this.finishAtElapsed = -1;//若正处于末尾间隔窗口，一并取消
        broadcast_29_addition$progress(viewer, true);
        this.source = null;//清启动者
    }
    /*计算并播报当前遍历进度
    播报内容：
    第一行：当前遍历进度：xx.x% （ xx gt/xx gt）
    第二行：经过的现实时长：xx.xx min
    第三行：剩余的现实时长：xx.xx min
    第四行：当前遍历的间隔：xx gt
    */
    //名字必须和接口里声明的一致，且不能加 @Unique：
    //@Unique 会把方法当成"仅本类内部使用"的辅助方法，一旦被改名就不再满足接口签名，
    //接口方法就会以 abstract 形式留在 ServerPlayer 上，调用时抛 AbstractMethodError
    public void broadcast_29_addition$progress(CommandSourceStack viewer, boolean broadcast)
    {
        if(totalTime <= 0)//从未开始过遍历，totalTime 还是初始值
        {
            send(viewer, broadcast, "r " + namePrefix() + "当前无进行中的遍历！");
            return;
        }
        int elapsed = elapsedTicks;
        if(elapsed >= totalTime)//已完整走完最后一个间隔窗口
        {
            send(viewer, broadcast, "l " + namePrefix() + "当前遍历已完成！",
                    "gi  (实际 " + elapsed + "gt / 预计 " + totalTime + "gt)");//把两个数都打出来，方便核对
            return;
        }
        //两个"进行中"的标记都归位，说明是被 stop 掉的，而不是还在跑
        boolean running = leftTimesPerInterval > 0 || finishAtElapsed >= 0;
        if(!running)
        {
            send(viewer, broadcast, "r " + namePrefix() + "遍历已停止！",
                    "gi  (实际 " + elapsed + "gt / 预计 " + totalTime + "gt)");
            send(viewer, broadcast, "y 如下为停止时的进度：");
        }
        send(viewer, broadcast, "w 启动者", "g : ", "w " + this.starterName);
        send(viewer, broadcast, "w 遍历对象", "g : ", "w " + "假人" + this.fakePlayerName);
        String percent = String.format(Locale.ROOT, "%.2f%%", elapsed / (float)totalTime * 100);//小数转百分数
        send(viewer, broadcast, "w 当前遍历进度", "g : ", "w " + percent, "gi  (" + elapsed + "gt / " + totalTime + "gt)");
        String min = String.format(Locale.ROOT, "%.2f", elapsed / 20.0 / 60.0);
        send(viewer, broadcast, "w 经过的现实时长", "g : ", "w " + min + " min");
        String leftMin = String.format(Locale.ROOT, "%.2f", (totalTime - elapsed) / 20.0 / 60.0);
        send(viewer, broadcast, "w 剩余的现实时长", "g : ", "w " + leftMin + " min");
        send(viewer, broadcast, "w 当前遍历的间隔", "g : ", "w " + currentInterval + " gt");
    }
    //假人名字前缀，名字为空时不打 "[null]"
    @Unique
    private String namePrefix()
    {
        return fakePlayerName == null ? "" : "[假人 " + fakePlayerName + " ] ";
    }
    //broadcast=true 走 Messenger.m（发给接收者并广播给管理员），false 只发给接收者本人
    @Unique
    private void send(CommandSourceStack viewer, boolean broadcast, Object... fields)
    {
        if(viewer == null) return;
        if(broadcast) Messenger.m(viewer, fields);
        else viewer.sendSystemMessage(Messenger.c(fields));
    }
    @Inject(method = "tick", at = @At(value = "HEAD"))
    private void inputIntervalIterator(CallbackInfo ci)
    {
        /*遍历原理：
            1.判断leftTimesPerInterval 是否大于0，大于0则说明正在遍历，否则说明遍历已完成\已停止\未开启
            2.冷却（cooldown）先自减再判断，减到0及以下则右键一次，右键后cd设置为玩家输入的间隔；
              否则本tick什么都不做
            3.当前间隔的遍历次数大于等于0则一直以当前间隔右键，即反复执行第二步，直至当前间隔遍历次数为0；
              降至0之后说明本间隔遍历结束，则将间隔设置为下一间隔即间隔+1
            4.最后一个间隔的窗口走完（即 elapsedTicks 达到 totalTime 那一刻）才算真正结束，而后播报完成
        */
        //第一步
        if(leftTimesPerInterval <= 0 && finishAtElapsed < 0) return;//遍历已完成\已停止\未开启则直接返回
        //末尾间隔窗口阶段：最后一组最后一次点击之后，本组还有一整个间隔窗口要走完，等走完才播报完成
        if(finishAtElapsed >= 0)
        {
            if(elapsedTicks >= finishAtElapsed)
            {
                finishAtElapsed = -1;//清理，避免下一tick重复播报
                broadcast_29_addition$progress(source, true);//此时 elapsed >= totalTime，播报"当前遍历已完成"
                this.source = null;
                this.leftTimesPerInterval = 0;
            }
            else elapsedTicks++;
            return;
        }
        //第二步
        //必须先自减再判断：若写成"cd>0 才减"，cd 从1减到0的那一tick会被白白跳过，
        //右键实际间隔就变成 间隔+1（输入4gt实际5gt），与地毯 /player use interval 的行为不一致
        cooldown--;
        if(cooldown > 0)//还没到下一次右键
        {
            elapsedTicks++;
            return;
        }
        //cd归零，本tick右键一次
        ServerPlayer self = (ServerPlayer)(Object)this;
        ((ServerPlayerInterface) self)
                .getActionPack()
                .start(EntityPlayerActionPack.ActionType.USE, EntityPlayerActionPack.Action.once());//发action pack让假人右键一次
        cooldown = currentInterval;//cd设置为玩家输入的间隔
        leftTimesPerInterval--;//当前间隔剩余右键的次数减1
        //第三步
        if(leftTimesPerInterval <= 0)//当前间隔遍历次数为0
        {
            if(currentInterval >= endInterval)//已经是最后一个间隔
            {
                //本组还有一整个间隔窗口没走完，等窗口走完才算遍历结束
                finishAtElapsed = totalTime;
                elapsedTicks++;
                return;
            }
            currentInterval++;//进入下一个间隔
            leftTimesPerInterval = usedTimesPerInterval;
        }
        elapsedTicks++;
    }
}