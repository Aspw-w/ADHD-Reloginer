package net.aspw.adhd_reloginer.client.mixin;

import com.mojang.authlib.minecraft.UserApiService;
import com.mojang.authlib.services.ProfileResult;
import com.mojang.authlib.services.signaling.MinecraftServicesSignalingService;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.User;
import net.minecraft.client.gui.screens.social.PlayerSocialManager;
import net.minecraft.client.gui.screens.social.RemoteFriendListUpdateHandler;
import net.minecraft.client.multiplayer.ProfileKeyPairManager;
import net.minecraft.client.multiplayer.chat.report.ReportingContext;
import net.minecraft.server.Services;

@Mixin(Minecraft.class)
public interface IMinecraftClient {
    @Mutable
    @Accessor("user")
    void setSession(User session);

    @Accessor("userApiService")
    UserApiService getUserApiService();

    @Mutable
    @Accessor("userApiService")
    void setUserApiService(UserApiService apiService);

    @Mutable
    @Accessor("playerSocialManager")
    void setSocialInteractionsManager(PlayerSocialManager socialInteractionsManager);

    @Accessor("remoteFriendListUpdateHandler")
    RemoteFriendListUpdateHandler getRemoteFriendListUpdateHandler();

    @Mutable
    @Accessor("remoteFriendListUpdateHandler")
    void setRemoteFriendListUpdateHandler(RemoteFriendListUpdateHandler remoteFriendListUpdateHandler);

    @Accessor("signalingClient")
    MinecraftServicesSignalingService getSignalingClient();

    @Mutable
    @Accessor("signalingClient")
    void setSignalingClient(MinecraftServicesSignalingService signalingClient);

    @Mutable
    @Accessor("reportingContext")
    void setAbuseReportContext(ReportingContext abuseReportContext);

    @Mutable
    @Accessor("profileFuture")
    void setGameProfileFuture(CompletableFuture<ProfileResult> future);

    @Mutable
    @Accessor("profileKeyPairManager")
    void setProfileKeys(ProfileKeyPairManager keys);

    @Mutable
    @Accessor("services")
    void setApiServices(Services apiServices);
}
