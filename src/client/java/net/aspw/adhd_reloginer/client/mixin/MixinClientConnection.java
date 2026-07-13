package net.aspw.adhd_reloginer.client.mixin;

import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.aspw.adhd_reloginer.client.util.ProxyManager;
import net.minecraft.network.BandwidthDebugMonitor;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import io.netty.channel.ChannelPipeline;
import io.netty.handler.proxy.Socks5ProxyHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class MixinClientConnection {
    @Inject(method = "configureSerialization", at = @At("RETURN"))
    private static void addProxyHandler(ChannelPipeline pipeline, PacketFlow side, boolean local, BandwidthDebugMonitor packetSizeLogger, CallbackInfo ci) {
        if (!AdhdReloginerConfig.get().proxyFeaturesEnabled || side != PacketFlow.CLIENTBOUND || local) {
            return;
        }

        ProxyManager.ProxyConnection proxyConnection = ProxyManager.getActiveConnection();
        if (proxyConnection == null) {
            return;
        }

        Socks5ProxyHandler proxyHandler = proxyConnection.createHandler();
        pipeline.addFirst("proxy", proxyHandler);
    }
}
