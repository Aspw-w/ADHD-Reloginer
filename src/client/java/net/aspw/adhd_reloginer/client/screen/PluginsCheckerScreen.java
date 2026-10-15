package net.aspw.adhd_reloginer.client.screen;

import com.mojang.blaze3d.platform.InputConstants;
import net.aspw.adhd_reloginer.client.util.PluginsChecker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PluginsCheckerScreen extends Screen {

    private static final int PANEL_WIDTH = 360;
    private static final int PANEL_HEIGHT = 236;
    private static final int ROW_HEIGHT = 12;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int DEFAULT_STATUS_COLOR = 0xA0A0A0;
    private static final int SUCCESS_STATUS_COLOR = 0x90FF90;
    private static final int ERROR_STATUS_COLOR = 0xFF9090;

    private final Screen parent;
    private Button checkButton;
    private Button closeButton;
    private Button statusButton;
    private Button noResultButton;
    private EditBox searchBox;
    private final List<Button> pluginRowButtons = new ArrayList<>();
    private int scrollOffset = 0;
    private boolean draggingScrollbar = false;
    private Component localStatus = Component.literal("Ready");
    private int localStatusColor = DEFAULT_STATUS_COLOR;
    private String copyFeedback = null;
    private int copyFeedbackTicks = 0;

    public PluginsCheckerScreen(Screen parent) {
        super(Component.literal("Plugins Checker"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.pluginRowButtons.clear();
        this.draggingScrollbar = false;
        this.checkButton = this.addRenderableWidget(Button.builder(
                Component.literal("Check"),
                button -> {
                    this.scrollOffset = 0;
                    this.localStatus = Component.literal("Started check");
                    this.localStatusColor = DEFAULT_STATUS_COLOR;
                    button.setMessage(Component.literal("Started"));
                    PluginsChecker.beginCheck(this.minecraft);
                    this.updateLocalStatusFromSnapshot();
                }
        ).bounds(0, 0, 92, 20).build());
        this.closeButton = this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_DONE,
                button -> this.onClose()
        ).bounds(0, 0, 92, 20).build());
        this.statusButton = this.addRenderableWidget(Button.builder(
                this.localStatus,
                button -> this.copyPluginsToClipboard()
        ).bounds(0, 0, PANEL_WIDTH - 32, 20).build());
        this.noResultButton = this.addRenderableWidget(Button.builder(
                Component.literal("No result"),
                button -> {
                }
        ).bounds(0, 0, 96, 16).build());
        this.noResultButton.active = false;
        this.searchBox = this.addRenderableWidget(new EditBox(this.font, 0, 0, PANEL_WIDTH - 32, 20, Component.literal("Search plugins")));
        this.searchBox.setMaxLength(64);
        this.searchBox.setHint(Component.literal("Search plugins"));
        this.searchBox.setResponder(value -> this.scrollOffset = 0);
        for (int i = 0; i < this.getVisibleRows(); i++) {
            Button rowButton = this.addRenderableWidget(Button.builder(
                    Component.empty(),
                    button -> {
                    }
            ).bounds(0, 0, PANEL_WIDTH - 60, ROW_HEIGHT).build());
            rowButton.active = false;
            rowButton.visible = false;
            this.pluginRowButtons.add(rowButton);
        }
        this.layoutButtons();
    }

    @Override
    protected void repositionElements() {
        this.layoutButtons();
    }

    @Override
    public void tick() {
        PluginsChecker.tick(this.minecraft);
        this.updateLocalStatusFromSnapshot();
        PluginsChecker.Snapshot snapshot = PluginsChecker.snapshot();
        if (this.checkButton != null) {
            this.checkButton.active = !snapshot.checking();
            this.checkButton.setMessage(Component.literal(snapshot.checking() ? "Checking..." : "Check"));
        }
        if (this.statusButton != null) {
            if (this.copyFeedbackTicks > 0 && this.copyFeedback != null) {
                this.statusButton.setMessage(Component.literal(this.copyFeedback));
                this.copyFeedbackTicks--;
            } else {
                this.copyFeedback = null;
                this.statusButton.setMessage(this.localStatus);
            }
        }
        if (this.noResultButton != null) {
            this.noResultButton.visible = this.filteredPlugins(snapshot).isEmpty() && !snapshot.checking();
        }
        this.updatePluginRows(snapshot);

        int maxOffset = this.getMaxScrollOffset(this.filteredPlugins(snapshot).size());
        if (this.scrollOffset > maxOffset) {
            this.scrollOffset = maxOffset;
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float tickDelta) {
        this.extractTransparentBackground(context);

        int left = this.getPanelLeft();
        int top = this.getPanelTop();
        int listLeft = left + 16;
        int listTop = top + 88;
        int listWidth = PANEL_WIDTH - 32;
        int listHeight = 112;
        PluginsChecker.Snapshot snapshot = PluginsChecker.snapshot();

        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xDD101317);
        context.outline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF4A5463);
        context.centeredText(this.font, this.title, this.width / 2, top + 10, 0xFFFFFF);
        context.centeredText(this.font, Component.literal("Click Check to detect server plugins"), this.width / 2, top + 24, 0xA0A0A0);

        context.fill(listLeft, listTop, listLeft + listWidth, listTop + listHeight, 0xAA05070A);
        context.outline(listLeft, listTop, listWidth, listHeight, 0xFF2A313A);
        this.renderScrollbar(context, mouseX, mouseY);

        super.extractRenderState(context, mouseX, mouseY, tickDelta);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        PluginsChecker.Snapshot snapshot = PluginsChecker.snapshot();
        int pluginCount = this.filteredPlugins(snapshot).size();
        if (this.isListHovered(mouseX, mouseY) && pluginCount > this.getVisibleRows()) {
            int maxOffset = this.getMaxScrollOffset(pluginCount);
            this.scrollOffset = Math.max(0, Math.min(maxOffset, this.scrollOffset - (int) Math.signum(verticalAmount)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean dblClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && this.handleScrollbarClick(event.x(), event.y(), true)) {
            return true;
        }
        return super.mouseClicked(event, dblClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (this.draggingScrollbar) {
            this.updateScrollFromMouse(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.draggingScrollbar) {
            this.draggingScrollbar = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(this.parent);
        }
    }

    private void layoutButtons() {
        int left = this.getPanelLeft();
        int top = this.getPanelTop();
        if (this.checkButton != null) {
            this.checkButton.setPosition(left + PANEL_WIDTH - 200, top + PANEL_HEIGHT - 32);
        }
        if (this.closeButton != null) {
            this.closeButton.setPosition(left + PANEL_WIDTH - 104, top + PANEL_HEIGHT - 32);
        }
        if (this.statusButton != null) {
            this.statusButton.setPosition(left + 16, top + 36);
        }
        if (this.noResultButton != null) {
            this.noResultButton.setPosition(left + PANEL_WIDTH / 2 - 48, top + 109);
        }
        if (this.searchBox != null) {
            this.searchBox.setPosition(left + 16, top + 62);
            this.searchBox.setWidth(PANEL_WIDTH - 32);
        }
        int rowX = left + 22;
        int rowY = top + 95;
        for (int i = 0; i < this.pluginRowButtons.size(); i++) {
            Button rowButton = this.pluginRowButtons.get(i);
            rowButton.setWidth(PANEL_WIDTH - 60);
            rowButton.setPosition(rowX, rowY + i * ROW_HEIGHT);
        }
    }

    private int getStatusColor(PluginsChecker.Snapshot snapshot) {
        if (snapshot.checking()) {
            return DEFAULT_STATUS_COLOR;
        }
        if (!snapshot.plugins().isEmpty()) {
            return SUCCESS_STATUS_COLOR;
        }
        return "Failed".equals(snapshot.status()) || "Disconnected".equals(snapshot.status()) || snapshot.status().startsWith("Not connected")
                ? ERROR_STATUS_COLOR
                : DEFAULT_STATUS_COLOR;
    }

    private void updateLocalStatusFromSnapshot() {
        PluginsChecker.Snapshot snapshot = PluginsChecker.snapshot();
        String status = snapshot.status();
        if (snapshot.checking()) {
            status = status + " (" + String.format(java.util.Locale.ROOT, "%.2fs", snapshot.elapsedMillis() / 1000.0D) + ")";
        }
        this.localStatus = Component.literal(status);
        this.localStatusColor = this.getStatusColor(snapshot);
    }

    private void updatePluginRows(PluginsChecker.Snapshot snapshot) {
        List<String> plugins = this.filteredPlugins(snapshot);
        List<String> antiCheats = snapshot.antiCheats();
        int width = PANEL_WIDTH - 52;
        for (int i = 0; i < this.pluginRowButtons.size(); i++) {
            Button rowButton = this.pluginRowButtons.get(i);
            int pluginIndex = this.scrollOffset + i;
            if (pluginIndex >= plugins.size()) {
                rowButton.visible = false;
                rowButton.setMessage(Component.empty());
                continue;
            }

            String plugin = plugins.get(pluginIndex);
            boolean antiCheat = antiCheats.stream().anyMatch(plugin::equalsIgnoreCase);
            String label = (antiCheat ? "AC-" : "") + plugin;
            rowButton.visible = true;
            rowButton.setMessage(Component.literal(this.trimToWidth(label, width)));
        }
    }

    private void copyPluginsToClipboard() {
        PluginsChecker.Snapshot snapshot = PluginsChecker.snapshot();
        List<String> plugins = this.filteredPlugins(snapshot);
        if (this.minecraft == null || plugins.isEmpty()) {
            this.copyFeedback = "No plugins to copy";
            this.copyFeedbackTicks = 40;
            return;
        }

        this.minecraft.keyboardHandler.setClipboard(String.join(", ", plugins));
        this.copyFeedback = "Copied " + plugins.size() + " plugin names";
        this.copyFeedbackTicks = 40;
    }

    private void renderScrollbar(GuiGraphicsExtractor context, int mouseX, int mouseY) {
        PluginsChecker.Snapshot snapshot = PluginsChecker.snapshot();
        int pluginCount = this.filteredPlugins(snapshot).size();
        if (!this.needsScrollbar(pluginCount)) {
            return;
        }

        int trackX = this.getScrollbarX();
        int trackY = this.getScrollbarTrackY();
        int trackHeight = this.getScrollbarTrackHeight();
        int thumbY = this.getScrollbarThumbY(pluginCount);
        int thumbHeight = this.getScrollbarThumbHeight(pluginCount);
        boolean hovered = mouseX >= trackX && mouseX < trackX + SCROLLBAR_WIDTH
                && mouseY >= thumbY && mouseY < thumbY + thumbHeight;

        context.fill(trackX, trackY, trackX + SCROLLBAR_WIDTH, trackY + trackHeight, 0xAA202833);
        context.fill(trackX, thumbY, trackX + SCROLLBAR_WIDTH, thumbY + thumbHeight, hovered || this.draggingScrollbar ? 0xFFE0C341 : 0xFF718096);
    }

    private boolean handleScrollbarClick(double mouseX, double mouseY, boolean startDragging) {
        PluginsChecker.Snapshot snapshot = PluginsChecker.snapshot();
        if (!this.needsScrollbar(this.filteredPlugins(snapshot).size())) {
            return false;
        }

        int trackX = this.getScrollbarX();
        int trackY = this.getScrollbarTrackY();
        int trackHeight = this.getScrollbarTrackHeight();
        if (mouseX < trackX || mouseX >= trackX + SCROLLBAR_WIDTH || mouseY < trackY || mouseY >= trackY + trackHeight) {
            return false;
        }

        if (startDragging) {
            this.draggingScrollbar = true;
        }
        this.updateScrollFromMouse(mouseY);
        return true;
    }

    private void updateScrollFromMouse(double mouseY) {
        int pluginCount = this.filteredPlugins(PluginsChecker.snapshot()).size();
        int maxOffset = this.getMaxScrollOffset(pluginCount);
        int trackY = this.getScrollbarTrackY();
        int trackHeight = this.getScrollbarTrackHeight();
        int thumbHeight = this.getScrollbarThumbHeight(pluginCount);
        double ratio = (mouseY - trackY - thumbHeight / 2.0D) / Math.max(1, trackHeight - thumbHeight);
        this.scrollOffset = Math.max(0, Math.min(maxOffset, (int) Math.round(ratio * maxOffset)));
    }

    private String trimToWidth(String value, int width) {
        if (this.font.width(value) <= width) {
            return value;
        }
        return this.font.plainSubstrByWidth(value, Math.max(0, width - this.font.width("..."))) + "...";
    }

    private boolean isListHovered(double mouseX, double mouseY) {
        int left = this.getPanelLeft() + 16;
        int top = this.getPanelTop() + 88;
        return mouseX >= left && mouseX <= left + PANEL_WIDTH - 32 && mouseY >= top && mouseY <= top + 112;
    }

    private boolean needsScrollbar(int pluginCount) {
        return pluginCount > this.getVisibleRows();
    }

    private int getScrollbarX() {
        return this.getPanelLeft() + PANEL_WIDTH - 28;
    }

    private int getScrollbarTrackY() {
        return this.getPanelTop() + 92;
    }

    private int getScrollbarTrackHeight() {
        return 104;
    }

    private int getScrollbarThumbHeight(int pluginCount) {
        return Math.max(18, this.getScrollbarTrackHeight() * this.getVisibleRows() / Math.max(this.getVisibleRows(), pluginCount));
    }

    private int getScrollbarThumbY(int pluginCount) {
        int maxOffset = this.getMaxScrollOffset(pluginCount);
        if (maxOffset == 0) {
            return this.getScrollbarTrackY();
        }
        int trackY = this.getScrollbarTrackY();
        int movableHeight = this.getScrollbarTrackHeight() - this.getScrollbarThumbHeight(pluginCount);
        return trackY + (int) Math.round((double) movableHeight * this.scrollOffset / maxOffset);
    }

    private int getVisibleRows() {
        return 8;
    }

    private int getMaxScrollOffset(int pluginCount) {
        return Math.max(0, pluginCount - this.getVisibleRows());
    }

    private List<String> filteredPlugins(PluginsChecker.Snapshot snapshot) {
        String query = this.searchBox == null ? "" : this.searchBox.getValue().trim().toLowerCase(java.util.Locale.ROOT);
        if (query.isEmpty()) {
            return snapshot.plugins().stream()
                    .sorted(this.pluginDisplayComparator(snapshot.antiCheats()))
                    .toList();
        }

        return snapshot.plugins().stream()
                .filter(plugin -> plugin.toLowerCase(java.util.Locale.ROOT).contains(query))
                .sorted(this.pluginDisplayComparator(snapshot.antiCheats()))
                .toList();
    }

    private Comparator<String> pluginDisplayComparator(List<String> antiCheats) {
        return Comparator.comparing(plugin -> {
            boolean antiCheat = antiCheats.stream().anyMatch(plugin::equalsIgnoreCase);
            return (antiCheat ? "AC-" : "") + plugin;
        }, String.CASE_INSENSITIVE_ORDER);
    }

    private int getPanelLeft() {
        return this.width / 2 - PANEL_WIDTH / 2;
    }

    private int getPanelTop() {
        return Math.max(18, this.height / 2 - PANEL_HEIGHT / 2);
    }

}
