package net.aspw.adhd_reloginer.client.mixin;

import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.aspw.adhd_reloginer.client.util.ProxyManager;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MixinMinecraftClient {

    @Inject(method = "createTitle", at = @At("RETURN"), cancellable = true)
    private void appendProxyDetails(CallbackInfoReturnable<String> cir) {
        if (!AdhdReloginerConfig.get().windowTitleDetailsEnabled) {
            return;
        }

        cir.setReturnValue(ProxyManager.decorateWindowTitle(cir.getReturnValue()));
    }
}
