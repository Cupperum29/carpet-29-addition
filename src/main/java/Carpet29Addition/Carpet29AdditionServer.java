package Carpet29Addition;

import Carpet29Addition.commands.ItemAlarmForContainerCommands;
import Carpet29Addition.recipes.ModRecipes;
import Carpet29Addition.utils.LoggerLoader;
import Carpet29Addition.network.NetworkLoader;
import Carpet29Addition.utils.CommandLoader;
import Carpet29Addition.utils.Translator;

import carpet.CarpetExtension;
import carpet.CarpetServer;
import carpet.script.CarpetScriptServer;
import carpet.script.Module;

import com.mojang.brigadier.CommandDispatcher;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class Carpet29AdditionServer implements CarpetExtension, ModInitializer
{
    public static final String MOD_ID = "carpet-29-addition";
    public static final String MOD_FANCY_NAME = "Carpet 29 Addition";
    public static final String MOD_FANCY_NAME_NO_SPACE = "Carpet29Addition";
    public static final String BASE_CATEGORY = "29";
    //scarpet脚本和库文件的路径
    private static final String SCRIPT_DIR = "assets/" + MOD_ID + "/scarpet/";
    //扫描所有需要加载的scarpet脚本文件和库文件
    private static List<Module> scanModules()
    {
        List<Module> modules = new ArrayList<>();
        ModContainer container = FabricLoader.getInstance().getModContainer(MOD_ID).orElseThrow();
        for (Path root : container.getRootPaths())
        {
            Path dir = root.resolve(SCRIPT_DIR);
            if (!Files.exists(dir)) continue;
            try (Stream<Path> stream = Files.walk(dir))
            {
                stream.filter(Files::isRegularFile)
                        .filter(p ->
                        {
                            String f = p.getFileName().toString();
                            return f.endsWith(".sc") || f.endsWith(".scl");//sc.代表脚本文件，scl代表库文件
                        })
                        .forEach(p -> modules.add(Module.fromPath(p)));
            } catch(IOException e){throw new RuntimeException("Failed to scan bundled scripts", e);}
        }
        return modules;
    }

    private static final List<Module> MODULES = scanModules();

    @Override
    public void onInitialize()//初始化时调用
    {
        CarpetServer.manageExtension(this);//把自己注册进CarpetServer.extensions
        // 注册列表中的脚本：.sc注册为规则脚本，.scl注册为内置库文件
        ModRecipes.register();//注册自定义配方（有序+无序）
        MODULES.forEach
                (module ->
                {
                    if(module.library())CarpetScriptServer.registerBuiltInApp(module);//库文件
                    else CarpetScriptServer.registerSettingsApp(module);//脚本文件
                }
                );
        //自动扫描并注册所有网络包（Carpet29Addition.network包及其子包下实现了NetworkRegistrar的类）
        //ModInitializer在客户端和服务端都会跑，所以 payload 类型和服务端接收器在两端、
        //包括单人世界的内置服务端上都能注册上，以后加网络包不用再改这里
        NetworkLoader.registerAll();
    }

    public void onGameStarted()//游戏启动时调用
    {
        CarpetServer.settingsManager.parseSettingsClass(RegistrationRules.class);//解析registeringRules.class中的所有规则，要添加规则就到这个类中添加

        /*
        指令的.requires()只在"下发指令树"那一刻求值：玩家登录时服务端按requires过滤后把指令树打包发给客户端，
        客户端据此判断某条指令是否存在（补全、红色"未知指令"、可点击指令的校验都靠它）。
        运行时改规则只改静态字段，不会重新下发指令树，于是刚打开的规则对应的指令在客户端里仍然不存在，
        必须重进世界（=重新登录）才恢复。这里在规则变更后立刻给在线玩家重新下发一次指令树，
        让/inputIntervalIterator、/hopperCounterCalculateBoxLoader这类由规则控制的指令即时生效。
        */
        CarpetServer.settingsManager.registerRuleObserver((source, changedRule, userInput) ->
        {
            if(!changedRule.categories().contains(BASE_CATEGORY))return;//只关心本模组自己分类下的规则
            MinecraftServer server = CarpetServer.minecraft_server;
            if(server == null)return;//服务器还没起来
            for(ServerPlayer player : server.getPlayerList().getPlayers())
                server.getCommands().sendCommands(player);//重新按requires计算并下发指令树
        });
    }
    @Override
    public void onTick(MinecraftServer server)
    {
        if(!server.tickRateManager().runsNormally())return;
        ItemAlarmForContainerCommands.onTick(server);
    }
    @Override
    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandBuildContext)//注册命令调用
    {
        CommandLoader.registerAll(dispatcher, commandBuildContext);
    }

    @Override
    public void registerLoggers()//注册 /log 时调用
    {
        LoggerLoader.registerAll();
    }



    @Override
    public void onPlayerLoggedIn(ServerPlayer player)//玩家登录时调用
    {

    }

    @Override
    public void onPlayerLoggedOut(ServerPlayer player)//玩家退出时调用
    {

    }

    @Override
    public Map<String, String> canHasTranslations(String lang)//获取所有翻译
    {
        return Translator.getTranslationFromResourcePath(lang);
    }
    @Override
    public String version()
    {
        return getVersion();
    }

    public static String getVersion()
    {
        return FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }
}