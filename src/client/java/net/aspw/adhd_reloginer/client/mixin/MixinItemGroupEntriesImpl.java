package net.aspw.adhd_reloginer.client.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;
import java.util.Set;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

@Mixin(targets = "net.minecraft.world.item.CreativeModeTab$ItemDisplayBuilder")
public abstract class MixinItemGroupEntriesImpl {

    @Shadow
    @Final
    public Collection<ItemStack> tabContents;

    @Shadow
    @Final
    private FeatureFlagSet featureFlagSet;

    @Shadow
    @Final
    public Set<ItemStack> searchTabContents;

    @Shadow
    @Final
    private CreativeModeTab tab;

    @Inject(method = "accept", at = @At("HEAD"), cancellable = true)
    private void creativeItemStackSizeHook(ItemStack stack, CreativeModeTab.TabVisibility visibility, CallbackInfo ci) {
        ci.cancel();

        boolean duplicate = this.tabContents.contains(stack) && visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY;
        if (duplicate) {
            throw new IllegalStateException(
                    "Accidentally adding the same item stack twice " + stack.getDisplayName().getString()
                            + " to a Creative Mode Tab: " + this.tab.getDisplayName().getString()
            );
        }

        if (!stack.getItem().isEnabled(this.featureFlagSet)) {
            return;
        }

        switch (visibility) {
            case PARENT_AND_SEARCH_TABS -> {
                this.tabContents.add(stack);
                this.searchTabContents.add(stack);
            }
            case PARENT_TAB_ONLY -> this.tabContents.add(stack);
            case SEARCH_TAB_ONLY -> this.searchTabContents.add(stack);
        }
    }
}
