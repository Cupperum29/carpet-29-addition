package Carpet29Addition.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import org.apache.commons.io.IOUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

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
        @SuppressWarnings({"deprecation", "RedundantSuppression"}) // gson 永远不会移除这个方法
        Gson gson = new GsonBuilder().setLenient().create(); // setLenient : 允许在 JSON 中包含注释，即“// 这是一个注释”或“/* 这是一个注释 */”
        return gson.fromJson(jsonData, new TypeToken<Map<String, String>>() {}.getType());//将 JSON 字符串解析为 Map<String, String> 类型
    }
    //29格式的翻译键
    //格式:路径名（.分隔）+自定义结尾键名
    //Mixin类里不准用get29StyledTranslationComponent和sendSuccessTranslatableKey方法
    private static final StackWalker WALKER = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
    //这个方法仅用于方便下面的方法复制代码
    public static String get29StyledTranslationKey(String custom)
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        return WALKER.getCallerClass().getCanonicalName() + "." + custom;//获取调用该方法的路径名
                                    //getName():路径名（.分隔）+类名——内部类用$连接
                                    //getSimpleName():类名
                                    //getCanonicalName():路径名（/分隔）+类名——内部类用.连接
                                    //getPackageName():包名（.分隔）
    }

    //要输出翻译键
    //这个方法可以在Mixin类里用
    //fullTranslationComponent(fullKey)
    public static MutableComponent fullTranslationComponent(String fullKey)
    {
        return Component.translatable(fullKey);
    }
    //fullTranslationComponent(fullKey,args)
    public static MutableComponent fullTranslationComponent(String fullKey,Object... args)//带参数
    {
        return Component.translatable(fullKey,args);
    }
    //fullTranslationComponent(fullKey,color)
    public static MutableComponent fullTranslationComponent(String fullKey, ChatFormatting color)
    {
        return Component.translatable(fullKey).withStyle(color);
    }
    //fullTranslationComponent(fullKey,color,args)
    public static MutableComponent fullTranslationComponent(String fullKey, ChatFormatting color,Object... args)//带参数
    {
        return Component.translatable(fullKey,args).withStyle(color);
    }
    //只需输入自定义结尾键名，前面接上调用处的类路径
    //下面的方法不能在Mixin类和内部类里用
    //get29StyledTranslationComponent(custom)
    public static MutableComponent get29StyledTranslationComponent(String custom)//主要是指令抛异常用的无颜色方法，因为他自带红色
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        return Component.translatable(key);
    }
    public static MutableComponent get29StyledTranslationComponent(String custom,Object... args)//带参数
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        return Component.translatable(key,args);
    }
    //get29StyledTranslationComponent(custom,color)
    public static MutableComponent get29StyledTranslationComponent(String custom, ChatFormatting color)//带颜色
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        return Component.translatable(key).withStyle(color);
    }
    //get29StyledTranslationComponent(custom,color,args)
    public static MutableComponent get29StyledTranslationComponent(String custom, ChatFormatting color,Object... args)//带参数
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        return Component.translatable(key,args).withStyle(color);
    }

    //服务端给指令源发消息
    //sendSuccessTranslatableKey(source,custom)
    public static void sendSuccessTranslatableKey(CommandSourceStack source, String custom)
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendSuccess(() -> Component.translatable(key), false);
    }
    public static void sendSuccessTranslatableKey(CommandSourceStack source, String custom,Object... args)//带参数
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendSuccess(() -> Component.translatable(key,args), false);
    }
    //sendSuccessTranslatableKey(source,custom,color)
    public static void sendSuccessTranslatableKey(CommandSourceStack source, String custom, ChatFormatting color)//带颜色
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendSuccess(() -> Component.translatable(key).withStyle(color), false);
    }
    //sendSuccessTranslatableKey(source,custom,color,args)
    public static void sendSuccessTranslatableKey(CommandSourceStack source, String custom, ChatFormatting color, Object... args)//带参数
    {
        if(custom.startsWith("."))custom = custom.substring(1);
        String key = WALKER.getCallerClass().getCanonicalName() + "." + custom;
        source.sendSuccess(() -> Component.translatable(key,args).withStyle(color), false);
    }
}