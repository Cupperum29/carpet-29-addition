package Carpet29Addition.utils;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;

import static Carpet29Addition.Carpet29AdditionServer.MOD_ID;

/**
 * 自动发现并注册 {@code Carpet29Addition.commands} 包（含子包）下所有
 * {@link CommandRegistrar} 的实现类。
 * <p>
 * 开发环境与打包后的 jar 都能工作：前者走 build/classes 目录，后者走 jar 文件系统。
 * 扫包、反射、排序这些通用活儿在 {@link RegistrarLoader} 里，四个 Loader 共用一份。
 * <p>
 * 注册时单参数和双参数两个 {@code register} 都会被调用：普通指令写单参数版，
 * 需要 {@link CommandBuildContext}（例如物品/方块等注册表参数 ItemArgument.item(context)）的
 * 指令写双参数版，另一个方法留空即可（两个都写会重复注册同一条指令，不要这样）。
 */
public final class CommandLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** 要扫描的包，子包会被一并扫描 */
    private static final String COMMAND_PACKAGE = "Carpet29Addition.commands";

    /** 扫描结果缓存：类路径在运行期不会变，扫一次就够 */
    private static List<CommandRegistrar> commandInstances;

    private CommandLoader() {}

    /** 供 Carpet 扩展的 registerCommands 调用 */
    public static void registerAll(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext)
    {
        List<CommandRegistrar> commands = instances();
        for (CommandRegistrar command : commands)
        {
            //单参数：不需要构建上下文的普通指令
            command.register(dispatcher);
            //双参数：需要 CommandBuildContext 构建参数类型（ItemArgument 等）的指令
            command.register(dispatcher, buildContext);
        }
        LOGGER.info("已自动注册 {} 个命令类", commands.size());
    }

    private static synchronized List<CommandRegistrar> instances()
    {
        return Objects.requireNonNullElseGet(commandInstances, () -> commandInstances = RegistrarLoader.load
                (
                        COMMAND_PACKAGE,
                        CommandLoader.class,
                        CommandRegistrar.class,
                        "命令类",
                        "register",
                        CommandDispatcher.class,
                        CommandBuildContext.class
                ));
        //“register(CommandDispatcher, CommandBuildContext)”是漏写 implements 时的提示依据
    }
}
