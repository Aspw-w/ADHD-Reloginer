package net.aspw.adhd_reloginer.client.mixin;

import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import net.aspw.adhd_reloginer.client.creative.ExtendedCreativeHotbar;
import net.minecraft.client.HotbarManager;
import net.minecraft.client.player.inventory.Hotbar;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixTypes;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;

@Mixin(HotbarManager.class)
public abstract class MixinHotbarStorage {
    @Unique
    private static final Logger ADHD_RELOGINER$LOGGER = LogUtils.getLogger();
    @Unique
    private static final int ADHD_RELOGINER$HOTBAR_DATA_VERSION = 1343;

    @Shadow
    @Final
    private Path optionsFile;

    @Shadow
    @Final
    private DataFixer fixerUpper;

    @Shadow
    @Final
    @Mutable
    private Hotbar[] hotbars;

    @Shadow
    private boolean loaded;

    @Unique
    private Path adhd_reloginer$moddedFile;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void adhd_reloginer$extendStorage(Path directory, DataFixer dataFixer, CallbackInfo ci) {
        this.adhd_reloginer$moddedFile = directory.resolve(ExtendedCreativeHotbar.MODDED_STORAGE_FILE);
        if (this.hotbars.length >= ExtendedCreativeHotbar.EXTENDED_ENTRY_COUNT) {
            return;
        }

        Hotbar[] expandedEntries = new Hotbar[ExtendedCreativeHotbar.EXTENDED_ENTRY_COUNT];
        System.arraycopy(this.hotbars, 0, expandedEntries, 0, this.hotbars.length);
        for (int index = this.hotbars.length; index < expandedEntries.length; index++) {
            expandedEntries[index] = new Hotbar();
        }
        this.hotbars = expandedEntries;
    }

    @Inject(method = "get", at = @At("HEAD"), cancellable = true)
    private void adhd_reloginer$getSavedHotbar(int index, CallbackInfoReturnable<Hotbar> cir) {
        if (!this.loaded) {
            this.adhd_reloginer$loadAllEntries();
            this.loaded = true;
        }

        cir.setReturnValue(this.hotbars[index]);
    }

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void adhd_reloginer$saveSplitStorage(CallbackInfo ci) {
        if (!this.loaded) {
            this.adhd_reloginer$loadAllEntries();
            this.loaded = true;
        }

        this.adhd_reloginer$writeEntries(this.optionsFile, 0, ExtendedCreativeHotbar.VANILLA_ENTRY_COUNT);
        this.adhd_reloginer$writeEntries(this.adhd_reloginer$moddedFile, ExtendedCreativeHotbar.VANILLA_ENTRY_COUNT, ExtendedCreativeHotbar.EXTENDED_ENTRY_COUNT);
        ci.cancel();
    }

    @Unique
    private void adhd_reloginer$loadAllEntries() {
        this.adhd_reloginer$resetEntries();
        this.adhd_reloginer$loadEntries(this.optionsFile, 0, ExtendedCreativeHotbar.VANILLA_ENTRY_COUNT);
        this.adhd_reloginer$loadEntries(this.adhd_reloginer$moddedFile, ExtendedCreativeHotbar.VANILLA_ENTRY_COUNT, ExtendedCreativeHotbar.EXTENDED_ENTRY_COUNT);
    }

    @Unique
    private void adhd_reloginer$resetEntries() {
        for (int index = 0; index < this.hotbars.length; index++) {
            this.hotbars[index] = new Hotbar();
        }
    }

    @Unique
    private void adhd_reloginer$loadEntries(Path path, int startIndex, int endIndex) {
        try {
            CompoundTag root = NbtIo.read(path);
            if (root == null) {
                return;
            }

            int dataVersion = NbtUtils.getDataVersion(root, ADHD_RELOGINER$HOTBAR_DATA_VERSION);
            CompoundTag upgradedRoot = DataFixTypes.HOTBAR.updateToCurrentVersion(this.fixerUpper, root, dataVersion);
            for (int index = startIndex; index < endIndex; index++) {
                this.hotbars[index] = this.adhd_reloginer$decodeEntry(upgradedRoot.get(String.valueOf(index)));
            }
        } catch (Exception exception) {
            ADHD_RELOGINER$LOGGER.error("Failed to load creative mode options from {}", path, exception);
        }
    }

    @Unique
    private Hotbar adhd_reloginer$decodeEntry(Tag element) {
        DataResult<Hotbar> result = Hotbar.CODEC.parse(NbtOps.INSTANCE, element);
        return result.resultOrPartial(error -> ADHD_RELOGINER$LOGGER.warn("Failed to parse hotbar: {}", error)).orElseGet(Hotbar::new);
    }

    @Unique
    private void adhd_reloginer$writeEntries(Path path, int startIndex, int endIndex) {
        try {
            CompoundTag root = NbtUtils.addCurrentDataVersion(new CompoundTag());
            for (int index = startIndex; index < endIndex; index++) {
                Tag encodedEntry = Hotbar.CODEC.encodeStart(NbtOps.INSTANCE, this.hotbars[index]).getOrThrow();
                root.put(String.valueOf(index), encodedEntry);
            }
            NbtIo.write(root, path);
        } catch (Exception exception) {
            ADHD_RELOGINER$LOGGER.error("Failed to save creative mode options to {}", path, exception);
        }
    }
}
