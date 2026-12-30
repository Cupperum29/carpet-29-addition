package Carpet29Addition.utils;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

/**
 * 命令注册约定。
 * <p>
 * 只要在 {@code Carpet29Addition.commands} 包（含子包）下新建一个
 * 实现本接口、且带无参构造器的类，它就会被自动扫描并注册，不需要再改
 * Carpet29AdditionServer#registerCommands。
 */
public interface CommandRegistrar
{
    /**
     * 不需要构建上下文的普通指令写在这里；用不上就留空。
     *
     * @param dispatcher 服务端命令分发器
     */
    void register(CommandDispatcher<CommandSourceStack> dispatcher);

    /**
     * 需要 {@link CommandBuildContext} 才能构建参数类型（如 {@code ItemArgument.item(context)}、
     * {@code BlockArgument.block(context)}）的指令写在这里；用不上就留空。
     * <p>
     * 单参数版和本方法都会被加载器调用，所以逻辑只放在其中一个，另一个留空，否则同一条指令会被注册两次。
     *
     * @param dispatcher 服务端命令分发器
     * @param context    提供物品/方块等注册表内容的构建上下文
     */
    void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext context);
}
