package Carpet29Addition.network;

import Carpet29Addition.utils.RegistrarLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static Carpet29Addition.Carpet29AdditionServer.MOD_ID;

/**
 * 自动发现并注册 {@code Carpet29Addition.network} 包（含子包）下所有
 * {@link NetworkRegistrar} 的实现类——和指令那边的 CommandLoader 一个套路。
 * <p>
 * 由 Carpet29AdditionServer#onInitialize 调用（ModInitializer 在客户端和服务端都会跑，
 * 所以 payload 类型注册两端都生效，服务端接收器在单人世界的内置服务端上也能生效）。
 * <p>
 * 以后加新的自定义网络包：在 network 包下写一个实现 NetworkRegistrar 的类就完事了，
 * 其它的什么都不用改。扫包、反射、排序在 {@link RegistrarLoader} 里，四个 Loader 共用一份。
 */
public final class NetworkLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** 要扫描的包，子包会被一并扫描 */
    private static final String NETWORK_PACKAGE = "Carpet29Addition.network";

    /** 扫描结果缓存：类路径在运行期不会变，扫一次就够 */
    private static List<NetworkRegistrar> networkInstances;

    private NetworkLoader() {}

    /** 供 Carpet29AdditionServer#onInitialize 调用 */
    public static void registerAll()
    {
        List<NetworkRegistrar> registrars = instances();
        for (NetworkRegistrar registrar : registrars)
        {
            registrar.registerPayloads();
            registrar.registerServerReceivers();
        }
        LOGGER.info("已自动注册 {} 个网络包类", registrars.size());
    }

    private static synchronized List<NetworkRegistrar> instances()
    {
        if (networkInstances != null)
        {
            return networkInstances;
        }
        //“registerPayloads()”是漏写 implements 时的提示依据
        return networkInstances = RegistrarLoader.load
                (
                        NETWORK_PACKAGE,
                        NetworkLoader.class,
                        NetworkRegistrar.class,
                        "网络包类",
                        "registerPayloads"
                );
    }
}
