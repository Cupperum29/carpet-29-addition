package carpet29Addition.utils;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

/**
 * 命令注册约定。
 * <p>
 * 只要在 {@code carpet29Addition.commands} 包（含子包）下新建一个
 * 实现本接口、且带无参构造器的类，它就会被自动扫描并注册，不需要再改
 * carpet29AdditionServer#registerCommands。
 */
public interface commandRegistrar
{
    /**
     * 把本类负责的命令挂到 dispatcher 上。
     *
     * @param dispatcher 服务端命令分发器
     */
    void register(CommandDispatcher<CommandSourceStack> dispatcher);
}
