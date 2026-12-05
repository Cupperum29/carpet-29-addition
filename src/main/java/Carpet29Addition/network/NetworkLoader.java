package Carpet29Addition.network;

import Carpet29Addition.utils.PackageScanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 自动发现并注册 {@code Carpet29Addition.network} 包（含子包）下所有
 * {@link NetworkRegistrar} 的实现类——和指令那边的 CommandLoader 一个套路。
 * <p>
 * 由 Carpet29AdditionServer#onInitialize 调用（ModInitializer 在客户端和服务端都会跑，
 * 所以 payload 类型注册两端都生效，服务端接收器在单人世界的内置服务端上也能生效）。
 * <p>
 * 以后加新的自定义网络包：在 network 包下写一个实现 NetworkRegistrar 的类就完事了，
 * 其它的什么都不用改。
 */
public final class NetworkLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger("carpet-29-addition");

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
        LOGGER.info("[carpet-29-addition] 已自动注册 {} 个网络包类", registrars.size());
    }

    private static synchronized List<NetworkRegistrar> instances()
    {
        if (networkInstances != null)
        {
            return networkInstances;
        }

        List<NetworkRegistrar> list = new ArrayList<>();
        for (String className : PackageScanner.scanClassNames(NETWORK_PACKAGE, NetworkLoader.class))
        {
            // 接口本身和本类都不是网络包注册器，跳过
            if (className.equals(NetworkRegistrar.class.getName()) || className.equals(NetworkLoader.class.getName()))
            {
                continue;
            }

            Class<?> clazz;
            try
            {
                // 不初始化，避免扫描阶段就跑静态代码块
                clazz = Class.forName(className, false, NetworkLoader.class.getClassLoader());
            }
            catch (ClassNotFoundException | LinkageError e)
            {
                LOGGER.warn("[carpet-29-addition] 跳过无法加载的网络类 {}", className, e);
                continue;
            }

            if (!NetworkRegistrar.class.isAssignableFrom(clazz))
            {
                // 写了注册代码却忘了 implements NetworkRegistrar 的类会静默漏注册，这里给出提示
                if (looksLikeNetworkRegistrar(clazz))
                {
                    LOGGER.warn("[carpet-29-addition] 类 {} 有 registerPayloads() 方法但没有实现 {}，已跳过注册",
                            className, NetworkRegistrar.class.getSimpleName());
                }
                continue;
            }

            if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers()))
            {
                continue;
            }

            try
            {
                list.add((NetworkRegistrar) clazz.getDeclaredConstructor().newInstance());
            }
            catch (ReflectiveOperationException e)
            {
                throw new RuntimeException("网络包类 " + className + " 需要公开的无参构造器", e);
            }
        }

        // 排序让注册顺序稳定，便于复现问题
        list.sort(Comparator.comparing(a -> a.getClass().getName()));
        LOGGER.info("[carpet-29-addition] 网络包自动扫描完成，共发现 {} 个网络包类", list.size());
        return networkInstances = List.copyOf(list);
    }

    /**
     * 判断某个类是否"看起来想当网络包注册器"：声明了名为 registerPayloads 的公开方法。
     * <p>
     * 只用来给漏写 {@code implements NetworkRegistrar} 的类打提示，
     * 包里的纯工具类（没有该方法）不会被误报。
     */
    private static boolean looksLikeNetworkRegistrar(Class<?> clazz)
    {
        try
        {
            var method = clazz.getDeclaredMethod("registerPayloads");
            return Modifier.isPublic(method.getModifiers());
        }
        catch (NoSuchMethodException | LinkageError e)
        {
            return false;
        }
    }
}
