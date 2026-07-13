package net.aspw.adhd_reloginer.client;

import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.aspw.adhd_reloginer.client.creative.CreativeLoader;
import net.aspw.adhd_reloginer.client.util.PluginsChecker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class Adhd_reloginerClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AdhdReloginerConfig.get();
        CreativeLoader.initializeTabs();
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> PluginsChecker.reset());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> PluginsChecker.reset());
    }
}
