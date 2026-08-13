package net.aspw.adhd_reloginer.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.aspw.adhd_reloginer.client.Adhd_reloginerClient;
import net.aspw.adhd_reloginer.client.util.ProxyManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;

public final class AdhdReloginerConfig {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("adhd_reloginer.json");

    private static Data data = loadFromDisk();

    private AdhdReloginerConfig() {
    }

    public static Data get() {
        return data;
    }

    public static Data copy() {
        return data.copy();
    }

    public static void replace(Data newData) {
        data = newData.copy();
        save();
        applyRuntimeChanges();
    }

    private static Data loadFromDisk() {
        if (!Files.exists(CONFIG_PATH)) {
            Data defaults = new Data();
            write(defaults);
            return defaults;
        }

        try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject()) {
                throw new JsonParseException("config file was empty");
            }

            JsonObject root = element.getAsJsonObject();
            Data defaults = new Data();
            Data loaded = new Data();
            loaded.customCreativeTabsEnabled = readBoolean(root, "customCreativeTabsEnabled", defaults.customCreativeTabsEnabled);
            loaded.alwaysShowOperatorTab = readBoolean(root, "alwaysShowOperatorTab", defaults.alwaysShowOperatorTab);
            loaded.extendedSavedHotbarsEnabled = readBoolean(root, "extendedSavedHotbarsEnabled", defaults.extendedSavedHotbarsEnabled);
            loaded.creativeInventoryEditorEnabled = readBoolean(root, "creativeInventoryEditorEnabled", defaults.creativeInventoryEditorEnabled);
            loaded.pauseMenuButtonsEnabled = readBoolean(root, "pauseMenuButtonsEnabled", defaults.pauseMenuButtonsEnabled);
            loaded.multiplayerScreenButtonsEnabled = readBoolean(root, "multiplayerScreenButtonsEnabled", defaults.multiplayerScreenButtonsEnabled);
            loaded.directConnectButtonsEnabled = readBoolean(root, "directConnectButtonsEnabled", defaults.directConnectButtonsEnabled);
            loaded.disconnectedScreenButtonsEnabled = readBoolean(root, "disconnectedScreenButtonsEnabled", defaults.disconnectedScreenButtonsEnabled);
            loaded.proxyFeaturesEnabled = readBoolean(root, "proxyFeaturesEnabled", defaults.proxyFeaturesEnabled);
            loaded.proxySpec = readString(root, "proxySpec", defaults.proxySpec);
            loaded.gomiAltsApiKey = readString(root, "gomiAltsApiKey", defaults.gomiAltsApiKey);
            loaded.windowTitleDetailsEnabled = readBoolean(root, "windowTitleDetailsEnabled", defaults.windowTitleDetailsEnabled);
            return loaded;
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Failed to load config from {}", CONFIG_PATH, exception);
            Data defaults = new Data();
            write(defaults);
            return defaults;
        }
    }

    private static boolean readBoolean(JsonObject root, String key, boolean defaultValue) {
        JsonElement value = root.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsBoolean() : defaultValue;
    }

    private static String readString(JsonObject root, String key, String defaultValue) {
        JsonElement value = root.get(key);
        return value != null && value.isJsonPrimitive() ? value.getAsString() : defaultValue;
    }

    public static void setProxySpec(String proxySpec) {
        data.proxySpec = proxySpec == null ? "" : proxySpec;
        save();
    }

    public static void setGomiAltsApiKey(String apiKey) {
        data.gomiAltsApiKey = apiKey == null ? "" : apiKey;
        save();
    }

    private static void save() {
        write(data);
    }

    private static void write(Data config) {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException exception) {
            LOGGER.error("Failed to write config to {}", CONFIG_PATH, exception);
        }
    }

    private static void applyRuntimeChanges() {
        if (!data.proxyFeaturesEnabled) {
            ProxyManager.disconnectProxy();
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) {
            return;
        }

        minecraft.execute(() -> {
            minecraft.updateTitle();

            if (minecraft.level != null) {
                boolean hasGameMasterPermissions = minecraft.player != null && minecraft.player.canUseGameMasterBlocks();
                CreativeModeTabs.tryRebuildTabContents(
                        minecraft.level.enabledFeatures(),
                        hasGameMasterPermissions,
                        minecraft.level.registryAccess()
                );
            }
        });
    }

    public static final class Data {
        @SerializedName("customCreativeTabsEnabled")
        public boolean customCreativeTabsEnabled = true;
        @SerializedName("alwaysShowOperatorTab")
        public boolean alwaysShowOperatorTab = true;
        @SerializedName("extendedSavedHotbarsEnabled")
        public boolean extendedSavedHotbarsEnabled = true;
        @SerializedName("creativeInventoryEditorEnabled")
        public boolean creativeInventoryEditorEnabled = true;
        @SerializedName("pauseMenuButtonsEnabled")
        public boolean pauseMenuButtonsEnabled = true;
        @SerializedName("multiplayerScreenButtonsEnabled")
        public boolean multiplayerScreenButtonsEnabled = true;
        @SerializedName("directConnectButtonsEnabled")
        public boolean directConnectButtonsEnabled = true;
        @SerializedName("disconnectedScreenButtonsEnabled")
        public boolean disconnectedScreenButtonsEnabled = true;
        @SerializedName("proxyFeaturesEnabled")
        public boolean proxyFeaturesEnabled = true;
        @SerializedName("proxySpec")
        public String proxySpec = "";
        @SerializedName("gomiAltsApiKey")
        public String gomiAltsApiKey = "";
        @SerializedName("windowTitleDetailsEnabled")
        public boolean windowTitleDetailsEnabled = true;

        public Data copy() {
            Data copy = new Data();
            copy.customCreativeTabsEnabled = this.customCreativeTabsEnabled;
            copy.alwaysShowOperatorTab = this.alwaysShowOperatorTab;
            copy.extendedSavedHotbarsEnabled = this.extendedSavedHotbarsEnabled;
            copy.creativeInventoryEditorEnabled = this.creativeInventoryEditorEnabled;
            copy.pauseMenuButtonsEnabled = this.pauseMenuButtonsEnabled;
            copy.multiplayerScreenButtonsEnabled = this.multiplayerScreenButtonsEnabled;
            copy.directConnectButtonsEnabled = this.directConnectButtonsEnabled;
            copy.disconnectedScreenButtonsEnabled = this.disconnectedScreenButtonsEnabled;
            copy.proxyFeaturesEnabled = this.proxyFeaturesEnabled;
            copy.proxySpec = this.proxySpec;
            copy.gomiAltsApiKey = this.gomiAltsApiKey;
            copy.windowTitleDetailsEnabled = this.windowTitleDetailsEnabled;
            return copy;
        }
    }
}
