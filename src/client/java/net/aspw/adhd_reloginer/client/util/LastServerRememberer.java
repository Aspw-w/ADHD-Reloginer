package net.aspw.adhd_reloginer.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public class LastServerRememberer {

    private static ServerData lastServer;

    public static void setLastServer(ServerData server) {
        lastServer = server;
    }

    public static String getLastServer() {
        return lastServer.ip;
    }

    public static void reconnect() {
        if (lastServer == null) return;
        Minecraft.getInstance().disconnectFromWorld(ClientLevel.DEFAULT_QUIT_MESSAGE);
        ConnectScreen.startConnecting(new TitleScreen(), Minecraft.getInstance(), ServerAddress.parseString(lastServer.ip), lastServer, false, null);
    }
}
