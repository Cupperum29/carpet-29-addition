package Carpet29Addition.utils;

import net.fabricmc.loader.api.FabricLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * 通用包扫描器：把指定包（含子包）下所有顶层类（不含内部类/匿名类）的全限定名扫出来。
 * <p>
 * 开发环境与打包后的 jar 都能工作：前者走 build/classes 目录，后者走 jar 文件系统。
 * 指令的 {@link CommandLoader}、网络包的 NetworkLoader / ClientNetworkLoader 共用这一套扫描逻辑，
 * 逻辑原先长在 CommandLoader 里，现在抽出来，免得每个加载器都抄一份。
 */
public final class PackageScanner
{
    private static final Logger LOGGER = LoggerFactory.getLogger("carpet-29-addition");

    private static final String MOD_ID = "carpet-29-addition";

    private PackageScanner() {}

    /**
     * 扫描指定包（含子包）下的所有顶层类。
     *
     * @param packageName 要扫描的包名，例如 "Carpet29Addition.commands"，子包会被一并扫描
     * @param anchor      扫描方自己的类（如 CommandLoader.class），开发环境兜底定位编译输出目录用：
     *                    anchor 类编译输出到哪个目录，就顺带把哪个目录也作为扫描根，
     *                    这样客户端源集的加载器也能找到 build/classes/java/client 下的类
     * @return 全限定类名集合，按发现顺序去重，顺序稳定
     */
    public static Set<String> scanClassNames(String packageName, Class<?> anchor)
    {
        String packagePath = packageName.replace('.', '/');
        Set<String> names = new LinkedHashSet<>();

        for (Path root : candidateRoots(anchor))
        {
            Path packageDir = resolvePackageDir(root, packagePath);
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
                            // 内部类和匿名类（Outer$Inner）不参与自动注册
                            if (!className.contains("$"))
                            {
                                names.add(className);
                            }
                        });
            }
            catch (IOException e)
            {
                throw new RuntimeException("扫描包 " + packagePath + " 失败：" + packageDir, e);
            }
        }

        if (names.isEmpty())
        {
            LOGGER.warn("[carpet-29-addition] 没有在 {} 下扫描到任何类，请检查包名或打包内容", packagePath);
        }
        return names;
    }

    /** 在 jar 文件系统里大小写敏感，逐级按实际目录名匹配，避免包名大小写写错就整包漏扫 */
    private static Path resolvePackageDir(Path root, String packagePath)
    {
        Path current = root;
        for (String segment : packagePath.split("/"))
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

    /** mod 的所有根路径 + anchor 类所在输出目录（开发环境兜底） */
    private static List<Path> candidateRoots(Class<?> anchor)
    {
        List<Path> roots = new ArrayList<>();

        FabricLoader.getInstance().getModContainer(MOD_ID)
                .ifPresent(container -> roots.addAll(container.getRootPaths()));

        // 开发环境下 getRootPaths() 有时只给出资源目录，这里用 anchor 类自身的位置再兜一次
        try
        {
            var codeSource = anchor.getProtectionDomain().getCodeSource();
            if (codeSource != null && codeSource.getLocation() != null)
            {
                URI uri = codeSource.getLocation().toURI();
                Path location = Paths.get(uri);
                if (Files.isDirectory(location))
                {
                    roots.add(location);
                }
            }
        }
        catch (Exception e)
        {
            LOGGER.warn("[carpet-29-addition] 无法定位 {} 的类路径，仅使用 mod 根路径扫描", anchor.getSimpleName(), e);
        }

        return roots;
    }
}
