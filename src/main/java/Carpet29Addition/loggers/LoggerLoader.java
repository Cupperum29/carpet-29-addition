package Carpet29Addition.loggers;

import Carpet29Addition.utils.PackageScanner;

import carpet.logging.HUDController;
import carpet.logging.Logger;
import carpet.logging.LoggerRegistry;

import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 自动发现并注册 {@code Carpet29Addition.loggers} 包（含子包）下所有
 * {@link LoggerRegistrar} 的实现类，等价于过去在 registerLoggers 里手写的那一长串
 * {@code LoggerRegistry.registerLogger(...)} 回调。
 * <p>
 * 开发环境与打包后的 jar 都能工作：类路径扫描交给共用的 {@link PackageScanner}。
 */
public final class LoggerLoader
{
    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger("carpet-29-addition");

    /** 要扫描的包，子包会被一并扫描 */
    private static final String LOGGER_PACKAGE = "Carpet29Addition.loggers";

    /** 扫描结果缓存：类路径在运行期不会变，扫一次就够 */
    private static List<LoggerRegistrar> registrars;

    /**
     * 已注册的「注册器 + logger 实例」配对。注意这里必须复用同一个 List 实例：
     * HUD 监听器持有的是这个 List 的引用，每次服务端重新加载时只清空重填，不重新赋值。
     */
    private static final List<Registered> registered = new ArrayList<>();

    /** HUDController 的监听器列表是静态且不会被清空的，重复注册会重复执行，所以只挂一次 */
    private static boolean hudListenerRegistered;

    private LoggerLoader() {}

    /** 供 Carpet 扩展的 registerLoggers 调用；每次服务端加载都会重新注册一遍 */
    public static void registerAll()
    {
        registered.clear();

        for (LoggerRegistrar registrar : registrars())
        {
            Class<?> type = registrar.getClass();
            Field accelerator = resolveAccelerator(type);
            if (accelerator == null)
            {
                continue;
            }

            Logger logger;
            try
            {
                logger = registrar.createLogger(accelerator);
            }
            catch (RuntimeException e)
            {
                LOGGER.error("[carpet-29-addition] /log 类 {} 创建 logger 失败，已跳过", type.getName(), e);
                continue;
            }

            if (logger == null || logger.getLogName() == null || logger.getLogName().isBlank())
            {
                LOGGER.warn("[carpet-29-addition] /log 类 {} 返回了空的 logger 或空名字，已跳过", type.getName());
                continue;
            }

            // 名字重复会被 LoggerRegistry 静默覆盖，这里先挡一道，免得互相顶掉
            Logger existing = LoggerRegistry.getLogger(logger.getLogName());
            if (existing != null)
            {
                LOGGER.warn("[carpet-29-addition] /log 名字 {} 已被 {} 占用，跳过 {}",
                        logger.getLogName(), existing.getClass().getSimpleName(), type.getName());
                continue;
            }

            LoggerRegistry.registerLogger(logger.getLogName(), logger);
            registered.add(new Registered(registrar, logger));
        }

        registerHudListener();

        List<String> names = new ArrayList<>();
        registered.forEach(entry -> names.add(entry.logger().getLogName()));
        LOGGER.info("[carpet-29-addition] 已自动注册 {} 个 /log：{}", registered.size(), names);
    }

    private static synchronized List<LoggerRegistrar> registrars()
    {
        if (registrars != null)
        {
            return registrars;
        }

        List<LoggerRegistrar> list = new ArrayList<>();
        for (String className : PackageScanner.scanClassNames(LOGGER_PACKAGE, LoggerLoader.class))
        {
            // 接口本身和本类都不是 logger，跳过
            if (className.equals(LoggerRegistrar.class.getName()) || className.equals(LoggerLoader.class.getName()))
            {
                continue;
            }

            Class<?> clazz;
            try
            {
                // 不初始化，避免扫描阶段就跑静态代码块
                clazz = Class.forName(className, false, LoggerLoader.class.getClassLoader());
            }
            catch (ClassNotFoundException | LinkageError e)
            {
                LOGGER.warn("[carpet-29-addition] 跳过无法加载的 /log 类 {}", className, e);
                continue;
            }

            if (!LoggerRegistrar.class.isAssignableFrom(clazz))
            {
                // 写了 createLogger 方法却忘了 implements LoggerRegistrar，会静默漏注册，这里给出提示
                if (looksLikeLoggerRegistrar(clazz))
                {
                    LOGGER.warn("[carpet-29-addition] 类 {} 有 createLogger(Field) 方法但没有实现 {}，已跳过注册",
                            className, LoggerRegistrar.class.getSimpleName());
                }
                continue;
            }

            if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers()))
            {
                continue;
            }

            try
            {
                list.add((LoggerRegistrar) clazz.getDeclaredConstructor().newInstance());
            }
            catch (ReflectiveOperationException e)
            {
                throw new RuntimeException("/log 类 " + className + " 需要公开的无参构造器", e);
            }
        }

        // 排序让注册顺序稳定，便于复现问题
        list.sort(Comparator.comparing(registrar -> registrar.getClass().getName()));
        registrars = List.copyOf(list);
        return registrars;
    }

    /**
     * 定位 logger 类里的加速字段。必须是 public，因为 Carpet 的
     * {@code LoggerRegistry#setAccess} 是在它自己的类里用
     * {@code field.setBoolean(null, value)} 写入的，非 public 字段会抛
     * IllegalAccessException（拿不到字段则直接 NPE）。
     */
    private static Field resolveAccelerator(Class<?> type)
    {
        try
        {
            Field field = type.getField(LoggerRegistrar.ACCELERATOR_FIELD);
            int modifiers = field.getModifiers();
            if (!Modifier.isStatic(modifiers) || field.getType() != boolean.class || Modifier.isFinal(modifiers))
            {
                LOGGER.warn("[carpet-29-addition] /log 类 {} 的 {} 必须是可写的 public static boolean 字段，已跳过",
                        type.getName(), LoggerRegistrar.ACCELERATOR_FIELD);
                return null;
            }
            return field;
        }
        catch (NoSuchFieldException e)
        {
            LOGGER.warn("[carpet-29-addition] /log 类 {} 缺少 public static boolean {} 字段，已跳过",
                    type.getName(), LoggerRegistrar.ACCELERATOR_FIELD);
            return null;
        }
    }

    /**
     * 把各 logger 的 onTick 挂到 Carpet 的 HUD 刷新流程上。
     * <p>
     * 必须走 {@link HUDController#register} 而不是扩展的 onTick：HUD 内容只在
     * {@code HUDController#update_hud} 里被 clear → 填充 → 打包发送，
     * 在非刷新 tick 上 addMessage 的消息会被下一次刷新清掉。
     */
    private static void registerHudListener()
    {
        if (hudListenerRegistered)
        {
            return;
        }
        hudListenerRegistered = true;
        HUDController.register(server ->
        {
            for (Registered entry : registered)
            {
                try
                {
                    entry.registrar().onTick(server, entry.logger());
                }
                catch (RuntimeException e)
                {
                    LOGGER.error("[carpet-29-addition] /log {} 的 onTick 执行失败",
                            entry.logger().getLogName(), e);
                }
            }
        });
    }

    /**
     * 判断某个类是否"看起来想当 logger 注册器"：声明了名为 createLogger、
     * 参数为单个 {@link Field} 的公开方法。
     * <p>
     * 只用来给漏写 {@code implements LoggerRegistrar} 的类打提示，
     * 包里的纯工具类（没有该方法）不会被误报。
     */
    private static boolean looksLikeLoggerRegistrar(Class<?> clazz)
    {
        try
        {
            var method = clazz.getDeclaredMethod("createLogger", Field.class);
            return Modifier.isPublic(method.getModifiers());
        }
        catch (NoSuchMethodException | LinkageError e)
        {
            return false;
        }
    }

    /** 注册器与它创建出来的 logger 实例 */
    private record Registered(LoggerRegistrar registrar, Logger logger) {}
}