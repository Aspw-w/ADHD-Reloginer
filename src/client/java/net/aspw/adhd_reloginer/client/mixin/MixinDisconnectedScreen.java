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
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisconnectedScreen.class)
public class MixinDisconnectedScreen extends Screen {

    @Unique
    private static final int BUTTON_WIDTH = 112;
    @Unique
    private static final int BUTTON_HEIGHT = 20;
    @Unique
    private static final int BUTTON_GAP = 4;
    @Unique
    private static final int WIDE_BUTTON_WIDTH = BUTTON_WIDTH * 2 + BUTTON_GAP;
    @Unique
    private static final int PROXY_INPUT_WIDTH = 220;
    @Unique
    private static final int LEFT_MARGIN = 8;
    @Unique
    private static final int BOTTOM_MARGIN = 8;

    @Unique
    private static final String RELOGIN_TEXT = "Relogin";
    @Unique
    private static final String CLIP_TEXT = "Relog with Clip";
    @Unique
    private static final String ALTENING_TEXT = "Relog with Altening";
    @Unique
    private static final String MICROSOFT_LOGIN_TEXT = "Relog with MS";
    @Unique
    private static final String GOMI_UNBAN_TEXT = "Relog with Gomi Unbanned";
    @Unique
    private static final String GOMI_BANNED_TEXT = "Relog with Gomi Banned";

    @Unique
    private Button reconnectButton;
    @Unique
    private Button clipLoginButton;
    @Unique
    private Button freeAltLoginButton;
    @Unique
    private Button microsoftLoginButton;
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
    private boolean isProxyConnecting = false;

    protected MixinDisconnectedScreen(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void onInit(CallbackInfo ci) {
        reconnectButton = null;
        clipLoginButton = null;
        freeAltLoginButton = null;
        microsoftLoginButton = null;
        proxyConnectButton = null;
        proxyInputBox = null;
        gomiUnbanButton = null;
        gomiBannedButton = null;
        gomiApiKeyInputBox = null;
        activeLoginButton = null;
        isLoggingIn = false;
        isProxyConnecting = ProxyManager.isConnecting();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addCustomButtons(CallbackInfo ci) {
        if (!AdhdReloginerConfig.get().disconnectedScreenButtonsEnabled) {
            return;
        }

        if (AdhdReloginerConfig.get().proxyFeaturesEnabled) {
            proxyConnectButton = this.addRenderableWidget(Button.builder(
                    Component.literal(ProxyManager.getButtonText()),
                    button -> {
                        if (!isLoggingIn && !isProxyConnecting) {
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
                    if (!isLoggingIn) {
                        performGomiLogin(GomiAltsApi.Pool.UNBAN, gomiUnbanButton, GOMI_UNBAN_TEXT);
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        gomiBannedButton = this.addRenderableWidget(Button.builder(
                Component.literal(GOMI_BANNED_TEXT),
                button -> {
                    if (!isLoggingIn) {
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

        reconnectButton = this.addRenderableWidget(Button.builder(
                Component.literal(RELOGIN_TEXT),
                button -> {
                    if (!isLoggingIn) {
                        LastServerRememberer.reconnect();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        clipLoginButton = this.addRenderableWidget(Button.builder(
                Component.literal(CLIP_TEXT),
                button -> {
                    if (!isLoggingIn) {
                        performClipLogin();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        freeAltLoginButton = this.addRenderableWidget(Button.builder(
                Component.literal(ALTENING_TEXT),
                button -> {
                    if (!isLoggingIn) {
                        performFreeAltLogin();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        microsoftLoginButton = this.addRenderableWidget(Button.builder(
                Component.literal(MICROSOFT_LOGIN_TEXT),
                button -> {
                    if (!isLoggingIn) {
                        performMicrosoftLogin();
                    }
                }
        ).bounds(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT).build());

        updateButtonPositions();
        setButtonsActive(true);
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
                || !button.visible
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
    private void performClipLogin() {
        beginLogin(clipLoginButton);

        new Thread(() -> {
            try {
                String token = Minecraft.getInstance().keyboardHandler.getClipboard();
                if (token == null || token.trim().isEmpty()) {
                    minecraft.execute(() -> finishLoginFailed(clipLoginButton, CLIP_TEXT));
                    return;
                }

                boolean success = AltMan.loginWithToken(token, true);
                minecraft.execute(() -> {
                    if (success) {
                        finishLoginSuccessAndReconnect();
                    } else {
                        finishLoginFailed(clipLoginButton, CLIP_TEXT);
                    }
                });
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(clipLoginButton, CLIP_TEXT));
                exception.printStackTrace();
            }
        }, "disconnected-clip-login").start();
    }

    @Unique
    private void performFreeAltLogin() {
        beginLogin(freeAltLoginButton);

        new Thread(() -> {
            try {
                AltMan.loginWithFreeAlt();
                minecraft.execute(this::finishLoginSuccessAndReconnect);
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(freeAltLoginButton, ALTENING_TEXT));
                exception.printStackTrace();
            }
        }, "disconnected-free-alt-login").start();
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
                        finishLoginSuccessAndReconnect();
                    } else {
                        finishLoginFailed(targetButton, defaultText);
                    }
                });
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(targetButton, defaultText));
                exception.printStackTrace();
            }
        }, "disconnected-gomialts-login").start();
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
                finishLoginSuccessAndReconnect();
            }
        }))) {
            finishLoginFailed(microsoftLoginButton, MICROSOFT_LOGIN_TEXT);
        }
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
    private void finishLoginSuccessAndReconnect() {
        isLoggingIn = false;
        activeLoginButton = null;
        LastServerRememberer.reconnect();
    }

    @Unique
    private void finishLoginFailed(Button targetButton, String defaultText) {
        isLoggingIn = false;
        activeLoginButton = null;
        if (targetButton != null) {
            targetButton.setMessage(Component.literal("Failed"));
        }
        setButtonsActive(true);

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
        }, "disconnected-login-reset").start();
    }

    @Unique
    private void setButtonsActive(boolean active) {
        if (reconnectButton != null) reconnectButton.active = active;
        if (clipLoginButton != null) clipLoginButton.active = active;
        if (freeAltLoginButton != null) freeAltLoginButton.active = active;
        if (microsoftLoginButton != null) microsoftLoginButton.active = active && !AltMan.isMicrosoftLoginInProgress();
        if (proxyConnectButton != null) proxyConnectButton.active = active && !isProxyConnecting;
        if (proxyInputBox != null) proxyInputBox.active = active && !isProxyConnecting && !ProxyManager.isProxyActive();
        if (gomiApiKeyInputBox != null) gomiApiKeyInputBox.active = active;
        updateGomiButtonsActive(active);
    }

    @Unique
    private void updateGomiButtonsActive() {
        updateGomiButtonsActive(!isLoggingIn && !isProxyConnecting);
    }

    @Unique
    private void updateGomiButtonsActive(boolean active) {
        boolean hasApiKey = gomiApiKeyInputBox != null && !gomiApiKeyInputBox.getValue().trim().isEmpty();
        if (gomiUnbanButton != null) gomiUnbanButton.active = active && hasApiKey;
        if (gomiBannedButton != null) gomiBannedButton.active = active && hasApiKey;
    }

    @Unique
    private void updateButtonPositions() {
        int startX = LEFT_MARGIN;
        int inputWidth = Math.max(80, Math.min(PROXY_INPUT_WIDTH, this.width - LEFT_MARGIN * 2 - WIDE_BUTTON_WIDTH - BUTTON_GAP));
        int rowCount = (proxyConnectButton == null ? 0 : 1) + 3;
        int startY = this.height - (BUTTON_HEIGHT * rowCount + BUTTON_GAP * (rowCount - 1) + BOTTOM_MARGIN);

        int buttonsStartY = startY;
        if (proxyConnectButton != null) {
            proxyConnectButton.setPosition(startX, startY);
            if (proxyInputBox != null) {
                proxyInputBox.setWidth(inputWidth);
                proxyInputBox.setPosition(startX + WIDE_BUTTON_WIDTH + BUTTON_GAP, startY);
            }
            buttonsStartY += BUTTON_HEIGHT + BUTTON_GAP;
        }

        if (gomiUnbanButton != null) gomiUnbanButton.setPosition(startX, buttonsStartY);
        if (gomiBannedButton != null) gomiBannedButton.setPosition(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY);
        if (gomiApiKeyInputBox != null) {
            gomiApiKeyInputBox.setWidth(inputWidth);
            gomiApiKeyInputBox.setPosition(startX + WIDE_BUTTON_WIDTH + BUTTON_GAP, buttonsStartY);
        }
        buttonsStartY += BUTTON_HEIGHT + BUTTON_GAP;

        if (reconnectButton != null) reconnectButton.setPosition(startX, buttonsStartY);
        if (clipLoginButton != null) clipLoginButton.setPosition(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY);
        if (freeAltLoginButton != null) freeAltLoginButton.setPosition(startX, buttonsStartY + BUTTON_HEIGHT + BUTTON_GAP);
        if (microsoftLoginButton != null) microsoftLoginButton.setPosition(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY + BUTTON_HEIGHT + BUTTON_GAP);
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
            if (!isLoggingIn) {
                setButtonsActive(true);
            }
        }
    }

    @Unique
    private void finishProxyConnect(ProxyManager.ConnectResult result) {
        isProxyConnecting = false;
        if (result.success()) {
            refreshProxyButtonText();
            if (!isLoggingIn) {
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
                    if (!isLoggingIn) {
                        setButtonsActive(true);
                    }
                });
            } catch (InterruptedException ignored) {
            }
        }, "disconnected-proxy-reset").start();
    }

    @Unique
    private void refreshProxyButtonText() {
        if (proxyConnectButton != null) {
            proxyConnectButton.setMessage(Component.literal(ProxyManager.getButtonText()));
        }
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
