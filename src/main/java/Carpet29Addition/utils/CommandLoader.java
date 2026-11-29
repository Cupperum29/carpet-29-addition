package Carpet29Addition.utils;

import com.mojang.brigadier.CommandDispatcher;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

/**
 * 自动发现并注册 {@code Carpet29Addition.commands} 包（含子包）下所有
 * {@link CommandRegistrar} 的实现类。
 * <p>
 * 开发环境与打包后的 jar 都能工作：前者走 build/classes 目录，后者走 jar 文件系统。
 */
public final class CommandLoader
{
    private static final Logger LOGGER = LoggerFactory.getLogger("carpet-29-addition");

    private static final String MOD_ID = "carpet-29-addition";
    /** 要扫描的包，子包会被一并扫描 */
    private static final String COMMAND_PACKAGE = "Carpet29Addition.commands";
    private static final String PACKAGE_PATH = COMMAND_PACKAGE.replace('.', '/');

    /** 扫描结果缓存：类路径在运行期不会变，扫一次就够 */
    private static List<CommandRegistrar> commandInstances;

    private CommandLoader() {}

    /** 供 Carpet 扩展的 registerCommands 调用 */
    public static void registerAll(CommandDispatcher<CommandSourceStack> dispatcher)
    {
        List<CommandRegistrar> commands = instances();
        for (CommandRegistrar command : commands)
        {
            command.register(dispatcher);
        }
        LOGGER.info("[carpet-29-addition] 已自动注册 {} 个命令类", commands.size());
    }

    private static synchronized List<CommandRegistrar> instances()
    {
        if (commandInstances != null)
        {
            return commandInstances;
        }

        List<CommandRegistrar> list = new ArrayList<>();
        for (String className : scanClassNames())
        {
            // 接口本身和本类都不是命令，跳过
            if (className.equals(CommandRegistrar.class.getName()) || className.equals(CommandLoader.class.getName()))
            {
                continue;
            }

            Class<?> clazz;
            try
            {
                // 不初始化，避免扫描阶段就跑静态代码块
                clazz = Class.forName(className, false, CommandLoader.class.getClassLoader());
            }
            catch (ClassNotFoundException | LinkageError e)
            {
                LOGGER.warn("[carpet-29-addition] 跳过无法加载的命令类 {}", className, e);
                continue;
            }

            if (!CommandRegistrar.class.isAssignableFrom(clazz))
            {
                // 写了 register 方法却忘了 implements CommandRegistrar，会静默漏注册，这里给出提示
                if (looksLikeCommandRegistrar(clazz))
                {
                    LOGGER.warn("[carpet-29-addition] 类 {} 有 register(CommandDispatcher) 方法但没有实现 {}，已跳过注册",
                            className, CommandRegistrar.class.getSimpleName());
                }
                continue;
            }

            if (clazz.isInterface() || Modifier.isAbstract(clazz.getModifiers()))
            {
                continue;
            }

            try
            {
                list.add((CommandRegistrar) clazz.getDeclaredConstructor().newInstance());
            }
            catch (ReflectiveOperationException e)
            {
                throw new RuntimeException("命令类 " + className + " 需要公开的无参构造器", e);
            }
        }

        // 排序让注册顺序稳定，便于复现问题
        list.sort(Comparator.comparing(a -> a.getClass().getName()));
        LOGGER.info("[carpet-29-addition] 命令自动扫描完成，共发现 {} 个命令类", list.size());
        return commandInstances = List.copyOf(list);
    }

    /**
     * 判断某个类是否"看起来想当命令类"：声明了名为 register、
     * 参数为单个 {@link CommandDispatcher} 的公开方法。
     * <p>
     * 只用来给漏写 {@code implements CommandRegistrar} 的类打提示，
     * 包里的纯工具类（没有该方法）不会被误报。
     */
    private static boolean looksLikeCommandRegistrar(Class<?> clazz)
    {
        try
        {
            var method = clazz.getDeclaredMethod("register", CommandDispatcher.class);
            return Modifier.isPublic(method.getModifiers());
        }
        catch (NoSuchMethodException | LinkageError e)
        {
            return false;
        }
    }

    /** 扫描所有候选根路径，收集 {@code xxx.class} 对应的全限定类名 */
    private static Set<String> scanClassNames()
    {
        Set<String> names = new LinkedHashSet<>();

        for (Path root : candidateRoots())
        {
            Path packageDir = resolvePackageDir(root);
            if (packageDir == null)
            {
                continue;
            }

            try (Stream<Path> stream = Files.walk(packageDir))
            {
                stream.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".class"))
                        .forEach(path ->
                        {
                            String relative = root.relativize(path).toString().replace('\\', '/');
                            while (relative.startsWith("/"))
                            {
                                relative = relative.substring(1);
                            }
                            String className = relative.substring(0, relative.length() - ".class".length())
                                    .replace('/', '.');
                            // 内部类和匿名类（Outer$Inner）不参与命令注册
                            if (!className.contains("$"))
                            {
                                names.add(className);
                            }
                        });
            }
            catch (IOException e)
            {
                throw new RuntimeException("扫描命令类失败：" + packageDir, e);
            }
        }

        if (names.isEmpty())
        {
            LOGGER.warn("[carpet-29-addition] 没有在 {} 下扫描到任何类，请检查包名或打包内容", PACKAGE_PATH);
        }
        return names;
    }

    /** 在 jar 文件系统里大小写敏感，逐级按实际目录名匹配，避免包名大小写写错就整包漏扫 */
    private static Path resolvePackageDir(Path root)
    {
        Path current = root;
        for (String segment : PACKAGE_PATH.split("/"))
        {
            if (segment.isEmpty())
            {
                continue;
            }

            Path next;
            try (Stream<Path> children = Files.list(current))
            {
                next = children.filter(Files::isDirectory)
                        .filter(path -> path.getFileName().toString().equalsIgnoreCase(segment))
                        .findFirst()
                        .orElse(null);
            }
            catch (IOException | RuntimeException e)
            {
                return null;
            }

            if (next == null)
            {
                return null;
            }
            current = next;
        }
        return current;
    }

    /** mod 的所有根路径 + 当前类所在输出目录（开发环境兜底） */
    private static List<Path> candidateRoots()
    {
        List<Path> roots = new ArrayList<>();

        FabricLoader.getInstance().getModContainer(MOD_ID)
                .ifPresent(container -> roots.addAll(container.getRootPaths()));

        // 开发环境下 getRootPaths() 有时只给出资源目录，这里用自身 class 的位置再兜一次
        try
        {
            var codeSource = CommandLoader.class.getProtectionDomain().getCodeSource();
            if (codeSource != null && codeSource.getLocation() != null)
            {
                URI uri = codeSource.getLocation().toURI();
                Path location = Paths.get(uri);
                if (Files.isDirectory(location) && Files.isDirectory(location.resolve(PACKAGE_PATH)))
                {
                    roots.add(location);
                }
            }
        }
        catch (Exception e)
        {
            LOGGER.warn("[carpet-29-addition] 无法定位自身类路径，仅使用 mod 根路径扫描", e);
        }

        return roots;
    }
}