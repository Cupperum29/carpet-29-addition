package Carpet29Addition.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

public class Translator
{
    public static Map<String, String> getTranslationFromResourcePath(String lang)
    {
        //读jar里的文件流，即读取语言文件
        InputStream langFile = Translator.class.getClassLoader().getResourceAsStream("assets/carpet-29-addition/lang/%s.json".formatted(lang));
        if(langFile == null)return Collections.emptyMap();// 没有该语言的文件则返回空映射，表示"这个语言我没有翻译"，不会NPE
        String jsonData;
        try{jsonData = IOUtils.toString(langFile, StandardCharsets.UTF_8);}
        catch(IOException e){return Collections.emptyMap();}//读取文件失败，返回空映射
        @SuppressWarnings("deprecation") // gson 永远不会移除这个方法
        Gson gson = new GsonBuilder().setLenient().create(); // setLenient : 允许在 JSON 中包含注释，即“// 这是一个注释”或“/* 这是一个注释 */”
        return gson.fromJson(jsonData, new TypeToken<Map<String, String>>() {}.getType());//将 JSON 字符串解析为 Map<String, String> 类型
    }
    //29格式的翻译键
    //格式:路径名（.分隔）+自定义结尾键名
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    public static String get29StyledTranslationKey(String custom)
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        return WALKER.getCallerClass().getCanonicalName() + "." + custom;//获取调用该方法的路径名
                                    //getName():路径名（.分隔）+类名——内部类用$连接
                                    //getSimpleName():类名
                                    //getCanonicalName():路径名（/分隔）+类名——内部类用.连接
                                    //getPackageName():包名（.分隔）
    }
    public static Component get29StyledTranslationComponent(String custom)
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        return Component.translatable(key);
    }

    public static Component get29StyledTranslationComponent(String custom, ChatFormatting color)
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        return Component.translatable(key).withStyle(color);
    }

    public static Supplier<Component> get29StyledTranslationComponentSupplier(String custom)
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        return () -> Component.translatable(key);
    }

    public static void sendSuccessTranslatableKey(CommandSourceStack source, String custom)//服务端
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendSuccess(() -> Component.translatable(key), false);
    }

    public static void sendSuccessTranslatableKey(CommandSourceStack source, String custom, ChatFormatting color)//服务端带颜色
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendSuccess(() -> Component.translatable(key).withStyle(color), false);
    }

    public static void sendFeedBackTranslatableKey(FabricClientCommandSource source, String custom)//客户端
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendFeedback(Component.translatable(key));
    }

    public static void sendFeedBackTranslatableKey(FabricClientCommandSource source, String custom, ChatFormatting color)//客户端带颜色
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendFeedback(Component.translatable(key).withStyle(color));
    }
}