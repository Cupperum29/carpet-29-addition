package Carpet29Addition.client;

import Carpet29Addition.client.network.ClientNetworkLoader;
import net.fabricmc.api.ClientModInitializer;

public class Carpet29AdditionClient implements ClientModInitializer {

    @Override
    public void onInitializeClient()
    {
        //自动扫描并注册所有客户端网络接收器（Carpet29Addition.client.network 包及其子包下实现了 ClientNetworkRegistrar 的类）
        //以后加客户端接收器不用再往 fabric.mod.json 的 client 入口里加类
        ClientNetworkLoader.registerAll();
    }
}
