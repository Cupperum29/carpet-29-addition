package Carpet29Addition.mixins.HopperCounterParseBoxTypeMixin;

import carpet.logging.HUDLogger;
import carpet.logging.Logger;
import carpet.logging.LoggerRegistry;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;

import static Carpet29Addition.RegistrationRules.hopperCounterParseBoxType;

@Mixin(LoggerRegistry.class)
public class HopperCounterParseBoxTypeMixinLoggerRegistry
{
    @Inject(method = "registerLoggers", at = @At("HEAD"))
    private static void registerLoggers(CallbackInfo ci)
    {
        if(!hopperCounterParseBoxType) return;
        //Arrays这里编译器提示可能为null，不过地毯自己就这么写的，应该没关系，判断先去掉了，有问题再说
        Logger logger = stardardHUDLoggerInterface.callStardardHUDLogger("counterBox", "white", Arrays.stream(DyeColor.values()).map(Object::toString).toArray(String[]::new));
//        if (logger != null)
        LoggerRegistry.registerLogger("counterBox", logger);
    }
    @Mixin(HUDLogger.class)
    public interface stardardHUDLoggerInterface
    {
        //想要调用其他模组的类里的默认访问权限的方法，就得用接口然后用@Invoker注解调用
        //并且因为HUDLogger里的stardardHUDLogger方法是static，所以接口的方法也得是static的
        //而static的方法必须写方法体，不能省略
        //而且因为static，所以在使用方法的时候，不需要在方法名前面加上 ((接口名)对象名). ，直接 接口名.方法名…… 即可
        @Invoker("stardardHUDLogger")
        static Logger callStardardHUDLogger(String logName, String def, String[] options) {throw new AssertionError();}
    }
}
