package net.aspw.adhd_reloginer.client.screen;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringJoiner;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class CreativeInventoryEditorScreen extends Screen {

    private static final int PANEL_WIDTH = 442;
    private static final int PANEL_HEIGHT = 244;
    private static final int SLOT_SIZE = 20;
    private static final int SLOT_COLUMNS = 9;
    private static final int DEFAULT_STATUS_COLOR = 0xA0A0A0;
    private static final int SUCCESS_STATUS_COLOR = 0x90FF90;
    private static final int ERROR_STATUS_COLOR = 0xFF9090;

    private final List<InventorySlotWidget> slotWidgets = new ArrayList<>();

    private EditBox enchantmentsBox;
    private EditBox countBox;
    private EditBox maxStackSizeBox;
    private Button unbreakableButton;
    private Button applyButton;
    private Button reloadButton;
    private Button closeButton;

    private int selectedSlot = 0;
    private boolean unbreakable;
    private Component statusMessage = CommonComponents.EMPTY;
    private int statusColor = DEFAULT_STATUS_COLOR;

    public CreativeInventoryEditorScreen() {
        super(Component.translatable("adhd_reloginer.inventory_editor.title"));
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.slotWidgets.clear();

        if (this.minecraft != null && this.minecraft.player != null) {
            this.selectedSlot = this.minecraft.player.getInventory().getSelectedSlot();
        }

        for (int displayIndex = 0; displayIndex < SLOT_COLUMNS * 4; displayIndex++) {
            InventorySlotWidget widget = this.addRenderableWidget(new InventorySlotWidget(this.adhd_reloginer$inventorySlotForDisplayIndex(displayIndex)));
            this.slotWidgets.add(widget);
        }

        this.enchantmentsBox = this.addRenderableWidget(new EditBox(this.font, 0, 0, 202, 20, Component.translatable("adhd_reloginer.inventory_editor.enchantments")));
        this.enchantmentsBox.setMaxLength(512);
        this.enchantmentsBox.setHint(Component.translatable("adhd_reloginer.inventory_editor.enchantments_hint"));
        this.enchantmentsBox.setTooltip(Tooltip.create(Component.translatable("adhd_reloginer.inventory_editor.enchantments_help")));

        this.countBox = this.addRenderableWidget(new EditBox(this.font, 0, 0, 96, 20, Component.translatable("adhd_reloginer.inventory_editor.count")));
        this.countBox.setMaxLength(3);
        this.countBox.setHint(Component.literal("1-99"));
        this.countBox.setTooltip(Tooltip.create(Component.translatable("adhd_reloginer.inventory_editor.count_tooltip")));

        this.maxStackSizeBox = this.addRenderableWidget(new EditBox(this.font, 0, 0, 96, 20, Component.translatable("adhd_reloginer.inventory_editor.max_stack_size")));
        this.maxStackSizeBox.setMaxLength(3);
        this.maxStackSizeBox.setHint(Component.literal("1-99, -1"));
        this.maxStackSizeBox.setTooltip(Tooltip.create(Component.translatable("adhd_reloginer.inventory_editor.max_stack_size_tooltip")));

        this.unbreakableButton = this.addRenderableWidget(Button.builder(
                CommonComponents.EMPTY,
                button -> {
                    this.unbreakable = !this.unbreakable;
                    this.adhd_reloginer$updateUnbreakableButton();
                }
        ).bounds(0, 0, 202, 20).build());

        this.applyButton = this.addRenderableWidget(Button.builder(
                Component.translatable("adhd_reloginer.inventory_editor.apply"),
                button -> this.adhd_reloginer$applyChanges()
        ).bounds(0, 0, 64, 20).build());

        this.reloadButton = this.addRenderableWidget(Button.builder(
                Component.translatable("adhd_reloginer.inventory_editor.reload"),
                button -> {
                    this.adhd_reloginer$loadSelectedStack();
                    this.adhd_reloginer$setStatus(Component.translatable("adhd_reloginer.inventory_editor.status.reloaded"), DEFAULT_STATUS_COLOR);
                }
        ).bounds(0, 0, 64, 20).build());

        this.closeButton = this.addRenderableWidget(Button.builder(
                CommonComponents.GUI_DONE,
                button -> this.onClose()
        ).bounds(0, 0, 66, 20).build());

        this.adhd_reloginer$layoutElements();
        this.adhd_reloginer$loadSelectedStack();
    }

    @Override
    protected void repositionElements() {
        this.adhd_reloginer$layoutElements();
    }

    @Override
    public void tick() {
        LocalPlayer player = this.minecraft.player;
        if (player == null || !player.isCreative()) {
            this.onClose();
            return;
        }

        this.adhd_reloginer$updateControlStates();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float tickDelta) {
        this.extractTransparentBackground(context);

        int left = this.adhd_reloginer$getPanelLeft();
        int top = this.adhd_reloginer$getPanelTop();
        int rightColumnX = left + 220;
        ItemStack selectedStack = this.adhd_reloginer$getSelectedStack();

        context.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xDD101317);
        context.outline(left, top, PANEL_WIDTH, PANEL_HEIGHT, 0xFF4A5463);
        context.centeredText(this.font, this.title, this.width / 2, top + 10, 0xFFFFFF);
        context.centeredText(this.font, Component.translatable("adhd_reloginer.inventory_editor.subtitle"), this.width / 2, top + 24, 0xA0A0A0);

        context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.inventory"), left + 16, top + 44, 0xFFFFFF);
        context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.hotbar"), left + 16, top + 111, 0xFFFFFF);

        context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.selected_slot", this.selectedSlot + 1), rightColumnX, top + 44, 0xFFFFFF);
        if (selectedStack.isEmpty()) {
            context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.empty_slot"), rightColumnX, top + 58, 0xC0C0C0);
        } else {
            context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.selected_item", selectedStack.getHoverName()), rightColumnX, top + 58, 0xFFFFFF);
        }

        context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.enchantments"), rightColumnX, top + 80, 0xFFFFFF);
        context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.enchantments_help"), rightColumnX, top + 112, 0x8F9AA7);
        context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.count"), rightColumnX, top + 128, 0xFFFFFF);
        context.text(this.font, Component.translatable("adhd_reloginer.inventory_editor.max_stack_size"), rightColumnX + 106, top + 128, 0xFFFFFF);

        if (this.statusMessage != null && !this.statusMessage.getString().isEmpty()) {
            context.text(this.font, this.statusMessage, rightColumnX, top + 225, this.statusColor);
        }

        super.extractRenderState(context, mouseX, mouseY, tickDelta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.gui.setScreen(null);
        }
    }

    private void adhd_reloginer$layoutElements() {
        int left = this.adhd_reloginer$getPanelLeft();
        int top = this.adhd_reloginer$getPanelTop();
        int slotStartX = left + 16;
        int slotStartY = top + 56;

        for (int displayIndex = 0; displayIndex < this.slotWidgets.size(); displayIndex++) {
            InventorySlotWidget widget = this.slotWidgets.get(displayIndex);
            int row = displayIndex / SLOT_COLUMNS;
            int column = displayIndex % SLOT_COLUMNS;
            int y = slotStartY + row * SLOT_SIZE;
            if (row == 3) {
                y += 7;
            }

            widget.setPosition(slotStartX + column * SLOT_SIZE, y);
        }

        int editorX = left + 220;
        this.enchantmentsBox.setPosition(editorX, top + 90);
        this.countBox.setPosition(editorX, top + 140);
        this.maxStackSizeBox.setPosition(editorX + 106, top + 140);
        this.unbreakableButton.setPosition(editorX, top + 170);
        this.applyButton.setPosition(editorX, top + 196);
        this.reloadButton.setPosition(editorX + 68, top + 196);
        this.closeButton.setPosition(editorX + 136, top + 196);
    }

    private int adhd_reloginer$getPanelLeft() {
        return this.width / 2 - PANEL_WIDTH / 2;
    }

    private int adhd_reloginer$getPanelTop() {
        return Math.max(18, this.height / 2 - PANEL_HEIGHT / 2);
    }

    private int adhd_reloginer$inventorySlotForDisplayIndex(int displayIndex) {
        return displayIndex < 27 ? displayIndex + 9 : displayIndex - 27;
    }

    private void adhd_reloginer$setSelectedSlot(int inventorySlot) {
        this.selectedSlot = inventorySlot;
        this.adhd_reloginer$loadSelectedStack();
    }

    private ItemStack adhd_reloginer$getSelectedStack() {
        return this.adhd_reloginer$getStack(this.selectedSlot);
    }

    private ItemStack adhd_reloginer$getStack(int inventorySlot) {
        if (this.minecraft == null || this.minecraft.player == null) {
            return ItemStack.EMPTY;
        }

        Inventory inventory = this.minecraft.player.getInventory();
        return inventorySlot >= 0 && inventorySlot < inventory.getContainerSize()
                ? inventory.getItem(inventorySlot)
                : ItemStack.EMPTY;
    }

    private void adhd_reloginer$loadSelectedStack() {
        ItemStack stack = this.adhd_reloginer$getSelectedStack();
        if (stack.isEmpty()) {
            this.enchantmentsBox.setValue("");
            this.countBox.setValue("");
            this.maxStackSizeBox.setValue("");
            this.unbreakable = false;
        } else {
            this.enchantmentsBox.setValue(this.adhd_reloginer$serializeEnchantments(stack));
            this.countBox.setValue(Integer.toString(stack.getCount()));
            this.maxStackSizeBox.setValue(stack.hasNonDefault(DataComponents.MAX_STACK_SIZE)
                    ? Integer.toString(stack.getOrDefault(DataComponents.MAX_STACK_SIZE, stack.getItem().getDefaultMaxStackSize()))
                    : "");
            this.unbreakable = stack.has(DataComponents.UNBREAKABLE);
        }

        this.adhd_reloginer$updateUnbreakableButton();
        this.adhd_reloginer$updateControlStates();
    }

    private void adhd_reloginer$updateControlStates() {
        boolean editable = !this.adhd_reloginer$getSelectedStack().isEmpty();
        this.enchantmentsBox.setEditable(editable);
        this.countBox.setEditable(editable);
        this.maxStackSizeBox.setEditable(editable);
        this.unbreakableButton.active = editable;
        this.applyButton.active = editable;
        this.reloadButton.active = editable;
    }

    private void adhd_reloginer$updateUnbreakableButton() {
        this.unbreakableButton.setMessage(CommonComponents.optionStatus(
                Component.translatable("adhd_reloginer.inventory_editor.unbreakable"),
                this.unbreakable
        ));
    }

    private void adhd_reloginer$applyChanges() {
        try {
            LocalPlayer player = this.minecraft.player;
            if (player == null || this.minecraft.level == null) {
                throw new EditorValidationException(Component.translatable("adhd_reloginer.inventory_editor.error.missing_player"));
            }

            ItemStack original = this.adhd_reloginer$getSelectedStack();
            if (original.isEmpty()) {
                throw new EditorValidationException(Component.translatable("adhd_reloginer.inventory_editor.error.empty_slot"));
            }

            int count = this.adhd_reloginer$parseBoundedInt(
                    this.countBox.getValue(),
                    "adhd_reloginer.inventory_editor.count",
                    1,
                    99
            );
            Integer customMaxStackSize = this.adhd_reloginer$parseOptionalMaxStackSize(
                    this.maxStackSizeBox.getValue(),
                    "adhd_reloginer.inventory_editor.max_stack_size"
            );

            ItemStack updated = new ItemStack(
                    original.typeHolder(),
                    original.getCount(),
                    original.getComponentsPatch().forget(this::adhd_reloginer$isEditorManagedComponent)
            );
            if (customMaxStackSize == null) {
                this.maxStackSizeBox.setValue("");
            } else {
                updated.set(DataComponents.MAX_STACK_SIZE, customMaxStackSize);
            }

            if (this.unbreakable) {
                updated.set(DataComponents.UNBREAKABLE, Unit.INSTANCE);
            }

            DataComponentType<ItemEnchantments> enchantmentsType = this.adhd_reloginer$getEnchantmentsType(updated);
            ItemEnchantments enchantments = this.adhd_reloginer$parseEnchantments(this.enchantmentsBox.getValue());
            if (!enchantments.isEmpty()) {
                updated.set(enchantmentsType, enchantments);
            }

            int effectiveMaxStackSize = customMaxStackSize == null
                    ? updated.getItem().getDefaultMaxStackSize()
                    : customMaxStackSize;
            int clampedCount = Math.min(count, effectiveMaxStackSize);
            updated.setCount(clampedCount);

            this.adhd_reloginer$syncInventorySlot(player, this.selectedSlot, updated);
            this.adhd_reloginer$loadSelectedStack();

            if (clampedCount != count) {
                this.adhd_reloginer$setStatus(
                        Component.translatable("adhd_reloginer.inventory_editor.status.updated_clamped", clampedCount),
                        SUCCESS_STATUS_COLOR
                );
            } else {
                this.adhd_reloginer$setStatus(
                        Component.translatable("adhd_reloginer.inventory_editor.status.updated"),
                        SUCCESS_STATUS_COLOR
                );
            }
        } catch (EditorValidationException exception) {
            this.adhd_reloginer$setStatus(exception.message(), ERROR_STATUS_COLOR);
        }
    }

    private int adhd_reloginer$parseBoundedInt(String value, String labelKey, int min, int max) throws EditorValidationException {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed < min || parsed > max) {
                throw new EditorValidationException(Component.translatable(
                        "adhd_reloginer.inventory_editor.error.value_range",
                        Component.translatable(labelKey),
                        min,
                        max
                ));
            }

            return parsed;
        } catch (NumberFormatException exception) {
            throw new EditorValidationException(Component.translatable(
                    "adhd_reloginer.inventory_editor.error.value_range",
                    Component.translatable(labelKey),
                    min,
                    max
            ));
        }
    }

    private Integer adhd_reloginer$parseOptionalMaxStackSize(String value, String labelKey) throws EditorValidationException {
        String trimmed = value.trim();
        if (trimmed.isEmpty() || trimmed.equals("-1")) {
            return null;
        }

        return this.adhd_reloginer$parseBoundedInt(trimmed, labelKey, 1, 99);
    }

    private ItemEnchantments adhd_reloginer$parseEnchantments(String value) throws EditorValidationException {
        if (this.minecraft == null || this.minecraft.level == null) {
            throw new EditorValidationException(Component.translatable("adhd_reloginer.inventory_editor.error.missing_player"));
        }

        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return ItemEnchantments.EMPTY;
        }

        HolderGetter<Enchantment> enchantments = this.minecraft.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);

        for (String rawEntry : trimmed.split(",")) {
            String entry = rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }

            int separator = entry.indexOf('=');
            if (separator <= 0 || separator >= entry.length() - 1) {
                throw new EditorValidationException(Component.translatable("adhd_reloginer.inventory_editor.error.enchantment_entry"));
            }

            String rawId = entry.substring(0, separator).trim();
            String rawLevel = entry.substring(separator + 1).trim();
            Identifier enchantmentId = Identifier.tryParse(rawId.contains(":") ? rawId : "minecraft:" + rawId);
            if (enchantmentId == null) {
                throw new EditorValidationException(Component.translatable("adhd_reloginer.inventory_editor.error.enchantment_entry"));
            }

            int level = this.adhd_reloginer$parseBoundedInt(rawLevel, "adhd_reloginer.inventory_editor.enchantments", 1, Enchantment.MAX_LEVEL);
            Holder<Enchantment> holder = enchantments.get(ResourceKey.create(Registries.ENCHANTMENT, enchantmentId))
                    .orElseThrow(() -> new EditorValidationException(Component.translatable(
                            "adhd_reloginer.inventory_editor.error.enchantment_unknown",
                            enchantmentId
                    )));

            mutable.set(holder, level);
        }

        return mutable.toImmutable();
    }

    private String adhd_reloginer$serializeEnchantments(ItemStack stack) {
        ItemEnchantments enchantments = stack.getOrDefault(this.adhd_reloginer$getEnchantmentsType(stack), ItemEnchantments.EMPTY);
        if (enchantments.isEmpty()) {
            return "";
        }

        StringJoiner joiner = new StringJoiner(",");
        enchantments.entrySet().stream()
                .sorted(Comparator.comparing(entry -> entry.getKey().unwrapKey().map(ResourceKey::identifier).map(Identifier::toString).orElse("")))
                .forEach(entry -> {
                    String key = entry.getKey().unwrapKey()
                            .map(ResourceKey::identifier)
                            .map(Identifier::toString)
                            .orElse("minecraft:unknown");
                    joiner.add(key + "=" + entry.getIntValue());
                });
        return joiner.toString();
    }

    private DataComponentType<ItemEnchantments> adhd_reloginer$getEnchantmentsType(ItemStack stack) {
        Item item = stack.getItem();
        return item == Items.ENCHANTED_BOOK ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
    }

    private boolean adhd_reloginer$isEditorManagedComponent(DataComponentType<?> type) {
        return type == DataComponents.MAX_STACK_SIZE
                || type == DataComponents.UNBREAKABLE
                || type == DataComponents.ENCHANTMENTS
                || type == DataComponents.STORED_ENCHANTMENTS;
    }

    private void adhd_reloginer$syncInventorySlot(LocalPlayer player, int inventorySlot, ItemStack stack) {
        ItemStack localStack = stack.copy();
        Inventory inventory = player.getInventory();
        inventory.setItem(inventorySlot, localStack);

        int menuSlot = this.adhd_reloginer$resolveMenuSlot(player, inventorySlot);
        if (menuSlot >= 0) {
            Slot slot = player.inventoryMenu.getSlot(menuSlot);
            slot.setByPlayer(localStack.copy());
            if (this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleCreativeModeItemAdd(localStack.copy(), menuSlot);
            }
        }

        player.inventoryMenu.broadcastChanges();
    }

    private int adhd_reloginer$resolveMenuSlot(LocalPlayer player, int inventorySlot) {
        Inventory inventory = player.getInventory();
        for (int menuSlot = 0; menuSlot < player.inventoryMenu.slots.size(); menuSlot++) {
            Slot slot = player.inventoryMenu.getSlot(menuSlot);
            if (slot.container == inventory && slot.getContainerSlot() == inventorySlot) {
                return menuSlot;
            }
        }

        return -1;
    }

    private void adhd_reloginer$setStatus(Component message, int color) {
        this.statusMessage = message;
        this.statusColor = color;
    }

    private final class InventorySlotWidget extends AbstractWidget {
        private final int inventorySlot;

        private InventorySlotWidget(int inventorySlot) {
            super(0, 0, 18, 18, Component.translatable("adhd_reloginer.inventory_editor.slot_button", inventorySlot + 1));
            this.inventorySlot = inventorySlot;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float tickDelta) {
            ItemStack stack = CreativeInventoryEditorScreen.this.adhd_reloginer$getStack(this.inventorySlot);
            int outlineColor = this.inventorySlot == CreativeInventoryEditorScreen.this.selectedSlot
                    ? 0xFFE0C341
                    : this.isHoveredOrFocused()
                    ? 0xFFFFFFFF
                    : 0xFF5B6674;

            context.fill(this.getX(), this.getY(), this.getRight(), this.getBottom(), 0xFF1C2229);
            context.outline(this.getX(), this.getY(), this.getWidth(), this.getHeight(), outlineColor);

            if (!stack.isEmpty()) {
                context.item(stack, this.getX() + 1, this.getY() + 1);
                context.itemDecorations(CreativeInventoryEditorScreen.this.font, stack, this.getX() + 1, this.getY() + 1);
                if (this.isHovered()) {
                    context.setTooltipForNextFrame(CreativeInventoryEditorScreen.this.font, stack, mouseX, mouseY);
                }
            }
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean dblClick) {
            AbstractWidget.playButtonClickSound(CreativeInventoryEditorScreen.this.minecraft.getSoundManager());
            CreativeInventoryEditorScreen.this.adhd_reloginer$setSelectedSlot(this.inventorySlot);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            this.defaultButtonNarrationText(output);
        }
    }

    private static final class EditorValidationException extends Exception {
        private final Component message;

        private EditorValidationException(Component message) {
            this.message = message;
        }

        private Component message() {
            return this.message;
        }
    }
}
