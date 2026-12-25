package Carpet29Addition.client.network;

import Carpet29Addition.utils.RegistrarLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static Carpet29Addition.Carpet29AdditionServer.MOD_ID;

/**
 * 自动发现并注册 {@code Carpet29Addition.client.network} 包（含子包）下所有
 * {@link ClientNetworkRegistrar} 的实现类——NetworkLoader 的客户端翻版。
 * <p>
 * 由 Carpet29AdditionClient#onInitializeClient 调用，只在物理客户端上执行，
 * 专用服务器上这个类根本不会被加载。
 * <p>
 * 以后加新的客户端接收器：在 client.network 包下写一个实现 ClientNetworkRegistrar 的类就完事了，
 * fabric.mod.json 一个字都不用改。扫包、反射、排序在 {@link RegistrarLoader} 里。
 */
public final class ClientNetworkLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** 要扫描的包，子包会被一并扫描 */
    private static final String CLIENT_NETWORK_PACKAGE = "Carpet29Addition.client.network";

    /** 扫描结果缓存：类路径在运行期不会变，扫一次就够 */
    private static List<ClientNetworkRegistrar> clientInstances;

    private ClientNetworkLoader() {}

    /** 供 Carpet29AdditionClient#onInitializeClient 调用 */
    public static void registerAll()
    {
        List<ClientNetworkRegistrar> registrars = instances();
        for (ClientNetworkRegistrar registrar : registrars)
        {
            registrar.registerClientReceivers();
        }
        LOGGER.info("已自动注册 {} 个客户端网络接收器", registrars.size());
    }

    private static synchronized List<ClientNetworkRegistrar> instances()
    {
        if (clientInstances != null)
        {
            return clientInstances;
        }
        //“registerClientReceivers()”是漏写 implements 时的提示依据
        return clientInstances = RegistrarLoader.load
                (
                        CLIENT_NETWORK_PACKAGE,
                        ClientNetworkLoader.class,
                        ClientNetworkRegistrar.class,
                        "客户端网络接收器",
                        "registerClientReceivers"
                );
    }
}
