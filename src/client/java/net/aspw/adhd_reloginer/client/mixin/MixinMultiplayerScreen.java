package net.aspw.adhd_reloginer.client.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.aspw.adhd_reloginer.client.util.AltMan;
import net.aspw.adhd_reloginer.client.util.GomiAltsApi;
import net.aspw.adhd_reloginer.client.util.LastServerRememberer;
import net.aspw.adhd_reloginer.client.util.ProxyManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(JoinMultiplayerScreen.class)
public class MixinMultiplayerScreen extends Screen {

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
    private static final int SAVED_ACCOUNT_WIDTH = 224;
    @Unique
    private static final int SAVED_ACCOUNT_ROW_HEIGHT = 18;
    @Unique
    private static final int SAVED_ACCOUNT_MAX_VISIBLE_ROWS = 10;
    @Unique
    private static final int SAVED_ACCOUNT_DELETE_WIDTH = 14;
    @Unique
    private static final int SAVED_ACCOUNT_MOVE_WIDTH = 14;
    @Unique
    private static final int SAVED_ACCOUNT_LOGIN_WIDTH = 38;
    @Unique
    private static final int SAVED_ACCOUNT_FAVORITE_WIDTH = 14;
    @Unique
    private static final int SAVED_ACCOUNT_SCROLLBAR_WIDTH = 6;
    @Unique
    private static final int LEFT_MARGIN = 8;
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
    @Unique
    private List<AltMan.SavedMicrosoftAccount> savedMicrosoftAccounts = List.of();
    @Unique
    private int savedAccountScrollOffset = 0;
    @Unique
    private boolean draggingSavedAccountScrollbar = false;

    protected MixinMultiplayerScreen(Component title) {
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
        savedMicrosoftAccounts = new ArrayList<>(AltMan.getSavedMicrosoftAccounts());
        savedAccountScrollOffset = 0;
        draggingSavedAccountScrollbar = false;
        isLoggingIn = false;
        isRestoring = false;
        isProxyConnecting = ProxyManager.isConnecting();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addAccountButtons(CallbackInfo ci) {
        if (!AdhdReloginerConfig.get().multiplayerScreenButtonsEnabled) {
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

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void refreshCustomWidgetPositions(CallbackInfo ci) {
        updateButtonPositions();
    }

    @Inject(at = @At("HEAD"), method = "join")
    private void onConnect(ServerData entry, CallbackInfo ci) {
        LastServerRememberer.setLastServer(entry);
    }

    @Inject(method = "removed", at = @At("TAIL"))
    private void stopMicrosoftLoginServerOnRemoved(CallbackInfo ci) {
        AltMan.cancelMicrosoftBrowserLogin();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float tickDelta) {
        super.extractRenderState(context, mouseX, mouseY, tickDelta);
        renderSavedMicrosoftAccounts(context, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean dblClick) {
        if (handleGomiButtonClick(gomiUnbanButton, event, dblClick)
                || handleGomiButtonClick(gomiBannedButton, event, dblClick)
                || handleGomiApiKeyClick(event, dblClick)) {
            return true;
        }
        if (handleSavedMicrosoftAccountClick(event, dblClick)) {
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

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (isSavedAccountListHovered(mouseX, mouseY) && savedMicrosoftAccounts.size() > SAVED_ACCOUNT_MAX_VISIBLE_ROWS) {
            int maxOffset = Math.max(0, savedMicrosoftAccounts.size() - SAVED_ACCOUNT_MAX_VISIBLE_ROWS);
            savedAccountScrollOffset = Math.max(0, Math.min(maxOffset, savedAccountScrollOffset - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingSavedAccountScrollbar) {
            updateSavedAccountScrollFromMouse(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingSavedAccountScrollbar) {
            draggingSavedAccountScrollbar = false;
            return true;
        }
        return super.mouseReleased(event);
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
                        savedMicrosoftAccounts = new ArrayList<>(AltMan.getSavedMicrosoftAccounts());
                        finishLoginSuccess(clipboardLoginButton, CLIP_LOGIN_TEXT);
                    } else {
                        finishLoginFailed(clipboardLoginButton, CLIP_LOGIN_TEXT);
                    }
                });
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(clipboardLoginButton, CLIP_LOGIN_TEXT));
                exception.printStackTrace();
            }
        }, "multiplayer-clipboard-login").start();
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
        }, "multiplayer-free-alt-login").start();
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
                        refreshSavedMicrosoftAccounts();
                        finishLoginSuccess(targetButton, defaultText);
                    } else {
                        finishLoginFailed(targetButton, defaultText);
                    }
                });
            } catch (Exception exception) {
                minecraft.execute(() -> finishLoginFailed(targetButton, defaultText));
                exception.printStackTrace();
            }
        }, "multiplayer-gomialts-login").start();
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
                refreshSavedMicrosoftAccounts();
                finishLoginMessage(microsoftLoginButton, result.getUsername(), MICROSOFT_LOGIN_TEXT);
            }
        }))) {
            finishLoginFailed(microsoftLoginButton, MICROSOFT_LOGIN_TEXT);
        }
    }

    @Unique
    private void performSavedMicrosoftLogin(AltMan.SavedMicrosoftAccount account) {
        isLoggingIn = true;
        activeLoginButton = microsoftLoginButton;
        setButtonsActive(false);
        if (microsoftLoginButton != null) {
            microsoftLoginButton.setMessage(Component.literal("MS Login..."));
        }

        if (!AltMan.beginSavedMicrosoftLogin(account.uuid(), result -> minecraft.execute(() -> {
            if (result == null) {
                finishLoginFailed(microsoftLoginButton, MICROSOFT_LOGIN_TEXT);
            } else {
                refreshSavedMicrosoftAccounts();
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
        }, "multiplayer-restore-token").start();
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
        }, "multiplayer-login-reset").start();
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
        }, "multiplayer-restore-reset").start();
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
        int startX = LEFT_MARGIN;
        int buttonsStartY = this.height - (BUTTON_HEIGHT * 2 + BUTTON_GAP + BOTTOM_MARGIN);

        int inputWidth = Math.max(80, Math.min(PROXY_INPUT_WIDTH, this.width - LEFT_MARGIN * 2 - WIDE_BUTTON_WIDTH - BUTTON_GAP));
        int formY = LEFT_MARGIN;
        if (proxyConnectButton != null) {
            proxyConnectButton.setPosition(LEFT_MARGIN, LEFT_MARGIN);
            if (proxyInputBox != null) {
                proxyInputBox.setWidth(inputWidth);
                proxyInputBox.setPosition(LEFT_MARGIN + WIDE_BUTTON_WIDTH + BUTTON_GAP, LEFT_MARGIN);
            }
            formY += BUTTON_HEIGHT + BUTTON_GAP;
        }

        if (gomiUnbanButton != null) gomiUnbanButton.setPosition(LEFT_MARGIN, formY);
        if (gomiBannedButton != null) gomiBannedButton.setPosition(LEFT_MARGIN + BUTTON_WIDTH + BUTTON_GAP, formY);
        if (gomiApiKeyInputBox != null) {
            gomiApiKeyInputBox.setWidth(inputWidth);
            gomiApiKeyInputBox.setPosition(LEFT_MARGIN + WIDE_BUTTON_WIDTH + BUTTON_GAP, formY);
        }

        if (clipboardLoginButton != null) clipboardLoginButton.setPosition(startX, buttonsStartY);
        if (microsoftLoginButton != null) microsoftLoginButton.setPosition(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY);
        if (freeAltButton != null) freeAltButton.setPosition(startX, buttonsStartY + BUTTON_HEIGHT + BUTTON_GAP);
        if (restoreTokenButton != null) {
            restoreTokenButton.setWidth(BUTTON_WIDTH);
            restoreTokenButton.setPosition(startX + BUTTON_WIDTH + BUTTON_GAP, buttonsStartY + BUTTON_HEIGHT + BUTTON_GAP);
        }
    }

    @Unique
    private void renderSavedMicrosoftAccounts(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        if (savedMicrosoftAccounts.isEmpty()) {
            return;
        }

        int x = LEFT_MARGIN;
        int y = getSavedAccountListTop();
        clampSavedAccountScrollOffset();
        int visibleRows = getSavedAccountVisibleRows();
        int height = BUTTON_HEIGHT * 2 + visibleRows * SAVED_ACCOUNT_ROW_HEIGHT + 6;

        context.fill(x, y, x + SAVED_ACCOUNT_WIDTH, y + height, 0xCC101317);
        context.outline(x, y, SAVED_ACCOUNT_WIDTH, height, 0xFF4A5463);
        context.text(this.font, Component.literal("Microsoft Accounts (" + savedMicrosoftAccounts.size() + ")"), x + 6, y + 6, 0xFFFFFFFF);
        renderClearTokenAccountsButton(context, mouseX, mouseY);

        int rowY = getSavedAccountRowsTop();
        for (int row = 0; row < visibleRows; row++) {
            int index = savedAccountScrollOffset + row;
            AltMan.SavedMicrosoftAccount account = savedMicrosoftAccounts.get(index);
            boolean hovered = mouseX >= x + 2 && mouseX < x + SAVED_ACCOUNT_WIDTH - 2
                    && mouseY >= rowY && mouseY < rowY + SAVED_ACCOUNT_ROW_HEIGHT;
            boolean currentAccount = AltMan.isCurrentAccount(account.uuid(), account.username());
            int accountTextColor = currentAccount ? 0xFF90FF90 : hovered ? 0xFFFFFF55 : 0xFFE6E6E6;
            context.fill(x + 2, rowY, x + SAVED_ACCOUNT_WIDTH - 2, rowY + SAVED_ACCOUNT_ROW_HEIGHT, hovered ? 0xAA2B3642 : 0x661C2229);
            context.text(this.font, Component.literal((account.favorite() ? "* " : "") + account.username() + (account.temporary() ? " [T]" : "")), x + 6, rowY + 5, accountTextColor);
            renderAccountAction(context, "Login", getAccountLoginX(), rowY, SAVED_ACCOUNT_LOGIN_WIDTH, mouseX, mouseY);
            renderAccountAction(context, account.favorite() ? "💛" : "♡", getAccountFavoriteX(), rowY, SAVED_ACCOUNT_FAVORITE_WIDTH, mouseX, mouseY);
            renderAccountAction(context, "↑", getAccountUpX(), rowY, SAVED_ACCOUNT_MOVE_WIDTH, mouseX, mouseY);
            renderAccountAction(context, "↓", getAccountDownX(), rowY, SAVED_ACCOUNT_MOVE_WIDTH, mouseX, mouseY);
            renderAccountAction(context, "×", getAccountDeleteX(), rowY, SAVED_ACCOUNT_DELETE_WIDTH, mouseX, mouseY);
            rowY += SAVED_ACCOUNT_ROW_HEIGHT;
        }

        renderSavedAccountScrollbar(context, mouseX, mouseY);
    }

    @Unique
    private boolean handleSavedMicrosoftAccountClick(MouseButtonEvent event, boolean dblClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT || savedMicrosoftAccounts.isEmpty()) {
            return false;
        }

        int x = LEFT_MARGIN;
        if (handleClearTokenAccountsClick(event.x(), event.y())) {
            return true;
        }
        if (handleSavedAccountScrollbarClick(event.x(), event.y(), true)) {
            return true;
        }

        int y = getSavedAccountRowsTop();
        int visibleRows = getSavedAccountVisibleRows();
        double mouseX = event.x();
        double mouseY = event.y();
        if (mouseX < x + 2 || mouseX >= x + SAVED_ACCOUNT_WIDTH - 2 || mouseY < y) {
            return false;
        }

        int index = (int) ((mouseY - y) / SAVED_ACCOUNT_ROW_HEIGHT);
        if (index < 0 || index >= savedMicrosoftAccounts.size() || index >= visibleRows) {
            return false;
        }

        int accountIndex = savedAccountScrollOffset + index;
        AltMan.SavedMicrosoftAccount account = savedMicrosoftAccounts.get(accountIndex);
        if (isAccountActionHovered(mouseX, mouseY, getAccountDeleteX(), y + index * SAVED_ACCOUNT_ROW_HEIGHT, SAVED_ACCOUNT_DELETE_WIDTH)) {
            AltMan.deleteSavedMicrosoftAccount(account.uuid());
            refreshSavedMicrosoftAccounts();
            return true;
        }
        if (isAccountActionHovered(mouseX, mouseY, getAccountUpX(), y + index * SAVED_ACCOUNT_ROW_HEIGHT, SAVED_ACCOUNT_MOVE_WIDTH)) {
            AltMan.moveSavedMicrosoftAccount(account.uuid(), -1);
            refreshSavedMicrosoftAccounts();
            return true;
        }
        if (isAccountActionHovered(mouseX, mouseY, getAccountDownX(), y + index * SAVED_ACCOUNT_ROW_HEIGHT, SAVED_ACCOUNT_MOVE_WIDTH)) {
            AltMan.moveSavedMicrosoftAccount(account.uuid(), 1);
            refreshSavedMicrosoftAccounts();
            return true;
        }
        if (isAccountActionHovered(mouseX, mouseY, getAccountFavoriteX(), y + index * SAVED_ACCOUNT_ROW_HEIGHT, SAVED_ACCOUNT_FAVORITE_WIDTH)) {
            AltMan.toggleSavedMicrosoftAccountFavorite(account.uuid());
            refreshSavedMicrosoftAccounts();
            return true;
        }
        if ((dblClick || isAccountActionHovered(mouseX, mouseY, getAccountLoginX(), y + index * SAVED_ACCOUNT_ROW_HEIGHT, SAVED_ACCOUNT_LOGIN_WIDTH))
                && !isLoggingIn && !isRestoring && !AltMan.isMicrosoftLoginInProgress()) {
            performSavedMicrosoftLogin(account);
        }
        return true;
    }

    @Unique
    private int getSavedAccountListTop() {
        int topRows = AdhdReloginerConfig.get().proxyFeaturesEnabled ? 2 : 1;
        return LEFT_MARGIN + topRows * (BUTTON_HEIGHT + BUTTON_GAP);
    }

    @Unique
    private int getSavedAccountVisibleRows() {
        int bottomLimit = this.height - (BUTTON_HEIGHT * 2 + BUTTON_GAP + BOTTOM_MARGIN) - BUTTON_GAP;
        int availableHeight = Math.max(0, bottomLimit - getSavedAccountRowsTop() - 4);
        return Math.min(Math.min(SAVED_ACCOUNT_MAX_VISIBLE_ROWS, savedMicrosoftAccounts.size()), Math.max(0, availableHeight / SAVED_ACCOUNT_ROW_HEIGHT));
    }

    @Unique
    private int getSavedAccountRowsTop() {
        return getSavedAccountListTop() + BUTTON_HEIGHT * 2 + 4;
    }

    @Unique
    private void renderClearTokenAccountsButton(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        int x = LEFT_MARGIN + 6;
        int y = getSavedAccountListTop() + BUTTON_HEIGHT + 1;
        int width = SAVED_ACCOUNT_WIDTH - 12;
        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + BUTTON_HEIGHT - 3;
        context.fill(x, y, x + width, y + BUTTON_HEIGHT - 3, hovered ? 0xFF5A3940 : 0xFF342830);
        context.centeredText(this.font, Component.literal("Clear Token Accs"), x + width / 2, y + 5, 0xFFFFFFFF);
    }

    @Unique
    private boolean handleClearTokenAccountsClick(double mouseX, double mouseY) {
        int x = LEFT_MARGIN + 6;
        int y = getSavedAccountListTop() + BUTTON_HEIGHT + 1;
        int width = SAVED_ACCOUNT_WIDTH - 12;
        if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + BUTTON_HEIGHT - 3) {
            AltMan.deleteSavedMicrosoftAccessTokenAccounts();
            refreshSavedMicrosoftAccounts();
            return true;
        }
        return false;
    }

    @Unique
    private void renderAccountAction(GuiGraphicsExtractor context, String label, int x, int y, int width, int mouseX, int mouseY) {
        boolean hovered = isAccountActionHovered(mouseX, mouseY, x, y, width);
        context.fill(x, y + 2, x + width, y + SAVED_ACCOUNT_ROW_HEIGHT - 2, hovered ? 0xFF42556A : 0xFF2A3440);
        context.centeredText(this.font, Component.literal(label), x + width / 2, y + 5, 0xFFFFFFFF);
    }

    @Unique
    private boolean isAccountActionHovered(double mouseX, double mouseY, int x, int y, int width) {
        return mouseX >= x && mouseX < x + width && mouseY >= y + 2 && mouseY < y + SAVED_ACCOUNT_ROW_HEIGHT - 2;
    }

    @Unique
    private int getAccountDeleteX() {
        return LEFT_MARGIN + SAVED_ACCOUNT_WIDTH - getScrollbarReservedWidth() - 4 - SAVED_ACCOUNT_DELETE_WIDTH;
    }

    @Unique
    private int getAccountDownX() {
        return getAccountDeleteX() - 2 - SAVED_ACCOUNT_MOVE_WIDTH;
    }

    @Unique
    private int getAccountUpX() {
        return getAccountDownX() - 2 - SAVED_ACCOUNT_MOVE_WIDTH;
    }

    @Unique
    private int getAccountFavoriteX() {
        return getAccountUpX() - 2 - SAVED_ACCOUNT_FAVORITE_WIDTH;
    }

    @Unique
    private int getAccountLoginX() {
        return getAccountFavoriteX() - 2 - SAVED_ACCOUNT_LOGIN_WIDTH;
    }

    @Unique
    private boolean isSavedAccountListHovered(double mouseX, double mouseY) {
        int x = LEFT_MARGIN;
        int y = getSavedAccountListTop();
        int height = BUTTON_HEIGHT * 2 + getSavedAccountVisibleRows() * SAVED_ACCOUNT_ROW_HEIGHT + 6;
        return mouseX >= x && mouseX < x + SAVED_ACCOUNT_WIDTH && mouseY >= y && mouseY < y + height;
    }

    @Unique
    private void renderSavedAccountScrollbar(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        if (!needsSavedAccountScrollbar()) {
            return;
        }

        int trackX = getSavedAccountScrollbarX();
        int trackY = getSavedAccountScrollbarTrackY();
        int trackHeight = getSavedAccountScrollbarTrackHeight();
        int thumbY = getSavedAccountScrollbarThumbY();
        int thumbHeight = getSavedAccountScrollbarThumbHeight();
        boolean hovered = mouseX >= trackX && mouseX < trackX + SAVED_ACCOUNT_SCROLLBAR_WIDTH
                && mouseY >= thumbY && mouseY < thumbY + thumbHeight;

        context.fill(trackX, trackY, trackX + SAVED_ACCOUNT_SCROLLBAR_WIDTH, trackY + trackHeight, 0xAA202833);
        context.fill(trackX, thumbY, trackX + SAVED_ACCOUNT_SCROLLBAR_WIDTH, thumbY + thumbHeight, hovered ? 0xFFE0C341 : 0xFF718096);
    }

    @Unique
    private boolean handleSavedAccountScrollbarClick(double mouseX, double mouseY, boolean startDragging) {
        if (!needsSavedAccountScrollbar()) {
            return false;
        }

        int trackX = getSavedAccountScrollbarX();
        int trackY = getSavedAccountScrollbarTrackY();
        int trackHeight = getSavedAccountScrollbarTrackHeight();
        if (mouseX < trackX || mouseX >= trackX + SAVED_ACCOUNT_SCROLLBAR_WIDTH || mouseY < trackY || mouseY >= trackY + trackHeight) {
            return false;
        }

        if (startDragging) {
            draggingSavedAccountScrollbar = true;
        }
        updateSavedAccountScrollFromMouse(mouseY);
        return true;
    }

    @Unique
    private void updateSavedAccountScrollFromMouse(double mouseY) {
        int trackY = getSavedAccountScrollbarTrackY();
        int trackHeight = getSavedAccountScrollbarTrackHeight();
        int thumbHeight = getSavedAccountScrollbarThumbHeight();
        int maxOffset = getSavedAccountMaxScrollOffset();
        double ratio = (mouseY - trackY - thumbHeight / 2.0) / Math.max(1, trackHeight - thumbHeight);
        savedAccountScrollOffset = Math.max(0, Math.min(maxOffset, (int) Math.round(ratio * maxOffset)));
    }

    @Unique
    private boolean needsSavedAccountScrollbar() {
        return savedMicrosoftAccounts.size() > SAVED_ACCOUNT_MAX_VISIBLE_ROWS && getSavedAccountVisibleRows() > 0;
    }

    @Unique
    private int getScrollbarReservedWidth() {
        return needsSavedAccountScrollbar() ? SAVED_ACCOUNT_SCROLLBAR_WIDTH + 4 : 0;
    }

    @Unique
    private int getSavedAccountScrollbarX() {
        return LEFT_MARGIN + SAVED_ACCOUNT_WIDTH - SAVED_ACCOUNT_SCROLLBAR_WIDTH - 3;
    }

    @Unique
    private int getSavedAccountScrollbarTrackY() {
        return getSavedAccountRowsTop();
    }

    @Unique
    private int getSavedAccountScrollbarTrackHeight() {
        return getSavedAccountVisibleRows() * SAVED_ACCOUNT_ROW_HEIGHT;
    }

    @Unique
    private int getSavedAccountScrollbarThumbHeight() {
        int visibleRows = getSavedAccountVisibleRows();
        int trackHeight = getSavedAccountScrollbarTrackHeight();
        return Math.max(10, trackHeight * visibleRows / Math.max(visibleRows, savedMicrosoftAccounts.size()));
    }

    @Unique
    private int getSavedAccountScrollbarThumbY() {
        int trackY = getSavedAccountScrollbarTrackY();
        int trackHeight = getSavedAccountScrollbarTrackHeight();
        int thumbHeight = getSavedAccountScrollbarThumbHeight();
        int maxOffset = getSavedAccountMaxScrollOffset();
        if (maxOffset <= 0) {
            return trackY;
        }
        return trackY + (trackHeight - thumbHeight) * savedAccountScrollOffset / maxOffset;
    }

    @Unique
    private int getSavedAccountMaxScrollOffset() {
        return Math.max(0, savedMicrosoftAccounts.size() - SAVED_ACCOUNT_MAX_VISIBLE_ROWS);
    }

    @Unique
    private void refreshSavedMicrosoftAccounts() {
        savedMicrosoftAccounts = new ArrayList<>(AltMan.getSavedMicrosoftAccounts());
        clampSavedAccountScrollOffset();
    }

    @Unique
    private String getRestoreButtonText() {
        String username = AltMan.getRestoreTargetUsername();
        return username == null ? RESTORE_TEXT : "Restore to " + username;
    }

    @Unique
    private void clampSavedAccountScrollOffset() {
        int maxOffset = getSavedAccountMaxScrollOffset();
        savedAccountScrollOffset = Math.max(0, Math.min(maxOffset, savedAccountScrollOffset));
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
        }, "multiplayer-proxy-reset").start();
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
