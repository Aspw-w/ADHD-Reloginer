package net.aspw.adhd_reloginer.client.mixin;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.aspw.adhd_reloginer.client.config.AdhdReloginerConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeTab.class)
public abstract class MixinCreativeModeTab {

    @Shadow
    private Collection<ItemStack> displayItems;

    @Shadow
    private Set<ItemStack> displayItemsSearchTab;

    @ModifyVariable(method = "buildContents", at = @At("HEAD"), argsOnly = true)
    private CreativeModeTab.ItemDisplayParameters adhd_reloginer$forceOperatorTabPermissions(CreativeModeTab.ItemDisplayParameters parameters) {
        if (!AdhdReloginerConfig.get().alwaysShowOperatorTab || !this.adhd_reloginer$isOperatorTab()) {
            return parameters;
        }

        FeatureFlagSet enabledFeatures = parameters.enabledFeatures();
        HolderLookup.Provider holders = parameters.holders();
        return new CreativeModeTab.ItemDisplayParameters(enabledFeatures, true, holders);
    }

    @Inject(method = "buildContents", at = @At("HEAD"), cancellable = true)
    private void adhd_reloginer$disableCustomTabContents(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        if (AdhdReloginerConfig.get().customCreativeTabsEnabled || !this.adhd_reloginer$isModTab()) {
            return;
        }

        this.displayItems = List.of();
        this.displayItemsSearchTab = Set.of();
        ci.cancel();
    }

    @Inject(method = "shouldDisplay", at = @At("RETURN"), cancellable = true)
    private void adhd_reloginer$hideCustomTabsWhenDisabled(CallbackInfoReturnable<Boolean> cir) {
        if (!AdhdReloginerConfig.get().customCreativeTabsEnabled && this.adhd_reloginer$isModTab()) {
            cir.setReturnValue(false);
        }
    }

    private boolean adhd_reloginer$isOperatorTab() {
        return BuiltInRegistries.CREATIVE_MODE_TAB
                .getResourceKey((CreativeModeTab) (Object) this)
                .filter(CreativeModeTabs.OP_BLOCKS::equals)
                .isPresent();
    }

    private boolean adhd_reloginer$isModTab() {
        Identifier tabId = BuiltInRegistries.CREATIVE_MODE_TAB.getKey((CreativeModeTab) (Object) this);
        return tabId != null && "adhd_reloginer".equals(tabId.getNamespace());
    }
}
