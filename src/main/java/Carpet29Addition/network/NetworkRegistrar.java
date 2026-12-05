package Carpet29Addition.network;

/**
 * 网络包注册约定。
 * <p>
 * 只要在 {@code Carpet29Addition.network} 包（含子包）下新建一个
 * 实现本接口、且带公开无参构造器的类，它就会被 {@link NetworkLoader} 自动扫描并注册，
 * 不需要再改 Carpet29AdditionServer#onInitialize，更不需要动 fabric.mod.json——
 * 和指令那边"实现 {@code CommandRegistrar} 就自动注册"是同一个套路。
 * <p>
 * 客户端专属的接收器（要碰 {@code Minecraft}、Litematica 这类只在客户端存在的类）不写在这里，
 * 写到客户端源集的 {@code Carpet29Addition.client.network} 包下，实现 ClientNetworkRegistrar 即可。
 */
public interface NetworkRegistrar
{
    /**
     * 注册 payload 的类型与编解码器（{@code PayloadTypeRegistry.xxx.register}）。
     * <p>
     * 本方法经 NetworkLoader 在 ModInitializer（onInitialize）阶段被调用，
     * ModInitializer 在物理客户端和物理服务端上都会执行，所以两端的类型注册都能生效。
     */
    void registerPayloads();

    /**
     * 注册服务端接收器（{@code ServerPlayNetworking.registerGlobalReceiver}）。
     * <p>
     * 同样在 onInitialize 阶段被调用，因此单人世界的内置服务端上也能生效。
     * 这个网络包没有需要服务端接收的内容时，留着默认空实现就行。
     */
    default void registerServerReceivers() {}
}
