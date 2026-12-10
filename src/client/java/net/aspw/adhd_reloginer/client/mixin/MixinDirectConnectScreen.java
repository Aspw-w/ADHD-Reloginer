package net.aspw.adhd_reloginer.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.aspw.adhd_reloginer.client.util.AltMan;
import net.aspw.adhd_reloginer.client.util.GomiAltsApi;
import net.aspw.adhd_reloginer.client.util.LastServerRememberer;
import net.aspw.adhd_reloginer.client.util.ProxyManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.DirectJoinServerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DirectJoinServerScreen.class)
public class MixinDirectConnectScreen extends Screen {

    @Unique
    private static final int BUTTON_WIDTH = 96;
    @Unique
    private static final int BUTTON_HEIGHT = 20;
    @Unique
    private static final int BUTTON_GAP = 4;
    @Unique
    private static final int WIDE_BUTTON_WIDTH = BUTTON_WIDTH * 2 + BUTTON_GAP;
    @Unique
    private static final int PROXY_INPUT_WIDTH = 220;
    @Unique
    private static final int BOTTOM_MARGIN = 8;

    @Unique
    private static final String CLIP_LOGIN_TEXT = "Clip Login";
    @Unique
    private static final String FREE_ALT_TEXT = "Free Altening";
    @Unique
    private static final String MICROSOFT_LOGIN_TEXT = "MS Login";
    @Unique
    private static final String RESTORE_TEXT = "Restore";
    @Unique
    private static final String GOMI_UNBAN_TEXT = "Gomi Unbanned";
    @Unique
    private static final String GOMI_BANNED_TEXT = "Gomi Banned";

    @Final
    @Shadow
    private ServerData serverData;

    @Unique
    private Button clipboardLoginButton;
    @Unique
    private Button freeAltButton;
    @Unique
    private Button microsoftLoginButton;
    @Unique
    private Button restoreTokenButton;
    @Unique
    private Button proxyConnectButton;
    @Unique
    private EditBox proxyInputBox;
    @Unique
    private Button gomiUnbanButton;
    @Unique
    private Button gomiBannedButton;
    @Unique
    private EditBox gomiApiKeyInputBox;

    @Unique
    private Button activeLoginButton;
    @Unique
    private boolean isLoggingIn = false;
    @Unique
    private boolean isRestoring = false;
    @Unique
    private boolean isProxyConnecting = false;

    protected MixinDirectConnectScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void onInit(CallbackInfo ci) {
        clipboardLoginButton = null;
        freeAltButton = null;
        microsoftLoginButton = null;
        restoreTokenButton = null;
        proxyConnectButton = null;
        proxyInputBox = null;
        gomiUnbanButton = null;
        gomiBannedButton = null;
        gomiApiKeyInputBox = null;
        activeLoginButton = null;
        isLoggingIn = false;
        isRestoring = false;
        isProxyConnecting = ProxyManager.isConnecting();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addCustomButtons(CallbackInfo ci) {
        if (!AdhdReloginerConfig.get().directConnectButtonsEnabled) {
            return;
        }

        if (AdhdReloginerConfig.get().proxyFeaturesEnabled) {
            proxyConnectButton = this.addRenderableWidget(Button.builder(
                    Component.literal(ProxyManager.getButtonText()),
                    button -> {
                        if (!isLoggingIn && !isRestoring && !isProxyConnecting) {
                            performProxyToggle();
                        }
                    }
            ).bounds(0, 0, WIDE_BUTTON_WIDTH, BUTTON_HEIGHT).build());

            proxyInputBox = this.addRenderableWidget(new EditBox(this.font, 0, 0, PROXY_INPUT_WIDTH, BUTTON_HEIGHT, Component.literal("Proxy")));
            proxyInputBox.setMaxLength(512);
            proxyInputBox.setHint(Component.literal("host:port:username:password"));
            proxyInputBox.addFormatter((value, offset) -> FormattedCharSequence.forward(maskProxyPassword(value, offset), Style.EMPTY));
            proxyInputBox.setValue(AdhdReloginerConfig.get().proxySpec);
            proxyInputBox.setResponder(AdhdReloginerConfig::setProxySpec);
        }

        gomiUnbanButton = this.addRenderableWidget(Button.builder(
                Component.literal(GOMI_UNBAN_TEXT),
                button -> {
                    if (!isLoggingIn && !isRestoring) {
                        performGomiLogin(GomiAltsApi.Pool.UNBAN, gomiUnbanButton, GOMI_UNBAN_TEXT);
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        gomiBannedButton = this.addRenderableWidget(Button.builder(
                Component.literal(GOMI_BANNED_TEXT),
                button -> {
                    if (!isLoggingIn && !isRestoring) {
                        performGomiLogin(GomiAltsApi.Pool.BANNED, gomiBannedButton, GOMI_BANNED_TEXT);
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        gomiApiKeyInputBox = this.addRenderableWidget(new EditBox(this.font, 0, 0, PROXY_INPUT_WIDTH, BUTTON_HEIGHT, Component.literal("GomiAlts API key")));
        gomiApiKeyInputBox.setMaxLength(512);
        gomiApiKeyInputBox.setHint(Component.literal("GomiAlts API key"));
        gomiApiKeyInputBox.addFormatter((value, offset) -> FormattedCharSequence.forward("*".repeat(value.length()), Style.EMPTY));
        gomiApiKeyInputBox.setValue(AdhdReloginerConfig.get().gomiAltsApiKey);
        gomiApiKeyInputBox.setResponder(value -> {
            AdhdReloginerConfig.setGomiAltsApiKey(value);
            updateGomiButtonsActive();
        });

        clipboardLoginButton = this.addRenderableWidget(Button.builder(
                Component.literal(CLIP_LOGIN_TEXT),
                button -> {
                    if (!isLoggingIn && !isRestoring) {
                        performClipboardLogin();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        freeAltButton = this.addRenderableWidget(Button.builder(
                Component.literal(FREE_ALT_TEXT),
                button -> {
                    if (!isLoggingIn && !isRestoring) {
                        performFreeAltLogin();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        microsoftLoginButton = this.addRenderableWidget(Button.builder(
                Component.literal(MICROSOFT_LOGIN_TEXT),
                button -> {
                    if (!isLoggingIn && !isRestoring) {
                        performMicrosoftLogin();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        restoreTokenButton = this.addRenderableWidget(Button.builder(
                Component.literal(getRestoreButtonText()),
                button -> {
                    if (!isLoggingIn && !isRestoring) {
                        performRestore();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        updateButtonPositions();
        setButtonsActive(true);
    }

    @Inject(at = @At("TAIL"), method = "onSelect")
    private void onSaveAndClose(CallbackInfo ci) {
        LastServerRememberer.setLastServer(serverData);
    }

    @Inject(method = "removed", at = @At("TAIL"))
    private void stopMicrosoftLoginServerOnRemoved(CallbackInfo ci) {
        AltMan.cancelMicrosoftBrowserLogin();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean dblClick) {
        if (handleGomiButtonClick(gomiUnbanButton, event, dblClick)
                || handleGomiButtonClick(gomiBannedButton, event, dblClick)
                || handleGomiApiKeyClick(event, dblClick)) {
            return true;
        }
        return super.mouseClicked(event, dblClick);
    }

    @Unique
    private boolean handleGomiButtonClick(Button button, MouseButtonEvent event, boolean dblClick) {
        if (button == null
                || !button.active
                || !button.isVisible()
                || !button.isMouseOver(event.x(), event.y())
                || !button.mouseClicked(event, dblClick)) {
            return false;
        }

        if (button.shouldTakeFocusAfterInteraction()) {
            this.setFocused(button);
            if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                this.setDragging(true);
            }
        }
        return true;
    }

    @Unique
    private boolean handleGomiApiKeyClick(MouseButtonEvent event, boolean dblClick) {
        if (gomiApiKeyInputBox == null
                || !gomiApiKeyInputBox.active
                || !gomiApiKeyInputBox.isVisible()
                || !gomiApiKeyInputBox.isMouseOver(event.x(), event.y())
                || !gomiApiKeyInputBox.mouseClicked(event, dblClick)) {
            return false;
        }

        if (gomiApiKeyInputBox.shouldTakeFocusAfterInteraction()) {
            this.setFocused(gomiApiKeyInputBox);
            if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                this.setDragging(true);
            }
        }
        return true;
    }

    @Unique
    private void performClipboardLogin() {
        beginLogin(clipboardLoginButton);

        new Thread(() -> {
            try {
                String token = Minecraft.getInstance().keyboardHandler.getClipboard();
                boolean success = AltMan.loginWithToken(token, true);
                minecraft.execute(() -> {
                    if (success) {
                        finishLoginSuccess(clipboardLoginButton, CLIP_LOGIN_TEXT);
                    } else {
                        finishLoginFailed(clipboardLoginButton, CLIP_LOGIN_TEXT);
                    }
                });
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(clipboardLoginButton, CLIP_LOGIN_TEXT));
                exception.printStackTrace();
            }
        }, "direct-connect-clipboard-login").start();
    }

    @Unique
    private void performFreeAltLogin() {
        beginLogin(freeAltButton);

        new Thread(() -> {
            try {
                AltMan.LoginResult loginResult = AltMan.loginWithFreeAlt();
                minecraft.execute(() -> {
                    String username = loginResult.getUsername();
                    finishLoginMessage(freeAltButton, username == null || username.isEmpty() ? "Success" : username, FREE_ALT_TEXT);
                });
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(freeAltButton, FREE_ALT_TEXT));
                exception.printStackTrace();
            }
        }, "direct-connect-free-alt-login").start();
    }

    @Unique
    private void performGomiLogin(GomiAltsApi.Pool pool, Button targetButton, String defaultText) {
        String apiKey = gomiApiKeyInputBox == null ? "" : gomiApiKeyInputBox.getValue();
        AdhdReloginerConfig.setGomiAltsApiKey(apiKey);
        beginLogin(targetButton);
        if (targetButton != null) {
            targetButton.setMessage(Component.literal("Buying"));
        }

        new Thread(() -> {
            try {
                String token = GomiAltsApi.purchaseToken(apiKey, pool);
                boolean success = AltMan.loginWithToken(token, true);
                minecraft.execute(() -> {
                    if (success) {
                        finishLoginSuccess(targetButton, defaultText);
                    } else {
                        finishLoginFailed(targetButton, defaultText);
                    }
                });
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(targetButton, defaultText));
                exception.printStackTrace();
            }
        }, "direct-connect-gomialts-login").start();
    }

    @Unique
    private void performMicrosoftLogin() {
        beginLogin(microsoftLoginButton);
        if (microsoftLoginButton != null) {
            microsoftLoginButton.setMessage(Component.literal("Opened Browser"));
        }

        if (!AltMan.beginMicrosoftBrowserLogin(result -> minecraft.execute(() -> {
            if (result == null) {
                finishLoginFailed(microsoftLoginButton, MICROSOFT_LOGIN_TEXT);
            } else {
                finishLoginMessage(microsoftLoginButton, result.getUsername(), MICROSOFT_LOGIN_TEXT);
            }
        }))) {
            finishLoginFailed(microsoftLoginButton, MICROSOFT_LOGIN_TEXT);
        }
    }

    @Unique
    private void performRestore() {
        isRestoring = true;
        setButtonsActive(false);
        restoreTokenButton.setMessage(Component.literal("Restoring"));

        new Thread(() -> {
            try {
                boolean restored = AltMan.restoreTokenToLastAcc();
                minecraft.execute(() -> finishRestoreMessage(restored ? "Restored" : "Failed"));
            } catch (Exception exception) {
                minecraft.execute(() -> finishRestoreMessage("Failed"));
                exception.printStackTrace();
            }
        }, "direct-connect-restore-token").start();
    }

    @Unique
    private void beginLogin(Button targetButton) {
        isLoggingIn = true;
        activeLoginButton = targetButton;
        setButtonsActive(false);
        if (targetButton != null) {
            targetButton.setMessage(Component.literal("Logging in"));
        }
    }

    @Unique
    private void finishLoginSuccess(Button targetButton, String defaultText) {
        String username = AltMan.lastLoginUsername;
        finishLoginMessage(targetButton, username == null || username.isEmpty() ? "Success" : username, defaultText);
    }

    @Unique
    private void finishLoginFailed(Button targetButton, String defaultText) {
        finishLoginMessage(targetButton, "Failed", defaultText);
    }

    @Unique
    private void finishLoginMessage(Button targetButton, String message, String defaultText) {
        isLoggingIn = false;
        activeLoginButton = null;
        if (targetButton != null) {
            targetButton.setMessage(Component.literal(message));
        }

        new Thread(() -> {
            try {
                Thread.sleep(2000);
                minecraft.execute(() -> {
                    if (targetButton != null) {
                        targetButton.setMessage(Component.literal(defaultText));
                    }
                    if (!isRestoring) {
                        setButtonsActive(true);
                    }
                });
            } catch (InterruptedException ignored) {
            }
        }, "direct-connect-login-reset").start();
    }

    @Unique
    private void finishRestoreMessage(String message) {
        isRestoring = false;
        if (restoreTokenButton != null) {
            restoreTokenButton.setMessage(Component.literal(message));
        }

        new Thread(() -> {
            try {
                Thread.sleep(2000);
                minecraft.execute(() -> {
                    if (restoreTokenButton != null) {
                        restoreTokenButton.setMessage(Component.literal(getRestoreButtonText()));
                    }
                    if (!isLoggingIn) {
                        setButtonsActive(true);
                    }
                });
            } catch (InterruptedException ignored) {
            }
        }, "direct-connect-restore-reset").start();
    }

    @Unique
    private void setButtonsActive(boolean active) {
        if (clipboardLoginButton != null) clipboardLoginButton.active = active;
        if (freeAltButton != null) freeAltButton.active = active;
        if (microsoftLoginButton != null) microsoftLoginButton.active = active && !AltMan.isMicrosoftLoginInProgress();
        if (restoreTokenButton != null) {
            if (!isRestoring) {
                restoreTokenButton.setMessage(Component.literal(getRestoreButtonText()));
            }
            restoreTokenButton.active = active && AltMan.canRestoreTokenToLastAcc();
        }
        if (proxyConnectButton != null) proxyConnectButton.active = active && !isProxyConnecting;
        if (proxyInputBox != null) proxyInputBox.active = active && !isProxyConnecting && !ProxyManager.isProxyActive();
        if (gomiApiKeyInputBox != null) gomiApiKeyInputBox.active = active;
        updateGomiButtonsActive(active);
    }

    @Unique
    private void updateGomiButtonsActive() {
        updateGomiButtonsActive(!isLoggingIn && !isRestoring && !isProxyConnecting);
    }

    @Unique
    private void updateGomiButtonsActive(boolean active) {
        boolean hasApiKey = gomiApiKeyInputBox != null && !gomiApiKeyInputBox.getValue().trim().isEmpty();
        if (gomiUnbanButton != null) gomiUnbanButton.active = active && hasApiKey;
        if (gomiBannedButton != null) gomiBannedButton.active = active && hasApiKey;
    }

    @Unique
    private void updateButtonPositions() {
        int startX = this.width / 2 - WIDE_BUTTON_WIDTH / 2;
        int inputWidth = Math.max(80, Math.min(PROXY_INPUT_WIDTH, this.width - 16 - WIDE_BUTTON_WIDTH - BUTTON_GAP));
        int formStartX = this.width / 2 - (WIDE_BUTTON_WIDTH + BUTTON_GAP + inputWidth) / 2;
        int rowCount = (proxyConnectButton == null ? 0 : 1) + 3;
        int startY = this.height - (BUTTON_HEIGHT * rowCount + BUTTON_GAP * (rowCount - 1) + BOTTOM_MARGIN);

        int buttonsStartY = startY;
        if (proxyConnectButton != null) {
            proxyConnectButton.setPosition(formStartX, startY);
            if (proxyInputBox != null) {
                proxyInputBox.setWidth(inputWidth);
                proxyInputBox.setPosition(formStartX + WIDE_BUTTON_WIDTH + BUTTON_GAP, startY);
            }
            buttonsStartY += BUTTON_HEIGHT + BUTTON_GAP;
        }

        if (gomiUnbanButton != null) gomiUnbanButton.setPosition(formStartX, buttonsStartY);
        if (gomiBannedButton != null) gomiBannedButton.setPosition(formStartX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY);
        if (gomiApiKeyInputBox != null) {
            gomiApiKeyInputBox.setWidth(inputWidth);
            gomiApiKeyInputBox.setPosition(formStartX + WIDE_BUTTON_WIDTH + BUTTON_GAP, buttonsStartY);
        }
        buttonsStartY += BUTTON_HEIGHT + BUTTON_GAP;

        if (clipboardLoginButton != null) clipboardLoginButton.setPosition(startX, buttonsStartY);
        if (microsoftLoginButton != null) microsoftLoginButton.setPosition(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY);
        if (freeAltButton != null) freeAltButton.setPosition(startX, buttonsStartY + BUTTON_HEIGHT + BUTTON_GAP);
        if (restoreTokenButton != null) restoreTokenButton.setPosition(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY + BUTTON_HEIGHT + BUTTON_GAP);
    }

    @Unique
    private void performProxyToggle() {
        if (ProxyManager.isProxyActive()) {
            ProxyManager.disconnectProxy();
            refreshProxyButtonText();
            setButtonsActive(true);
            return;
        }

        isProxyConnecting = true;
        setButtonsActive(false);
        if (proxyConnectButton != null) {
            proxyConnectButton.setMessage(Component.literal(ProxyManager.getButtonText()));
        }

        String proxySpec = proxyInputBox == null ? "" : proxyInputBox.getValue();
        AdhdReloginerConfig.setProxySpec(proxySpec);
        if (!ProxyManager.beginProxyConnect(proxySpec, result -> minecraft.execute(() -> finishProxyConnect(result)))) {
            isProxyConnecting = ProxyManager.isConnecting();
            refreshProxyButtonText();
            if (!isLoggingIn && !isRestoring) {
                setButtonsActive(true);
            }
        }
    }

    @Unique
    private void finishProxyConnect(ProxyManager.ConnectResult result) {
        isProxyConnecting = false;
        if (result.success()) {
            refreshProxyButtonText();
            if (!isLoggingIn && !isRestoring) {
                setButtonsActive(true);
            }
            return;
        }

        if (proxyConnectButton != null) {
            proxyConnectButton.setMessage(Component.literal("Proxy Failed"));
        }

        new Thread(() -> {
            try {
                Thread.sleep(2000);
                minecraft.execute(() -> {
                    refreshProxyButtonText();
                    if (!isLoggingIn && !isRestoring) {
                        setButtonsActive(true);
                    }
                });
            } catch (InterruptedException ignored) {
            }
        }, "direct-connect-proxy-reset").start();
    }

    @Unique
    private void refreshProxyButtonText() {
        if (proxyConnectButton != null) {
            proxyConnectButton.setMessage(Component.literal(ProxyManager.getButtonText()));
        }
    }

    @Unique
    private String getRestoreButtonText() {
        String username = AltMan.getRestoreTargetUsername();
        return username == null ? RESTORE_TEXT : "Restore to " + username;
    }

    @Unique
    private String maskProxyPassword(String value, int offset) {
        if (value == null || value.isEmpty()) {
            return "";
        }

        String fullValue = proxyInputBox == null ? value : proxyInputBox.getValue();
        int colonCount = 0;
        int passwordStart = -1;
        for (int index = 0; index < fullValue.length(); index++) {
            if (fullValue.charAt(index) == ':' && ++colonCount == 3) {
                passwordStart = index + 1;
                break;
            }
        }

        if (passwordStart < 0) {
            return value;
        }

        StringBuilder masked = new StringBuilder(value.length());
        for (int index = 0; index < value.length(); index++) {
            masked.append(offset + index >= passwordStart ? '*' : value.charAt(index));
        }
        return masked.toString();
    }
}
