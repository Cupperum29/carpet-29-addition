package Carpet29Addition.client.network;

/**
 * 客户端网络接收器注册约定。
 * <p>
 * 只要在客户端源集（src/client/java）的 {@code Carpet29Addition.client.network} 包（含子包）下
 * 新建一个实现本接口、且带公开无参构造器的类，它就会被 {@link ClientNetworkLoader} 自动扫描并注册，
 * 不需要再改 fabric.mod.json 的 client 入口——那里永远只放 Carpet29AdditionClient 一个。
 * <p>
 * 之所以单独放客户端源集：这里的类会 import {@code Minecraft}、Litematica 这类只在客户端存在的类，
 * 放进主源集的话，专用服务器上加载就会炸。
 */
public interface ClientNetworkRegistrar
{
    /**
     * 注册客户端接收器（{@code ClientPlayNetworking.registerGlobalReceiver}）。
     * <p>
     * 本方法经 ClientNetworkLoader 在 onInitializeClient 阶段被调用，只在物理客户端上执行。
     */
    void registerClientReceivers();
}
