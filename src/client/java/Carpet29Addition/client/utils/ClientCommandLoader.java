package Carpet29Addition.client.utils;

import Carpet29Addition.utils.RegistrarLoader;

import com.mojang.brigadier.CommandDispatcher;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.commands.CommandBuildContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static Carpet29Addition.Carpet29AdditionServer.MOD_ID;

/**
 * 自动发现并注册 {@code Carpet29Addition.client.commands} 包（含子包）下所有
 * {@link ClientCommandRegistrar} 的实现类——CommandLoader 的客户端翻版。
 * <p>
 * 由 Carpet29AdditionClient#onInitializeClient 挂到
 * {@code ClientCommandRegistrationCallback} 上，只在物理客户端上执行，
 * 专用服务器上这个类根本不会被加载。
 * <p>
 * 以后加新的客户端指令：在 client.commands 包下写一个实现 ClientCommandRegistrar 的类就完事了，
 * Carpet29AdditionClient 和 fabric.mod.json 一个字都不用改。扫包、反射、排序在 {@link RegistrarLoader} 里。
 * <p>
 * 注册回调每次进世界（收到服务器的命令树）都会触发一次，所以实例结果做了缓存，扫包只做一遍。
 */
public final class ClientCommandLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** 要扫描的包，子包会被一并扫描 */
    private static final String CLIENT_COMMAND_PACKAGE = "Carpet29Addition.client.commands";

    /** 扫描结果缓存：类路径在运行期不会变，扫一次就够 */
    private static List<ClientCommandRegistrar> clientCommandInstances;

    private ClientCommandLoader() {}

    /** 供 Carpet29AdditionClient 里的 ClientCommandRegistrationCallback 调用 */
    public static void registerAll(CommandDispatcher<FabricClientCommandSource> dispatcher, CommandBuildContext buildContext)
    {
        List<ClientCommandRegistrar> commands = instances();
        for (ClientCommandRegistrar command : commands)
        {
            command.register(dispatcher, buildContext);
        }
        LOGGER.info("已自动注册 {} 个客户端指令类", commands.size());
    }

    private static synchronized List<ClientCommandRegistrar> instances()
    {
        if (clientCommandInstances != null)
        {
            return clientCommandInstances;
        }
        //“register(CommandDispatcher, CommandBuildContext)”是漏写 implements 时的提示依据
        return clientCommandInstances = RegistrarLoader.load
                (
                        CLIENT_COMMAND_PACKAGE,
                        ClientCommandLoader.class,
                        ClientCommandRegistrar.class,
                        "客户端指令类",
                        "register",
                        CommandDispatcher.class,
                        CommandBuildContext.class
                );
    }
}