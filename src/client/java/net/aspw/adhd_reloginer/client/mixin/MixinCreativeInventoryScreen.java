package net.aspw.adhd_reloginer.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.aspw.adhd_reloginer.client.creative.ExtendedCreativeHotbar;
import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class MixinCreativeInventoryScreen extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {
    @Shadow
    @Final
    static SimpleContainer CONTAINER;

    @Shadow
    private static CreativeModeTab selectedTab;

    @Shadow
    private float scrollOffs;

    protected MixinCreativeInventoryScreen(CreativeModeInventoryScreen.ItemPickerMenu handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Inject(method = "showTab", at = @At("TAIL"), require = 1)
    private void adhd_reloginer$extendSavedHotbarTab(CreativeModeTab group, CallbackInfo ci) {
        if (!AdhdReloginerConfig.get().extendedSavedHotbarsEnabled
                || group.getType() != CreativeModeTab.Type.HOTBAR
                || this.minecraft == null
                || this.minecraft.level == null) {
            return;
        }

        this.adhd_reloginer$rebuildSavedHotbarRows();
        this.scrollOffs = 0.0F;
        this.menu.scrollTo(0.0F);
    }

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true, require = 1)
    private void adhd_reloginer$handleSavedHotbarClicks(SlotWidget slotWidget, int slotId, int button, ContainerInput actionType, CallbackInfo ci) {
        Slot slot = slotWidget == null ? null : slotWidget.slot();
        if (!AdhdReloginerConfig.get().extendedSavedHotbarsEnabled
                || !this.adhd_reloginer$isRightCtrlDown()
                || !this.adhd_reloginer$isSavedHotbarSlot(slot)) {
            return;
        }

        int hotbarIndex = this.adhd_reloginer$getDisplayedHotbarIndex(slot);
        if (hotbarIndex < 0 || hotbarIndex >= ExtendedCreativeHotbar.EXTENDED_ENTRY_COUNT) {
            return;
        }

        if (button == 0) {
            this.adhd_reloginer$loadHotbar(hotbarIndex);
            ci.cancel();
            return;
        }

        if (button == 1) {
            this.adhd_reloginer$saveHotbar(hotbarIndex);
            ci.cancel();
        }
    }

    @WrapOperation(method = "lambda$new$4", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/Tooltip;createForItem(Ljava/util/List;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/client/gui/components/Tooltip;"),
            require = 2)
    private Tooltip adhd_reloginer$addSavedHotbarTooltip(List<Component> lines, ItemStack stack, Operation<Tooltip> original, Slot slot) {
        int hotbarIndex = this.adhd_reloginer$getDisplayedHotbarIndex(slot);
        if (!AdhdReloginerConfig.get().extendedSavedHotbarsEnabled || hotbarIndex < 0) {
            return original.call(lines, stack);
        }

        List<Component> tooltip = new ArrayList<>(lines);
        if (!(stack.is(Items.PAPER) && stack.get(DataComponents.CREATIVE_SLOT_LOCK) != null)) {
            tooltip.add(Component.literal(""));
        }
        tooltip.add(Component.translatable("adhd_reloginer.hotbar.slot", hotbarIndex + 1).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.translatable("adhd_reloginer.hotbar.tooltip.load_click").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("adhd_reloginer.hotbar.tooltip.save_click").withStyle(ChatFormatting.GRAY));
        return original.call(tooltip, stack);
    }

    @Unique
    private void adhd_reloginer$rebuildSavedHotbarRows() {
        HotbarManager storage = this.minecraft.getHotbarManager();
        this.menu.items.clear();
        for (int hotbarIndex = 0; hotbarIndex < ExtendedCreativeHotbar.EXTENDED_ENTRY_COUNT; hotbarIndex++) {
            Hotbar entry = storage.get(hotbarIndex);
            if (entry.isEmpty()) {
                this.adhd_reloginer$appendPlaceholderRow(hotbarIndex);
            } else {
                this.menu.items.addAll(entry.load(this.minecraft.level.registryAccess()));
            }
        }
    }

    @Unique
    private void adhd_reloginer$appendPlaceholderRow(int hotbarIndex) {
        int markerColumn = hotbarIndex < ExtendedCreativeHotbar.VANILLA_ENTRY_COUNT ? hotbarIndex : 0;
        for (int column = 0; column < Inventory.getSelectionSize(); column++) {
            this.menu.items.add(column == markerColumn ? this.adhd_reloginer$createPlaceholderStack(hotbarIndex) : ItemStack.EMPTY);
        }
    }

    @Unique
    private ItemStack adhd_reloginer$createPlaceholderStack(int hotbarIndex) {
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.set(DataComponents.CREATIVE_SLOT_LOCK, Unit.INSTANCE);
        stack.set(DataComponents.ITEM_NAME, this.adhd_reloginer$getPlaceholderName(hotbarIndex));
        stack.set(DataComponents.LORE, new ItemLore(List.of(
                Component.translatable("adhd_reloginer.hotbar.tooltip.load_click"),
                Component.translatable("adhd_reloginer.hotbar.tooltip.save_click")
        )));
        return stack;
    }

    @Unique
    private Component adhd_reloginer$getPlaceholderName(int hotbarIndex) {
        if (hotbarIndex < ExtendedCreativeHotbar.VANILLA_ENTRY_COUNT) {
            Component hotbarKey = this.minecraft.options.keyHotbarSlots[hotbarIndex].getTranslatedKeyMessage();
            Component saveKey = this.minecraft.options.keySaveHotbarActivator.getTranslatedKeyMessage();
            return Component.translatable("inventory.hotbarInfo", saveKey, hotbarKey);
        }

        return Component.translatable("adhd_reloginer.hotbar.slot", hotbarIndex + 1);
    }

    @Unique
    private boolean adhd_reloginer$isSavedHotbarSlot(Slot slot) {
        return slot != null
                && selectedTab != null
                && selectedTab.getType() == CreativeModeTab.Type.HOTBAR
                && slot.container == CONTAINER
                && slot.getContainerSlot() >= 0
                && slot.getContainerSlot() < ExtendedCreativeHotbar.VISIBLE_ROWS * Inventory.getSelectionSize();
    }

    @Unique
    private int adhd_reloginer$getDisplayedHotbarIndex(Slot slot) {
        if (!this.adhd_reloginer$isSavedHotbarSlot(slot)) {
            return -1;
        }

        int visibleRow = slot.getContainerSlot() / Inventory.getSelectionSize();
        int overflowRows = Math.max(Mth.positiveCeilDiv(this.menu.items.size(), Inventory.getSelectionSize()) - ExtendedCreativeHotbar.VISIBLE_ROWS, 0);
        int firstVisibleRow = Math.max((int) (this.scrollOffs * overflowRows + 0.5F), 0);
        return firstVisibleRow + visibleRow;
    }

    @Unique
    private void adhd_reloginer$loadHotbar(int hotbarIndex) {
        LocalPlayer player = this.minecraft.player;
        if (player == null || this.minecraft.level == null || this.minecraft.gameMode == null) {
            return;
        }

        Hotbar entry = this.minecraft.getHotbarManager().get(hotbarIndex);
        if (entry.isEmpty()) {
            this.adhd_reloginer$showHotbarMessage(Component.translatable("adhd_reloginer.hotbar.empty_slot", hotbarIndex + 1));
            return;
        }

        List<ItemStack> stacks = entry.load(this.minecraft.level.registryAccess());
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            ItemStack stack = stacks.get(slot);
            player.getInventory().setItem(slot, stack);
            this.minecraft.gameMode.handleCreativeModeItemAdd(stack, 36 + slot);
        }
        player.inventoryMenu.broadcastChanges();
        this.adhd_reloginer$showHotbarMessage(Component.translatable("adhd_reloginer.hotbar.loaded", hotbarIndex + 1));
    }

    @Unique
    private void adhd_reloginer$saveHotbar(int hotbarIndex) {
        LocalPlayer player = this.minecraft.player;
        if (player == null || this.minecraft.level == null) {
            return;
        }

        HotbarManager storage = this.minecraft.getHotbarManager();
        storage.get(hotbarIndex).storeFrom(player.getInventory(), this.minecraft.level.registryAccess());
        storage.save();

        this.adhd_reloginer$rebuildSavedHotbarRows();
        this.menu.scrollTo(this.scrollOffs);
        this.adhd_reloginer$showHotbarMessage(Component.translatable("adhd_reloginer.hotbar.saved", hotbarIndex + 1));
    }

    @Unique
    private void adhd_reloginer$showHotbarMessage(Component message) {
        this.minecraft.gui.hud.setOverlayMessage(message, false);
        this.minecraft.getNarrator().saySystemNow(message);
    }

    @Unique
    private boolean adhd_reloginer$isRightCtrlDown() {
        return InputConstants.isKeyDown(InputConstants.KEY_RCONTROL);
    }
}
