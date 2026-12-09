package Carpet29Addition.loggers;

import carpet.logging.Logger;

import net.minecraft.server.MinecraftServer;
import java.lang.reflect.Field;

/**
 * /log 注册约定。
 * <p>
 * 只要在 {@code Carpet29Addition.loggers} 包（含子包）下新建一个
 * 实现本接口、带公开无参构造器、并且声明了
 * {@code public static boolean ACCELERATOR} 字段的类，它就会被
 * {@link LoggerLoader} 自动扫描并注册，不需要再改
 * Carpet29AdditionServer#registerLoggers。
 * <p>
 * 为什么要自己声明 ACCELERATOR 字段：Carpet 的 {@link Logger} 需要一个
 * {@code public static boolean} 字段做「是否有人订阅」的加速开关，它会在玩家
 * 订阅/退订时通过反射写入这个字段（见 carpet.logging.LoggerRegistry#setAccess）。
 * 内置 logger 用的是 LoggerRegistry 里的 {@code __tps} 之类字段，扩展无法往里加字段，
 * 所以在自己的 logger 类里声明一个即可，字段名固定为 {@link #ACCELERATOR_FIELD}。
 * <p>
 * 示例（tab 栏 HUD 型 logger，数据每 20 tick 采集一次并显示在玩家列表底部）：
 * <pre>{@code
 * public final class ExampleHudLogger implements LoggerRegistrar
 * {
 *     public static boolean ACCELERATOR;
 *
 *     @Override
 *     public Logger createLogger(Field accelerator)
 *     {
 *         // 想显示在 tab 栏用 HUDLogger；想进聊天框用 Logger
 *         return new HUDLogger(accelerator, "example", null, new String[]{"a", "b"}, false);
 *     }
 *
 *     @Override
 *     public void onTick(MinecraftServer server, Logger logger)
 *     {
 *         if (!ACCELERATOR) return; // 没人订阅就完全不采集
 *         logger.log(() -> new Component[]{Component.literal("hello")});
 *     }
 * }
 * }</pre>
 * 纯聊天框型 logger（例如爆炸、弹射物这类由事件触发的日志）不需要覆写
 * {@link #onTick}，只要在自己的事件处理代码里调用
 * {@code LoggerRegistry.getLogger("example").log(...)} 即可。
 */
public interface LoggerRegistrar
{
    /** 每个 logger 类必须声明的加速字段名，必须是可写的 public static boolean */
    String ACCELERATOR_FIELD = "ACCELERATOR";

    /**
     * 创建本类要注册的 logger 实例。
     *
     * @param accelerator 本类的 {@link #ACCELERATOR_FIELD} 字段，由 {@link LoggerLoader}
     *                    反射定位后传入，直接交给 {@link Logger} / HUDLogger 构造器即可
     * @return logger 实例，其名字（{@link Logger#getLogName()}）就是 /log 后跟的那个名字
     */
    Logger createLogger(Field accelerator);

    /**
     * 每 20 tick 调用一次，用于采集数据并推送给订阅者，仅对需要主动刷新的
     * HUD 型 logger 有意义。默认空实现。
     *
     * @param server 当前服务端
     * @param logger {@link #createLogger(Field)} 返回并已注册进 Carpet 的实例，
     *               直接用它的 {@code log(...)} 方法分发消息即可
     */
    default void onTick(MinecraftServer server, Logger logger) {}
}