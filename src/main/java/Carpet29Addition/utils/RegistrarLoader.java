package Carpet29Addition.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static Carpet29Addition.Carpet29AdditionServer.MOD_ID;

/**
 * 四个自动注册器（CommandLoader、LoggerLoader、NetworkLoader、ClientNetworkLoader）共用的
 * “扫包 → 反射实例化 → 排序 → 缓存”逻辑。
 *
 * 以前这四段代码几乎一模一样，加一个新的扫描包要抄 120 行；现在每个 Loader 只剩
 * “扫描哪个包、实现哪个接口、日志里叫什么名字”这几个参数。
 *
 * 约定（和以前完全一致，别改）：
 *   1. 实现类必须有公开无参构造器；
 *   2. 内部类 / 匿名类（类名带 $）不参与扫描；
 *   3. 结果按类名排序，保证注册顺序稳定；
 *   4. 类加载用调用方 anchor 的 ClassLoader（客户端专用类只能在客户端源集里加载）。
 */
public final class RegistrarLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private RegistrarLoader() {}

    /**
     * 扫描并实例化某个包下所有实现了 registrarType 的类。
     *
     * @param packageName    要扫描的包，子包会被一并扫描
     * @param anchor         调用方的类：用来拿 ClassLoader，并在扫描结果里跳过它自己
     * @param registrarType  注册器接口
     * @param label          日志里显示的名字，例如“命令类”“/log 类”
     * @param hintMethod     漏写 implements 时，用来“认出它其实想当注册器”的方法名
     * @param hintParameters hintMethod 的参数类型（没有参数就不传）
     */
    public static <T> List<T> load(String packageName, Class<?> anchor, Class<T> registrarType,
                                   String label, String hintMethod, Class<?>... hintParameters)
    {
        List<T> list = new ArrayList<>();
        for (String className : PackageScanner.scanClassNames(packageName, anchor))
        {
            //接口本身和调用方都不是注册器，跳过
            if (className.equals(registrarType.getName()) || className.equals(anchor.getName()))
            {
                continue;
            }

            Class<?> clazz;
            try
            {
                //不初始化，避免扫描阶段就跑静态代码块
                clazz = Class.forName(className, false, anchor.getClassLoader());
            }
            catch (ClassNotFoundException | LinkageError e)
            {
                //常见于没装 Litematica 这类可选前置时，类里引用的类解析不出来
                LOGGER.warn("跳过无法加载的{} {}", label, className, e);
                continue;
            }

            if (!registrarType.isAssignableFrom(clazz))
            {
                //写了注册方法却忘了 implements 接口，会静默漏注册，这里给出提示
                if (looksLike(clazz, hintMethod, hintParameters))
                {
                    LOGGER.warn("[carpet-29-addition] 类 {} 有 {}(...) 方法但没有实现 {}，已跳过注册",
                            className, hintMethod, registrarType.getSimpleName());
                }
                continue;
            }

            if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers()))
            {
                continue;
            }

            try
            {
                list.add(registrarType.cast(clazz.getDeclaredConstructor().newInstance()));
            }
            catch (ReflectiveOperationException e)
            {
                throw new RuntimeException(label + " " + className + " 需要公开的无参构造器", e);
            }
        }

        //排序让注册顺序稳定，便于复现问题
        list.sort(Comparator.comparing(registrar -> registrar.getClass().getName()));
        LOGGER.info("[carpet-29-addition] {}自动扫描完成，共发现 {} 个", label, list.size());
        return List.copyOf(list);
    }

    /**
     * 判断某个类是否“看起来想当注册器”：声明了指定名字、指定参数、且为 public 的方法。
     * 只用来给漏写 implements 的类打提示，包里的纯工具类不会被误报。
     */
    private static boolean looksLike(Class<?> clazz, String methodName, Class<?>[] parameterTypes)
    {
        try
        {
            return Modifier.isPublic(clazz.getDeclaredMethod(methodName, parameterTypes).getModifiers());
        }
        catch (NoSuchMethodException | LinkageError e)
        {
            return false;
        }
    }
}
