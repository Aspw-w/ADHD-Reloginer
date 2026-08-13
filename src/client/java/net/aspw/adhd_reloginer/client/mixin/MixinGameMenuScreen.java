package net.aspw.adhd_reloginer.client.mixin;

import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.aspw.adhd_reloginer.client.screen.CreativeInventoryEditorScreen;
import net.aspw.adhd_reloginer.client.screen.PluginsCheckerScreen;
import net.aspw.adhd_reloginer.client.util.AltMan;
import net.aspw.adhd_reloginer.client.util.GomiAltsApi;
import net.aspw.adhd_reloginer.client.util.LastServerRememberer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public class MixinGameMenuScreen extends Screen {

    @Unique
    private static final String RELOGIN_TEXT = "Relogin";
    @Unique
    private static final String CLIPBOARD_TEXT = "Relog with Clip";
    @Unique
    private static final String FREE_ALT_TEXT = "Relog with Altening";
    @Unique
    private static final String MICROSOFT_TEXT = "Relog with MS";
    @Unique
    private static final String GOMI_UNBAN_TEXT = "Relog Gomi Unbanned";
    @Unique
    private static final String GOMI_BANNED_TEXT = "Relog Gomi Banned";
    @Unique
    private static final String PLUGINS_CHECKER_TEXT = "Plugins Checker";
    @Unique
    private static final String CREATIVE_EDITOR_TEXT = "Creative Inventory Editor";

    @Unique
    private Button reconnectButton;
    @Unique
    private Button clipboardLoginButton;
    @Unique
    private Button freeAltLoginButton;
    @Unique
    private Button microsoftLoginButton;
    @Unique
    private Button gomiUnbanLoginButton;
    @Unique
    private Button gomiBannedLoginButton;
    @Unique
    private Button pluginsCheckerButton;
    @Unique
    private Button creativeInventoryEditorButton;

    @Unique
    private boolean isLoggingIn = false;

    protected MixinGameMenuScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void onInit(CallbackInfo ci) {
        isLoggingIn = false;
        reconnectButton = null;
        clipboardLoginButton = null;
        freeAltLoginButton = null;
        microsoftLoginButton = null;
        gomiUnbanLoginButton = null;
        gomiBannedLoginButton = null;
        pluginsCheckerButton = null;
        creativeInventoryEditorButton = null;
    }

    @Inject(method = "createPauseMenu", at = @At("TAIL"))
    private void addRelogButtons(CallbackInfo ci) {
        if (!AdhdReloginerConfig.get().pauseMenuButtonsEnabled) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        boolean showRelogButtons = !mc.isLocalServer() && !mc.hasSingleplayerServer();
        String gomiApiKey = AdhdReloginerConfig.get().gomiAltsApiKey;
        boolean showGomiRelogButtons = showRelogButtons && gomiApiKey != null && !gomiApiKey.trim().isEmpty();
        boolean showCreativeEditorButton = AdhdReloginerConfig.get().creativeInventoryEditorEnabled
                && mc.player != null
                && mc.player.isCreative();
        if (!showRelogButtons && !showCreativeEditorButton) {
            return;
        }

        int buttonWidth = 100;
        int buttonHeight = 20;
        int gap = 4;
        int startX = this.width / 2 - (buttonWidth * 2 + gap) / 2;
        int totalRows = (showRelogButtons ? 3 : 0)
                + (showGomiRelogButtons ? 1 : 0)
                + (showCreativeEditorButton ? 1 : 0);
        int totalHeight = totalRows * buttonHeight + (totalRows - 1) * gap;
        int startY = this.height - totalHeight - 8;
        int row = 0;

        if (showRelogButtons) {
            reconnectButton = this.addRenderableWidget(Button.builder(
                    Component.literal(RELOGIN_TEXT),
                    button -> LastServerRememberer.reconnect()
            ).bounds(startX, startY + row * (buttonHeight + gap), buttonWidth, buttonHeight).build());

            clipboardLoginButton = this.addRenderableWidget(Button.builder(
                    Component.literal(CLIPBOARD_TEXT),
                    button -> {
                        if (!isLoggingIn) {
                            performClipboardRelog();
                        }
                    }
            ).bounds(startX + buttonWidth + gap, startY + row * (buttonHeight + gap), buttonWidth, buttonHeight).build());
            row++;

            freeAltLoginButton = this.addRenderableWidget(Button.builder(
                    Component.literal(FREE_ALT_TEXT),
                    button -> {
                        if (!isLoggingIn) {
                            performFreeAltRelog();
                        }
                    }
            ).bounds(startX, startY + row * (buttonHeight + gap), buttonWidth, buttonHeight).build());

            microsoftLoginButton = this.addRenderableWidget(Button.builder(
                    Component.literal(MICROSOFT_TEXT),
                    button -> {
                        if (!isLoggingIn) {
                            performMicrosoftRelog();
                        }
                    }
            ).bounds(startX + buttonWidth + gap, startY + row * (buttonHeight + gap), buttonWidth, buttonHeight).build());
            row++;

            if (showGomiRelogButtons) {
                gomiUnbanLoginButton = this.addRenderableWidget(Button.builder(
                        Component.literal(GOMI_UNBAN_TEXT),
                        button -> {
                            if (!isLoggingIn) {
                                performGomiRelog(GomiAltsApi.Pool.UNBAN, gomiUnbanLoginButton, GOMI_UNBAN_TEXT);
                            }
                        }
                ).bounds(startX, startY + row * (buttonHeight + gap), buttonWidth, buttonHeight).build());

                gomiBannedLoginButton = this.addRenderableWidget(Button.builder(
                        Component.literal(GOMI_BANNED_TEXT),
                        button -> {
                            if (!isLoggingIn) {
                                performGomiRelog(GomiAltsApi.Pool.BANNED, gomiBannedLoginButton, GOMI_BANNED_TEXT);
                            }
                        }
                ).bounds(startX + buttonWidth + gap, startY + row * (buttonHeight + gap), buttonWidth, buttonHeight).build());
                row++;
            }

            pluginsCheckerButton = this.addRenderableWidget(Button.builder(
                    Component.literal(PLUGINS_CHECKER_TEXT),
                    button -> this.minecraft.gui.setScreen(new PluginsCheckerScreen(this))
            ).bounds(startX, startY + row * (buttonHeight + gap), buttonWidth * 2 + gap, buttonHeight).build());
            row++;
        }

        if (showCreativeEditorButton) {
            creativeInventoryEditorButton = this.addRenderableWidget(Button.builder(
                    Component.literal(CREATIVE_EDITOR_TEXT),
                    button -> this.minecraft.gui.setScreen(new CreativeInventoryEditorScreen())
            ).bounds(startX, startY + row * (buttonHeight + gap), buttonWidth * 2 + gap, buttonHeight).build());
        }
    }

    @Inject(method = "removed", at = @At("TAIL"))
    private void stopMicrosoftLoginServerOnRemoved(CallbackInfo ci) {
        AltMan.cancelMicrosoftBrowserLogin();
    }

    @Unique
    private void performClipboardRelog() {
        beginLogin(clipboardLoginButton, "Logging in...");

        new Thread(() -> {
            try {
                String token = Minecraft.getInstance().keyboardHandler.getClipboard();
                boolean success = AltMan.loginWithToken(token, true);
                minecraft.execute(() -> {
                    if (success) {
                        endLoginSuccessAndReconnect();
                    } else {
                        endLoginFailed(clipboardLoginButton, CLIPBOARD_TEXT);
                    }
                });
            } catch (Exception e) {
                minecraft.execute(() -> endLoginFailed(clipboardLoginButton, CLIPBOARD_TEXT));
                e.printStackTrace();
            }
        }, "relog-clipboard").start();
    }

    @Unique
    private void performFreeAltRelog() {
        beginLogin(freeAltLoginButton, "Logging in...");

        new Thread(() -> {
            try {
                AltMan.loginWithFreeAlt();
                minecraft.execute(this::endLoginSuccessAndReconnect);
            } catch (Exception e) {
                minecraft.execute(() -> endLoginFailed(freeAltLoginButton, FREE_ALT_TEXT));
                e.printStackTrace();
            }
        }, "relog-free-alt").start();
    }

    @Unique
    private void performMicrosoftRelog() {
        beginLogin(microsoftLoginButton, "Opened Browser");

        if (!AltMan.beginMicrosoftBrowserLogin(result -> minecraft.execute(() -> {
            if (result == null) {
                endLoginFailed(microsoftLoginButton, MICROSOFT_TEXT);
            } else {
                endLoginSuccessAndReconnect();
            }
        }))) {
            endLoginFailed(microsoftLoginButton, MICROSOFT_TEXT);
        }
    }

    @Unique
    private void performGomiRelog(GomiAltsApi.Pool pool, Button targetButton, String defaultText) {
        String apiKey = AdhdReloginerConfig.get().gomiAltsApiKey;
        beginLogin(targetButton, "Buying...");

        new Thread(() -> {
            try {
                String token = GomiAltsApi.purchaseToken(apiKey, pool);
                boolean success = AltMan.loginWithToken(token, true);
                minecraft.execute(() -> {
                    if (success) {
                        endLoginSuccessAndReconnect();
                    } else {
                        endLoginFailed(targetButton, defaultText);
                    }
                });
            } catch (Exception exception) {
                minecraft.execute(() -> endLoginFailed(targetButton, defaultText));
                exception.printStackTrace();
            }
        }, "relog-gomialts").start();
    }

    @Unique
    private void beginLogin(Button targetButton, String loadingText) {
        isLoggingIn = true;
        setRelogButtonsActive(false);
        if (targetButton != null) {
            targetButton.setMessage(Component.literal(loadingText));
        }
    }

    @Unique
    private void endLoginSuccessAndReconnect() {
        isLoggingIn = false;
        LastServerRememberer.reconnect();
    }

    @Unique
    private void endLoginFailed(Button targetButton, String defaultText) {
        isLoggingIn = false;
        if (targetButton != null) {
            targetButton.setMessage(Component.literal("Failed"));
        }
        setRelogButtonsActive(true);

        new Thread(() -> {
            try {
                Thread.sleep(2000);
                minecraft.execute(() -> {
                    if (targetButton != null) {
                        targetButton.setMessage(Component.literal(defaultText));
                    }
                });
            } catch (InterruptedException ignored) {
            }
        }, "relog-reset-button").start();
    }

    @Unique
    private void setRelogButtonsActive(boolean active) {
        if (reconnectButton != null) reconnectButton.active = active;
        if (clipboardLoginButton != null) clipboardLoginButton.active = active;
        if (freeAltLoginButton != null) freeAltLoginButton.active = active;
        if (microsoftLoginButton != null) microsoftLoginButton.active = active && !AltMan.isMicrosoftLoginInProgress();
        if (gomiUnbanLoginButton != null) gomiUnbanLoginButton.active = active;
        if (gomiBannedLoginButton != null) gomiBannedLoginButton.active = active;
        if (pluginsCheckerButton != null) pluginsCheckerButton.active = active;
        if (creativeInventoryEditorButton != null) {
            creativeInventoryEditorButton.active = active
                    && AdhdReloginerConfig.get().creativeInventoryEditorEnabled
                    && minecraft != null
                    && minecraft.player != null
                    && minecraft.player.isCreative();
        }
    }
}
