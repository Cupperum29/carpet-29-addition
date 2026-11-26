package Carpet29Addition.utils;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

import java.util.List;

public interface HopperCounterBoxLoaderAccess
{
    List<Component> Carpet29Addition$formatWithBoxLoader(MinecraftServer server, boolean realTime, int box_Loader_Rate);
}