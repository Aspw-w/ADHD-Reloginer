package net.aspw.adhd_reloginer.client.mixin;

import net.aspw.adhd_reloginer.client.util.PluginsChecker;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class MixinClientPacketListener {

    @Inject(method = "handleCommandSuggestions", at = @At("HEAD"), cancellable = true)
    private void capturePluginsCheckerSuggestions(ClientboundCommandSuggestionsPacket packet, CallbackInfo ci) {
        if (PluginsChecker.handleCommandSuggestions(packet)) {
            ci.cancel();
        }
    }

    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void capturePluginsCheckerChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (PluginsChecker.handleSystemChat(packet.content().getString())) {
            ci.cancel();
        }
    }
}
