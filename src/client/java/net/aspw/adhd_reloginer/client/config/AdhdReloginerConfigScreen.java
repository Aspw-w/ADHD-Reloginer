package net.aspw.adhd_reloginer.client.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class AdhdReloginerConfigScreen extends Screen {

    private static final int TOGGLE_WIDTH = 210;
    private static final int TOGGLE_HEIGHT = 20;
    private static final int TOGGLE_GAP = 6;
    private static final int BOTTOM_BUTTON_WIDTH = 100;
    private static final int BOTTOM_BUTTON_HEIGHT = 20;

    private final Screen parent;
    private final List<ToggleControl> toggleControls = new ArrayList<>();
    private AdhdReloginerConfig.Data config;

    private Button saveButton;
    private Button resetButton;
    private Button cancelButton;

    public AdhdReloginerConfigScreen(Screen parent) {
        super(Component.translatable("adhd_reloginer.config.title"));
        this.parent = parent;
        this.config = AdhdReloginerConfig.copy();
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.toggleControls.clear();

        this.addToggle("adhd_reloginer.config.custom_creative_tabs",
                () -> this.config.customCreativeTabsEnabled,
                value -> this.config.customCreativeTabsEnabled = value);
        this.addToggle("adhd_reloginer.config.always_show_operator_tab",
                () -> this.config.alwaysShowOperatorTab,
                value -> this.config.alwaysShowOperatorTab = value);
        this.addToggle("adhd_reloginer.config.extended_saved_hotbars",
                () -> this.config.extendedSavedHotbarsEnabled,
                value -> this.config.extendedSavedHotbarsEnabled = value);
        this.addToggle("adhd_reloginer.config.creative_inventory_editor",
                () -> this.config.creativeInventoryEditorEnabled,
                value -> this.config.creativeInventoryEditorEnabled = value);
        this.addToggle("adhd_reloginer.config.pause_menu_buttons",
                () -> this.config.pauseMenuButtonsEnabled,
                value -> this.config.pauseMenuButtonsEnabled = value);
        this.addToggle("adhd_reloginer.config.multiplayer_screen_buttons",
                () -> this.config.multiplayerScreenButtonsEnabled,
                value -> this.config.multiplayerScreenButtonsEnabled = value);
        this.addToggle("adhd_reloginer.config.direct_connect_buttons",
                () -> this.config.directConnectButtonsEnabled,
                value -> this.config.directConnectButtonsEnabled = value);
        this.addToggle("adhd_reloginer.config.disconnected_screen_buttons",
                () -> this.config.disconnectedScreenButtonsEnabled,
                value -> this.config.disconnectedScreenButtonsEnabled = value);
        this.addToggle("adhd_reloginer.config.proxy_features",
                () -> this.config.proxyFeaturesEnabled,
                value -> this.config.proxyFeaturesEnabled = value);
        this.addToggle("adhd_reloginer.config.window_title_details",
                () -> this.config.windowTitleDetailsEnabled,
                value -> this.config.windowTitleDetailsEnabled = value);

        this.saveButton = this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_DONE,
                button -> {
                    AdhdReloginerConfig.replace(this.config);
                    this.onClose();
                }
        ).bounds(0, 0, BOTTOM_BUTTON_WIDTH, BOTTOM_BUTTON_HEIGHT).build());

        this.resetButton = this.addRenderableWidget(Button.builder(
                Component.translatable("adhd_reloginer.config.reset"),
                button -> {
                    this.config = new AdhdReloginerConfig.Data();
                    this.rebuildWidgets();
                }
        ).bounds(0, 0, BOTTOM_BUTTON_WIDTH, BOTTOM_BUTTON_HEIGHT).build());

        this.cancelButton = this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_CANCEL,
                button -> this.onClose()
        ).bounds(0, 0, BOTTOM_BUTTON_WIDTH, BOTTOM_BUTTON_HEIGHT).build());

        this.layoutElements();
    }

    @Override
    protected void repositionElements() {
        this.layoutElements();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float tickDelta) {
        this.extractTransparentBackground(context);
        super.extractRenderState(context, mouseX, mouseY, tickDelta);
        context.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
        context.centeredText(this.font, Component.translatable("adhd_reloginer.config.subtitle"), this.width / 2, 34, 0xA0A0A0);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private void addToggle(String labelKey, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        Button button = this.addRenderableWidget(Button.builder(
                this.createToggleMessage(labelKey, getter.get()),
                widget -> {
                    boolean nextValue = !getter.get();
                    setter.accept(nextValue);
                    widget.setMessage(this.createToggleMessage(labelKey, nextValue));
                }
        ).bounds(0, 0, TOGGLE_WIDTH, TOGGLE_HEIGHT).build());

        this.toggleControls.add(new ToggleControl(button, labelKey));
    }

    private Component createToggleMessage(String labelKey, boolean enabled) {
        return Component.empty()
                .append(Component.translatable(labelKey))
                .append(CommonComponents.SPACE)
                .append(Component.literal(":"))
                .append(CommonComponents.SPACE)
                .append(Component.translatable(enabled ? "options.on" : "options.off"));
    }

    private void layoutElements() {
        int columns = 2;
        int leftX = this.width / 2 - TOGGLE_WIDTH - TOGGLE_GAP / 2;
        int rightX = this.width / 2 + TOGGLE_GAP / 2;
        int startY = 52;

        for (int index = 0; index < this.toggleControls.size(); index++) {
            ToggleControl toggle = this.toggleControls.get(index);
            int column = index % columns;
            int row = index / columns;
            int x = column == 0 ? leftX : rightX;
            int y = startY + row * (TOGGLE_HEIGHT + TOGGLE_GAP);
            toggle.button.setPosition(x, y);
        }

        int bottomY = this.height - 28;
        int buttonGap = 6;
        int totalWidth = BOTTOM_BUTTON_WIDTH * 3 + buttonGap * 2;
        int buttonStartX = this.width / 2 - totalWidth / 2;

        if (this.saveButton != null) {
            this.saveButton.setPosition(buttonStartX, bottomY);
        }
        if (this.resetButton != null) {
            this.resetButton.setPosition(buttonStartX + BOTTOM_BUTTON_WIDTH + buttonGap, bottomY);
        }
        if (this.cancelButton != null) {
            this.cancelButton.setPosition(buttonStartX + (BOTTOM_BUTTON_WIDTH + buttonGap) * 2, bottomY);
        }
    }

    private record ToggleControl(Button button, String labelKey) {
    }
}
