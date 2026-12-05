package Carpet29Addition.client.network;

import Carpet29Addition.utils.PackageScanner;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**AI生成
 * 自动发现并注册 {@code Carpet29Addition.client.network} 包（含子包）下所有
 * {@link ClientNetworkRegistrar} 的实现类——NetworkLoader 的客户端翻版。
 * <p>
 * 由 Carpet29AdditionClient#onInitializeClient 调用，只在物理客户端上执行，
 * 专用服务器上这个类根本不会被加载。
 * <p>
 * 以后加新的客户端接收器：在 client.network 包下写一个实现 ClientNetworkRegistrar 的类就完事了，
 * fabric.mod.json 一个字都不用改。
 */
public final class ClientNetworkLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger("carpet-29-addition");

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
        LOGGER.info("[carpet-29-addition] 已自动注册 {} 个客户端网络接收器", registrars.size());
    }

    private static synchronized List<ClientNetworkRegistrar> instances()
    {
        if (clientInstances != null)
        {
            return clientInstances;
        }

        List<ClientNetworkRegistrar> list = new ArrayList<>();
        for (String className : PackageScanner.scanClassNames(CLIENT_NETWORK_PACKAGE, ClientNetworkLoader.class))
        {
            // 接口本身和本类都不是客户端接收器，跳过
            if (className.equals(ClientNetworkRegistrar.class.getName()) || className.equals(ClientNetworkLoader.class.getName()))
            {
                continue;
            }

            Class<?> clazz;
            try
            {
                // 不初始化，避免扫描阶段就跑静态代码块
                clazz = Class.forName(className, false, ClientNetworkLoader.class.getClassLoader());
            }
            catch (ClassNotFoundException | LinkageError e)
            {
                // 常见于没装 Litematica 这类可选前置时，类里引用的类解析不出来
                LOGGER.warn("[carpet-29-addition] 跳过无法加载的客户端网络类 {}", className, e);
                continue;
            }

            if (!ClientNetworkRegistrar.class.isAssignableFrom(clazz))
            {
                // 写了注册代码却忘了 implements ClientNetworkRegistrar 的类会静默漏注册，这里给出提示
                if (looksLikeClientNetworkRegistrar(clazz))
                {
                    LOGGER.warn("[carpet-29-addition] 类 {} 有 registerClientReceivers() 方法但没有实现 {}，已跳过注册",
                            className, ClientNetworkRegistrar.class.getSimpleName());
                }
                continue;
            }

            if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers()))
            {
                continue;
            }

            try
            {
                list.add((ClientNetworkRegistrar) clazz.getDeclaredConstructor().newInstance());
            }
            catch (ReflectiveOperationException e)
            {
                throw new RuntimeException("客户端网络类 " + className + " 需要公开的无参构造器", e);
            }
        }

        // 排序让注册顺序稳定，便于复现问题
        list.sort(Comparator.comparing(a -> a.getClass().getName()));
        LOGGER.info("[carpet-29-addition] 客户端网络接收器自动扫描完成，共发现 {} 个", list.size());
        return clientInstances = List.copyOf(list);
    }

    /**
     * 判断某个类是否"看起来想当客户端接收器"：声明了名为 registerClientReceivers 的公开方法。
     * <p>
     * 只用来给漏写 {@code implements ClientNetworkRegistrar} 的类打提示。
     */
    private static boolean looksLikeClientNetworkRegistrar(Class<?> clazz)
    {
        try
        {
            var method = clazz.getDeclaredMethod("registerClientReceivers");
            return Modifier.isPublic(method.getModifiers());
        }
        catch (NoSuchMethodException | LinkageError e)
        {
            return false;
        }
    }
}
