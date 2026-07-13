package net.aspw.adhd_reloginer.client.creative;

import com.mojang.serialization.DataResult;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CreativeLoader {

    private static boolean initialized;

    private static final CreativeModeTab MODIFIED_BLOCKS_TAB = createModifiedBlocksTab();
    private static final CreativeModeTab MODIFIED_ITEMS_TAB = createModifiedItemsTab();
    private static final CreativeModeTab MODIFIED_POTIONS_TAB = createModifiedPotionsTab();
    private static final CreativeModeTab MODIFIED_EGGS_TAB = createModifiedEggsTab();
    private static final CreativeModeTab STACKABLE_COMBAT_TAB = createStackableCombatTab();
    private static final CreativeModeTab STACKABLE_TOOLS_AND_UTILITIES_TAB = createStackableToolsAndUtilitiesTab();
    private static final CreativeModeTab STACKABLE_MORE_ITEMS_TAB = createStackableMoreItemsTab();
    private static final CreativeModeTab MAXIMUM_STACKABLE_ITEMS_TAB = createMaximumStackableItemsTab();
    private static final CreativeModeTab LOCKED_BLOCKS_TAB = createLockedBlocksTab();

    private CreativeLoader() {
    }

    public static void initializeTabs() {
        if (initialized) {
            return;
        }

        initialized = true;
        register("locked_blocks_tab", LOCKED_BLOCKS_TAB);
        register("maximum_stackable_items_tab", MAXIMUM_STACKABLE_ITEMS_TAB);
        register("modified_blocks_tab", MODIFIED_BLOCKS_TAB);
        register("modified_eggs_tab", MODIFIED_EGGS_TAB);
        register("modified_items_tab", MODIFIED_ITEMS_TAB);
        register("modified_potions_tab", MODIFIED_POTIONS_TAB);
        register("stackable_combat_tab", STACKABLE_COMBAT_TAB);
        register("stackable_more_items_tab", STACKABLE_MORE_ITEMS_TAB);
        register("stackable_tools_and_utilities_tab", STACKABLE_TOOLS_AND_UTILITIES_TAB);
    }

    private static void register(String path, CreativeModeTab group) {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Identifier.fromNamespaceAndPath("adhd_reloginer", path), group);
    }

    private static CreativeModeTab createModifiedBlocksTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Modified Blocks"))
                .icon(() -> new ItemStack(Items.BARRIER))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    add(entries, lookup, Items.GRASS_BLOCK, "{components: {\"minecraft:block_state\": {snowy: \"true\"}, \"minecraft:item_name\": 'Snowy Grass Block'}, count: 64, id: \"minecraft:grass_block\"}");
                    add(entries, lookup, Items.PODZOL, "{components: {\"minecraft:block_state\": {snowy: \"true\"}, \"minecraft:item_name\": 'Snowy Podzol'}, count: 64, id: \"minecraft:podzol\"}");
                    add(entries, lookup, Items.MYCELIUM, "{components: {\"minecraft:block_state\": {snowy: \"true\"}, \"minecraft:item_name\": 'Snowy Mycelium'}, count: 64, id: \"minecraft:mycelium\"}");
                    add(entries, lookup, Items.BARREL, "{components: {\"minecraft:block_state\": {open: \"true\"}, \"minecraft:item_name\": 'Opened Barrel'}, count: 64, id: \"minecraft:barrel\"}");
                    add(entries, lookup, Items.BED.red(), "{components: {\"minecraft:block_state\": {part: \"head\"}, \"minecraft:item_name\": 'Half Red Bed'}, count: 64, id: \"minecraft:red_bed\"}");
                    add(entries, lookup, Items.OAK_DOOR, "{components: {\"minecraft:block_state\": {half: \"upper\"}, \"minecraft:item_name\": 'Half Oak Door'}, count: 1, id: \"minecraft:oak_door\"}");
                    add(entries, lookup, Items.CHEST, "{components: {\"minecraft:block_state\": {type: \"right\"}, \"minecraft:item_name\": 'Left Half of Chest'}, count: 64, id: \"minecraft:chest\"}");
                    add(entries, lookup, Items.CHEST, "{components: {\"minecraft:block_state\": {type: \"left\"}, \"minecraft:item_name\": 'Right Half of Chest'}, count: 64, id: \"minecraft:chest\"}");
                    add(entries, lookup, Items.REDSTONE, "{components: {\"minecraft:block_state\": {west: \"none\", east: \"side\", south: \"none\", north: \"none\"}, \"minecraft:item_name\": 'Glitched Redstone Dust'}, count: 64, id: \"minecraft:redstone\"}");
                    add(entries, lookup, Items.REDSTONE, "{components: {\"minecraft:block_state\": {power: \"15\"}, \"minecraft:item_name\": 'Lit Redstone Dust'}, count: 64, id: \"minecraft:redstone\"}");
                    add(entries, lookup, Items.REDSTONE, "{components: {\"minecraft:block_state\": {west: \"up\", east: \"up\", south: \"up\", north: \"up\"}, \"minecraft:item_name\": 'Redstone Dust Block'}, count: 1, id: \"minecraft:redstone\"}");
                    add(entries, lookup, Items.REDSTONE_LAMP, "{components: {\"minecraft:block_state\": {lit: \"true\"}, \"minecraft:item_name\": 'Lit Redstone Lamp'}, count: 64, id: \"minecraft:redstone_lamp\"}");
                    add(entries, lookup, Items.REDSTONE_ORE, "{components: {\"minecraft:block_state\": {lit: \"true\"}, \"minecraft:item_name\": 'Lit Redstone Ore'}, count: 64, id: \"minecraft:redstone_ore\"}");
                    add(entries, lookup, Items.DEEPSLATE_REDSTONE_ORE, "{components: {\"minecraft:block_state\": {lit: \"true\"}, \"minecraft:item_name\": 'Lit Deepslate Redstone Ore'}, count: 64, id: \"minecraft:deepslate_redstone_ore\"}");
                    add(entries, lookup, Items.COMPARATOR, "{components: {\"minecraft:block_state\": {powered: \"true\"}, \"minecraft:item_name\": 'Lit Redstone Comparator'}, count: 64, id: \"minecraft:comparator\"}");
                    add(entries, lookup, Items.REPEATER, "{components: {\"minecraft:block_state\": {powered: \"true\"}, \"minecraft:item_name\": 'Lit Redstone Repeater'}, count: 64, id: \"minecraft:repeater\"}");
                    add(entries, lookup, Items.DAYLIGHT_DETECTOR, "{components: {\"minecraft:block_state\": {inverted: \"true\"}, \"minecraft:item_name\": 'Invented Daylight Detector'}, count: 64, id: \"minecraft:daylight_detector\"}");
                    add(entries, lookup, Items.FURNACE, "{components: {\"minecraft:block_state\": {lit: \"true\"}, \"minecraft:item_name\": 'Lit Furnace'}, count: 64, id: \"minecraft:furnace\"}");
                    add(entries, lookup, Items.BLAST_FURNACE, "{components: {\"minecraft:block_state\": {lit: \"true\"}, \"minecraft:item_name\": 'Lit Blast Furnace'}, count: 64, id: \"minecraft:blast_furnace\"}");
                    add(entries, lookup, Items.SMOKER, "{components: {\"minecraft:block_state\": {lit: \"true\"}, \"minecraft:item_name\": 'Lit Smoker'}, count: 64, id: \"minecraft:smoker\"}");
                    add(entries, lookup, Items.OBSERVER, "{components: {\"minecraft:block_state\": {powered: \"true\"}, \"minecraft:item_name\": 'Lit Observer'}, count: 64, id: \"minecraft:observer\"}");
                    add(entries, lookup, Items.RESPAWN_ANCHOR, "{components: {\"minecraft:block_state\": {charges: \"4\"}, \"minecraft:item_name\": 'Charged Respawn Anchor'}, count: 64, id: \"minecraft:respawn_anchor\"}");
                    add(entries, lookup, Items.COMPOSTER, "{components: {\"minecraft:block_state\": {level: \"8\"}, \"minecraft:item_name\": 'Charged Composter'}, count: 64, id: \"minecraft:composter\"}");
                    add(entries, lookup, Items.END_PORTAL_FRAME, "{components: {\"minecraft:block_state\": {eye: \"true\"}, \"minecraft:item_name\": 'Eyed End Portal Frame'}, count: 64, id: \"minecraft:end_portal_frame\"}");
                    add(entries, lookup, Items.LANTERN, "{components: {\"minecraft:block_state\": {hanging: \"true\"}, \"minecraft:item_name\": 'Hanging Lantern'}, count: 64, id: \"minecraft:lantern\"}");
                    add(entries, lookup, Items.SOUL_LANTERN, "{components: {\"minecraft:item_name\": 'Hanging Soul Lantern'}, count: 64, id: \"minecraft:soul_lantern\"}");
                    add(entries, lookup, Items.LANTERN, "{components: {\"minecraft:block_state\": {hanging: \"false\"}, \"minecraft:item_name\": 'Floor Lantern'}, count: 64, id: \"minecraft:lantern\"}");
                    add(entries, lookup, Items.SOUL_LANTERN, "{components: {\"minecraft:block_state\": {hanging: \"false\"}, \"minecraft:item_name\": 'Floor Soul Lantern'}, count: 64, id: \"minecraft:soul_lantern\"}");
                    add(entries, lookup, Items.CAMPFIRE, "{components: {\"minecraft:block_state\": {lit: \"false\"}, \"minecraft:item_name\": 'OFF Campfire'}, count: 64, id: \"minecraft:campfire\"}");
                    add(entries, lookup, Items.SOUL_CAMPFIRE, "{components: {\"minecraft:block_state\": {lit: \"false\"}, \"minecraft:item_name\": 'OFF Soul Campfire'}, count: 64, id: \"minecraft:soul_campfire\"}");
                    add(entries, lookup, Items.CAMPFIRE, "{components: {\"minecraft:block_state\": {signal_fire: \"true\"}, \"minecraft:item_name\": 'Signal Campfire'}, count: 64, id: \"minecraft:campfire\"}");
                    add(entries, lookup, Items.SOUL_CAMPFIRE, "{components: {\"minecraft:block_state\": {signal_fire: \"true\"}, \"minecraft:item_name\": 'Signal Soul Campfire'}, count: 64, id: \"minecraft:soul_campfire\"}");
                    add(entries, lookup, Items.LEVER, "{components: {\"minecraft:block_state\": {powered: \"true\"}, \"minecraft:item_name\": 'Powered Lever'}, count: 64, id: \"minecraft:lever\"}");
                    add(entries, lookup, Items.OAK_BUTTON, "{components: {\"minecraft:block_state\": {powered: \"true\"}, \"minecraft:item_name\": 'Powered Oak Button'}, count: 64, id: \"minecraft:oak_button\"}");
                    add(entries, lookup, Items.HEAVY_WEIGHTED_PRESSURE_PLATE, "{components: {\"minecraft:block_state\": {power: \"15\"}, \"minecraft:item_name\": 'Powered Heavy Weighted Pressure Plate'}, count: 64, id: \"minecraft:heavy_weighted_pressure_plate\"}");
                    add(entries, lookup, Items.LIGHT_WEIGHTED_PRESSURE_PLATE, "{components: {\"minecraft:block_state\": {power: \"15\"}, \"minecraft:item_name\": 'Powered Light Weighted Pressure Plate'}, count: 64, id: \"minecraft:light_weighted_pressure_plate\"}");
                    add(entries, lookup, Items.OAK_FENCE_GATE, "{components: {\"minecraft:block_state\": {open: \"true\"}, \"minecraft:item_name\": 'Opened Oak Fence Gate'}, count: 64, id: \"minecraft:oak_fence_gate\"}");
                    add(entries, lookup, Items.OAK_SLAB, "{components: {\"minecraft:block_state\": {type: \"top\"}, \"minecraft:item_name\": 'Top Oak Slab'}, count: 64, id: \"minecraft:oak_slab\"}");
                    add(entries, lookup, Items.LIGHT, "{components: {\"minecraft:block_state\": {level: \"0\", waterlogged: \"true\"}, \"minecraft:item_name\": 'Water Logged Light', \"minecraft:custom_data\": {PublicBukkitValues: {\"univault:from\": \"Item submitted to adhd\"}}}, count: 64, id: \"minecraft:light\"}");
                    add(entries, lookup, Items.POINTED_DRIPSTONE, "{components: {\"minecraft:block_state\": {thickness: \"frustum\"}, \"minecraft:item_name\": 'Thick Pointed Dripstone'}, count: 1, id: \"minecraft:pointed_dripstone\"}");
                    add(entries, lookup, Items.SCULK_VEIN, "{components: {\"minecraft:block_state\": {west: \"true\", east: \"true\", up: \"true\", south: \"true\", down: \"true\", north: \"true\"}, \"minecraft:item_name\": 'Sculk Vein Block'}, count: 64, id: \"minecraft:sculk_vein\"}");
                })
                .build();
    }

    private static CreativeModeTab createModifiedItemsTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Modified Items"))
                .icon(() -> new ItemStack(Items.LIGHT))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    add(entries, lookup, Items.ARMOR_STAND, "{components: {\"minecraft:item_name\": 'Armor Stand with Arms', \"minecraft:entity_data\": {id: \"minecraft:armor_stand\", ShowArms: 1}, \"minecraft:max_stack_size\": 64}, count: 64, id: \"minecraft:armor_stand\"}");
                    add(entries, lookup, Items.ARMOR_STAND, "{components: {\"minecraft:item_name\": 'Pocket Performer', \"minecraft:entity_data\": {id: \"minecraft:armor_stand\", Small: 1b, ShowArms: 1b, NoBasePlate: 1b}}, count: 64, id: \"minecraft:armor_stand\"}");
                    add(entries, lookup, Items.ARMOR_STAND, "{components: {\"minecraft:entity_data\": {NoGravity: 1b, DisabledSlots: 4144959, Small: 1b, CustomName: '{\"text\":\"IAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHISIAMVERYSORRYFORTHIS\",\"color\":\"gold\",\"bold\":true,\"italic\":true,\"underlined\":true,\"strikethrough\":true,\"obfuscated\":true}', Silent: 1b, NoBasePlate: 1b, Invulnerable: 1b, Marker: 1b, id: \"minecraft:armor_stand\", Invisible: 1b, Glowing: 0b, CustomNameVisible: 1b}, \"minecraft:item_name\": 'Ultimate Lag Hologram', \"minecraft:custom_data\": {PublicBukkitValues: {\"univault:from\": \"Item submitted to adhd\"}}}, count: 64, id: \"minecraft:armor_stand\"}");
                    add(entries, lookup, Items.FIREWORK_ROCKET, "{components: {\"minecraft:fireworks\": {explosions: [{fade_colors: [I; 0], has_trail: 1b, shape: \"small_ball\", colors: [I; 16777215], has_twinkle: 1b}], flight_duration: 127b}, \"minecraft:enchantments\": {show_in_tooltip: 0b, levels: {}}, \"minecraft:item_name\": 'Longest Firework Rocket', \"minecraft:hide_additional_tooltip\": {}}, count: 64, id: \"minecraft:firework_rocket\"}");
                    add(entries, lookup, Items.FURNACE, "{components: {\"minecraft:item_name\": 'XP Furnace', \"minecraft:container\": [{item: {count: 1, id: \"minecraft:diamond\"}, slot: 2}], \"minecraft:custom_data\": {PublicBukkitValues: {\"univault:from\": \"Item submitted to adhd\"}}, \"minecraft:block_entity_data\": {lit_total_time: 15487s, cooking_time_spent: 0s, cooking_total_time: 200s, id: \"minecraft:furnace\", lit_time_remaining: 15487s, RecipesUsed: {\"minecraft:diamond_from_smelting_diamond_ore\": 2147483647}}}, count: 64, id: \"minecraft:furnace\"}");
                    add(entries, lookup, Items.SPAWNER, "{components: {\"minecraft:item_name\": 'TNT Spawner', \"minecraft:block_entity_data\": {SpawnData: {entity: {block_state: {Name: \"minecraft:tnt\"}, id: \"minecraft:tnt\"}}, id: \"minecraft:mob_spawner\", SpawnPotentials: []}}, count: 64, id: \"minecraft:spawner\"}");
                    add(entries, lookup, Items.TNT, "{components: {\"minecraft:block_state\": {unstable: \"true\"}, \"minecraft:item_name\": 'Unstable TNT'}, count: 64, id: \"minecraft:tnt\"}");
                    add(entries, lookup, Items.NAME_TAG, "{components: {\"minecraft:custom_name\": '\"/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=/(!§()%/§)=\"'}, count: 64, id: \"minecraft:name_tag\"}");
                    add(entries, lookup, Items.COMPASS, "{components: {\"minecraft:lodestone_tracker\": {}}, count: 64, id: \"minecraft:compass\"}");
                    add(entries, lookup, Items.ITEM_FRAME, "{components: {\"minecraft:entity_data\": {Invisible: 1b, id: \"minecraft:item_frame\"}, \"minecraft:item_name\": 'Invisible Item Frame'}, count: 64, id: \"minecraft:item_frame\"}");
                    add(entries, lookup, Items.GLOW_ITEM_FRAME, "{components: {\"minecraft:entity_data\": {Invisible: 1b, id: \"minecraft:glow_item_frame\"}, \"minecraft:item_name\": 'Invisible Glow Item Frame'}, count: 64, id: \"minecraft:glow_item_frame\"}");
                })
                .build();
    }

    private static CreativeModeTab createModifiedPotionsTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Modified Potions"))
                .icon(() -> new ItemStack(Items.POTION))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    add(entries, lookup, Items.POTION, "{components: {\"minecraft:max_stack_size\": 64, \"minecraft:custom_name\": '§eGod Potion', \"minecraft:potion_contents\": {custom_effects: [{duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:regeneration\"}, {duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:resistance\"}, {duration: 19999980, amplifier: 4b, show_icon: 1b, id: \"minecraft:absorption\"}], custom_color: 16711680}}, count: 64, id: \"minecraft:potion\"}");
                    add(entries, lookup, Items.POTION, "{components: {\"minecraft:max_stack_size\": 64, \"minecraft:custom_name\": '§cKill Potion', \"minecraft:potion_contents\": {custom_effects: [{duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:instant_health\"}, {duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:instant_damage\"}], custom_color: 0}}, count: 64, id: \"minecraft:splash_potion\"}");
                    add(entries, lookup, Items.SPLASH_POTION, "{components: {\"minecraft:max_stack_size\": 64, \"minecraft:custom_name\": '§eGod Splash Potion', \"minecraft:potion_contents\": {custom_effects: [{duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:regeneration\"}, {duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:resistance\"}, {duration: 19999980, amplifier: 4b, show_icon: 1b, id: \"minecraft:absorption\"}], custom_color: 16711680}}, count: 64, id: \"minecraft:potion\"}");
                    add(entries, lookup, Items.SPLASH_POTION, "{components: {\"minecraft:max_stack_size\": 64, \"minecraft:custom_name\": '§cKill Splash Potion', \"minecraft:potion_contents\": {custom_effects: [{duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:instant_health\"}, {duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:instant_damage\"}], custom_color: 0}}, count: 64, id: \"minecraft:splash_potion\"}");
                    add(entries, lookup, Items.LINGERING_POTION, "{components: {\"minecraft:max_stack_size\": 64, \"minecraft:custom_name\": '§eGod Lingering Potion', \"minecraft:potion_contents\": {custom_effects: [{duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:regeneration\"}, {duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:resistance\"}, {duration: 19999980, amplifier: 4b, show_icon: 1b, id: \"minecraft:absorption\"}], custom_color: 16711680}}, count: 64, id: \"minecraft:potion\"}");
                    add(entries, lookup, Items.LINGERING_POTION, "{components: {\"minecraft:max_stack_size\": 64, \"minecraft:custom_name\": '§cKill Lingering Potion', \"minecraft:potion_contents\": {custom_effects: [{duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:instant_health\"}, {duration: 19999980, amplifier: 125b, show_icon: 1b, id: \"minecraft:instant_damage\"}], custom_color: 0}}, count: 64, id: \"minecraft:splash_potion\"}");
                })
                .build();
    }

    private static CreativeModeTab createModifiedEggsTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Modified Eggs"))
                .icon(() -> new ItemStack(Items.SHEEP_SPAWN_EGG))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    add(entries, lookup, Items.CREEPER_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {Fuse: 0, id: \"minecraft:creeper\", ignited: 1, NoAI: 1b, ExplosionRadius: 13994210}, \"minecraft:item_name\": 'Creeper Entity Bomb Spawn Egg'}, count: 64, id: \"minecraft:creeper_spawn_egg\"}");
                    add(entries, lookup, Items.CREEPER_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {Fuse: 0s, Count: 1, id: \"minecraft:creeper\", ExplosionRadius: 127}, \"minecraft:item_name\": 'Creeper Block Bomb Spawn Egg', \"minecraft:custom_data\": {PublicBukkitValues: {\"univault:from\": \"Item submitted to adhd\"}}}, count: 64, id: \"minecraft:creeper_spawn_egg\"}");
                    add(entries, lookup, Items.CREEPER_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {powered: 1, id: \"minecraft:creeper\"}, \"minecraft:item_name\": 'Charged Creeper Spawn Egg'}, count: 64, id: \"minecraft:creeper_spawn_egg\"}");
                    add(entries, lookup, Items.ZOMBIE_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {id: \"minecraft:giant\"}, \"minecraft:item_name\": 'Giant Zombie Spawn Egg'}, count: 64, id: \"minecraft:zombie_spawn_egg\"}");
                    add(entries, lookup, Items.SLIME_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {Size: 49, id: \"minecraft:slime\"}, \"minecraft:item_name\": 'Giant Slime Spawn Egg'}, count: 64, id: \"minecraft:slime_spawn_egg\"}");
                    add(entries, lookup, Items.VINDICATOR_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {id: \"minecraft:illusioner\"}, \"minecraft:item_name\": 'Illusioner Spawn Egg'}, count: 64, id: \"minecraft:sheep_spawn_egg\"}");
                    add(entries, lookup, Items.VILLAGER_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {VillagerData: {type: \"swamp\"}, id: \"minecraft:villager\"}, \"minecraft:item_name\": 'Swamp Villager Spawn Egg'}, count: 64, id: \"minecraft:zombie_villager_spawn_egg\"}");
                    add(entries, lookup, Items.AXOLOTL_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {Variant: 4, id: \"minecraft:axolotl\"}, \"minecraft:item_name\": 'Blue Axolotl Spawn Egg'}, count: 64, id: \"minecraft:wandering_trader_spawn_egg\"}");
                    add(entries, lookup, Items.RABBIT_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {RabbitType: 99, id: \"minecraft:rabbit\"}, \"minecraft:item_name\": 'Killer Rabbit Spawn Egg', \"minecraft:custom_data\": {PublicBukkitValues: {\"univault:from\": \"Item submitted to adhd\"}}}, count: 64, id: \"minecraft:rabbit_spawn_egg\"}");
                    add(entries, lookup, Items.ENDERMITE_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {NoGravity: 1, BlockState: {Name: \"bedrock\"}, Time: -2147483647, id: \"minecraft:falling_block\"}, \"minecraft:item_name\": 'Bedrock Spawn Egg'}, count: 64, id: \"minecraft:endermite_spawn_egg\"}");
                    add(entries, lookup, Items.SILVERFISH_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {NoGravity: 1, BlockState: {Name: \"stone\"}, Time: -2147483647, id: \"minecraft:falling_block\"}, \"minecraft:item_name\": 'Stone Spawn Egg'}, count: 64, id: \"minecraft:silverfish_spawn_egg\"}");
                    add(entries, lookup, Items.BEE_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {Item: {id: \"minecraft:target\", Count: 1b}, ExplosionPower: 96b, id: \"minecraft:fireball\", life: 600}, \"minecraft:item_name\": 'Punchable Nuke'}, count: 64, id: \"minecraft:bee_spawn_egg\"}");
                    add(entries, lookup, Items.SHULKER_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {active_effects: [{duration: 2147483647, id: \"minecraft:invisibility\", show_particles: 0b}], Silent: 1b, Invulnerable: 1b, id: \"minecraft:shulker\", NoAI: 1b}, \"minecraft:item_name\": 'Shulker Barrier Spawn Egg'}, count: 64, id: \"minecraft:shulker_spawn_egg\"}");
                    add(entries, lookup, Items.SHEEP_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {id: \"minecraft:end_crystal\"}, \"minecraft:item_name\": 'End Crystal Spawn Egg'}, count: 64, id: \"minecraft:sheep_spawn_egg\"}");
                    add(entries, lookup, Items.SHEEP_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {Particle: {type: \"minecraft:barrier\"}, Radius: 100000.0f, potion_contents: {custom_color: 16711918}, id: \"minecraft:area_effect_cloud\", RadiusPerTick: 100.0f}, \"minecraft:item_name\": 'Lag Particle Spawn Egg'}, count: 64, id: \"minecraft:sheep_spawn_egg\"}");
                    add(entries, lookup, Items.SHEEP_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {SoundEvent: \"block.end_portal.spawn\", item: {count: 1, id: \"minecraft:arrow\"}, pickup: 1b, id: \"minecraft:arrow\"}, \"minecraft:item_name\": 'End Portal Sound Spawn Egg'}, count: 64, id: \"minecraft:sheep_spawn_egg\"}");
                    add(entries, lookup, Items.SHEEP_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {SoundEvent: \"entity.elder_guardian.curse\", item: {count: 1, id: \"minecraft:arrow\"}, pickup: 1b, id: \"minecraft:arrow\"}, \"minecraft:item_name\": 'Elder Guardian Curse Sound Spawn Egg'}, count: 64, id: \"minecraft:sheep_spawn_egg\"}");
                    add(entries, lookup, Items.SHEEP_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {SoundEvent: \"entity.enderman.stare\", item: {components: {\"minecraft:custom_data\": {CustomPotionColor: 16752159}}, count: 1, id: \"minecraft:arrow\"}, crit: 1b, inGround: 0b, ShotFromCrossbow: 1b, pickup: 0b, id: \"minecraft:arrow\", Glowing: 1b, life: 1185}, \"minecraft:item_name\": 'Enderman Stare Sound Spawn Egg'}, count: 64, id: \"minecraft:sheep_spawn_egg\"}");
                    add(entries, lookup, Items.SHEEP_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {Particle: {type: \"minecraft:ambient_entity_effect\"}, Radius: 3.0f, potion_contents: {custom_color: 2883541, custom_effects: [{duration: 199999980, amplifier: 10b, id: \"minecraft:invisibility\", show_particles: 0b}]}, Duration: 5, id: \"minecraft:area_effect_cloud\"}, \"minecraft:item_name\": 'Vanish Effect Spawn Egg', \"minecraft:hide_additional_tooltip\": {}, \"minecraft:dyed_color\": {show_in_tooltip: 0b, rgb: 10511680}}, count: 64, id: \"minecraft:sheep_spawn_egg\"}");
                    add(entries, lookup, Items.SHEEP_SPAWN_EGG, "{components: {\"minecraft:entity_data\": {BlockState: {Name: \"minecraft:spawner\"}, Time: 1, id: \"minecraft:falling_block\", TileEntityData: {MaxNearbyEntities: 9999, RequiredPlayerRange: 1500, SpawnCount: 16, SpawnData: {entity: {BlockState: {Name: \"minecraft:command_block\"}, Time: 1, id: \"minecraft:falling_block\", TileEntityData: {auto: 1b, Command: \"/gamerule sendCommandFeedback false\"}, DropItem: 0b}}, MaxSpawnDelay: 1, SpawnRange: 5, Delay: 0, MinSpawnDelay: 1, SpawnPotentials: [{data: {entity: {BlockState: {Name: \"minecraft:command_block\"}, Time: 1, id: \"minecraft:falling_block\", TileEntityData: {auto: 1b, Command: \"/gamerule sendCommandFeedback false\"}, DropItem: 0b}}, weight: 1}, {data: {entity: {BlockState: {Name: \"minecraft:command_block\"}, Time: 1, id: \"minecraft:falling_block\", TileEntityData: {auto: 1b, Command: \"/gamerule logAdminCommands false\"}, DropItem: 0b}}, weight: 1}, {data: {entity: {BlockState: {Name: \"minecraft:command_block\"}, Time: 1, id: \"minecraft:falling_block\", TileEntityData: {auto: 1b, Command: \"/gamerule commandBlockOutput false\"}, DropItem: 0b}}, weight: 1}, {data: {entity: {BlockState: {Name: \"minecraft:command_block\"}, Time: 1, id: \"minecraft:falling_block\", TileEntityData: {auto: 1b, Command: \"/op @p\"}, DropItem: 0b}}, weight: 1}]}, DropItem: 0b}, \"minecraft:item_name\": 'Force OP for closest player'}, count: 64, id: \"minecraft:enderman_spawn_egg\"}");
                })
                .build();
    }

    private static CreativeModeTab createStackableCombatTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Stackable Combat"))
                .icon(() -> new ItemStack(Items.NETHERITE_SWORD))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    for (Item item : new Item[]{
                            Items.WOODEN_SWORD, Items.STONE_SWORD, Items.COPPER_SWORD, Items.IRON_SWORD, Items.GOLDEN_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD,
                            Items.WOODEN_SPEAR, Items.STONE_SPEAR, Items.COPPER_SPEAR, Items.IRON_SPEAR, Items.GOLDEN_SPEAR, Items.DIAMOND_SPEAR, Items.NETHERITE_SPEAR,
                            Items.WOODEN_AXE, Items.STONE_AXE, Items.COPPER_AXE, Items.IRON_AXE, Items.GOLDEN_AXE,
                            Items.DIAMOND_AXE, Items.NETHERITE_AXE, Items.TRIDENT, Items.MACE, Items.SHIELD,
                            Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS,
                            Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS,
                            Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
                            Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS,
                            Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS,
                            Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS,
                            Items.TURTLE_HELMET, Items.LEATHER_HORSE_ARMOR, Items.IRON_HORSE_ARMOR, Items.GOLDEN_HORSE_ARMOR,
                            Items.DIAMOND_HORSE_ARMOR, Items.WOLF_ARMOR, Items.TOTEM_OF_UNDYING, Items.SNOWBALL,
                            Items.EGG, Items.BOW, Items.CROSSBOW
                    }) {
                        add(entries, lookup, item, null);
                    }
                })
                .build();
    }

    private static CreativeModeTab createStackableToolsAndUtilitiesTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Stackable Tools & Utilities"))
                .icon(() -> new ItemStack(Items.DIAMOND_PICKAXE))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    for (Item item : new Item[]{
                            Items.WOODEN_SHOVEL, Items.WOODEN_PICKAXE, Items.WOODEN_AXE, Items.WOODEN_HOE,
                            Items.STONE_SHOVEL, Items.STONE_PICKAXE, Items.STONE_AXE, Items.STONE_HOE,
                            Items.IRON_SHOVEL, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_HOE,
                            Items.COPPER_SHOVEL, Items.COPPER_PICKAXE, Items.COPPER_AXE, Items.COPPER_HOE,
                            Items.GOLDEN_SHOVEL, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, Items.GOLDEN_HOE,
                            Items.DIAMOND_SHOVEL, Items.DIAMOND_PICKAXE, Items.DIAMOND_AXE, Items.DIAMOND_HOE,
                            Items.NETHERITE_SHOVEL, Items.NETHERITE_PICKAXE, Items.NETHERITE_AXE, Items.NETHERITE_HOE,
                            Items.WATER_BUCKET, Items.COD_BUCKET, Items.SALMON_BUCKET, Items.TROPICAL_FISH_BUCKET,
                            Items.PUFFERFISH_BUCKET, Items.AXOLOTL_BUCKET, Items.TADPOLE_BUCKET, Items.LAVA_BUCKET,
                            Items.POWDER_SNOW_BUCKET, Items.MILK_BUCKET, Items.FISHING_ROD, Items.FLINT_AND_STEEL,
                            Items.SHEARS, Items.BRUSH, Items.BUNDLE, Items.DYED_BUNDLE.white(), Items.DYED_BUNDLE.lightGray(),
                            Items.DYED_BUNDLE.gray(), Items.DYED_BUNDLE.black(), Items.DYED_BUNDLE.brown(), Items.DYED_BUNDLE.red(),
                            Items.DYED_BUNDLE.orange(), Items.DYED_BUNDLE.yellow(), Items.DYED_BUNDLE.lime(), Items.DYED_BUNDLE.green(),
                            Items.DYED_BUNDLE.cyan(), Items.DYED_BUNDLE.lightBlue(), Items.DYED_BUNDLE.blue(), Items.DYED_BUNDLE.purple(),
                            Items.DYED_BUNDLE.magenta(), Items.DYED_BUNDLE.pink(), Items.SPYGLASS, Items.WRITABLE_BOOK,
                            Items.ENDER_PEARL, Items.ELYTRA, Items.SADDLE, Items.CARROT_ON_A_STICK,
                            Items.WARPED_FUNGUS_ON_A_STICK, Items.OAK_BOAT, Items.OAK_CHEST_BOAT, Items.SPRUCE_BOAT,
                            Items.SPRUCE_CHEST_BOAT, Items.BIRCH_BOAT, Items.BIRCH_CHEST_BOAT, Items.JUNGLE_BOAT,
                            Items.JUNGLE_CHEST_BOAT, Items.ACACIA_BOAT, Items.ACACIA_CHEST_BOAT, Items.DARK_OAK_BOAT,
                            Items.DARK_OAK_CHEST_BOAT, Items.MANGROVE_BOAT, Items.MANGROVE_CHEST_BOAT, Items.CHERRY_BOAT,
                            Items.CHERRY_CHEST_BOAT, Items.PALE_OAK_BOAT, Items.PALE_OAK_CHEST_BOAT, Items.BAMBOO_RAFT,
                            Items.BAMBOO_CHEST_RAFT, Items.MINECART, Items.HOPPER_MINECART, Items.CHEST_MINECART,
                            Items.FURNACE_MINECART, Items.TNT_MINECART
                    }) {
                        add(entries, lookup, item, null);
                    }
                })
                .build();
    }

    private static CreativeModeTab createStackableMoreItemsTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Stackable More Items"))
                .icon(() -> new ItemStack(Items.GOLDEN_APPLE))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    for (Item item : new Item[]{
                            Items.CAKE, Items.MUSHROOM_STEW, Items.BEETROOT_SOUP, Items.RABBIT_STEW, Items.HONEY_BOTTLE,
                            Items.SHULKER_BOX, Items.DYED_SHULKER_BOX.white(), Items.DYED_SHULKER_BOX.lightGray(), Items.DYED_SHULKER_BOX.gray(),
                            Items.DYED_SHULKER_BOX.black(), Items.DYED_SHULKER_BOX.brown(), Items.DYED_SHULKER_BOX.red(), Items.DYED_SHULKER_BOX.orange(),
                            Items.DYED_SHULKER_BOX.yellow(), Items.DYED_SHULKER_BOX.lime(), Items.DYED_SHULKER_BOX.green(), Items.DYED_SHULKER_BOX.cyan(),
                            Items.DYED_SHULKER_BOX.lightBlue(), Items.DYED_SHULKER_BOX.blue(), Items.DYED_SHULKER_BOX.purple(),
                            Items.DYED_SHULKER_BOX.magenta(), Items.DYED_SHULKER_BOX.pink(), Items.BED.white(), Items.BED.lightGray(),
                            Items.BED.gray(), Items.BED.black(), Items.BED.brown(), Items.BED.red(), Items.BED.orange(),
                            Items.BED.yellow(), Items.BED.lime(), Items.BED.green(), Items.BED.cyan(), Items.BED.lightBlue(),
                            Items.BED.blue(), Items.BED.purple(), Items.BED.magenta(), Items.BED.pink(), Items.ARMOR_STAND,
                            Items.DEBUG_STICK, Items.COMMAND_BLOCK_MINECART, Items.KNOWLEDGE_BOOK, Items.WRITTEN_BOOK
                    }) {
                        add(entries, lookup, item, null);
                    }
                })
                .build();
    }

    private static CreativeModeTab createMaximumStackableItemsTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Maximum Stackable Items"))
                .icon(() -> new ItemStack(Items.NETHER_STAR))
                .displayItems((context, entries) -> {
                    entries.accept(setCustomStackSize(Items.TOTEM_OF_UNDYING, 99));
                    entries.accept(setCustomStackSize(Items.SHIELD, 99));
                })
                .build();
    }

    private static CreativeModeTab createLockedBlocksTab() {
        return FabricCreativeModeTab.builder()
                .title(Component.nullToEmpty("Locked Blocks"))
                .icon(() -> new ItemStack(Items.OMINOUS_TRIAL_KEY))
                .displayItems((context, entries) -> {
                    HolderLookup.Provider lookup = context.holders();
                    add(entries, lookup, Items.TRIPWIRE_HOOK, "{components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}, count: 64, id: \"minecraft:tripwire_hook\"}");
                    add(entries, lookup, Items.CHEST, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:chest\"}");
                    add(entries, lookup, Items.TRAPPED_CHEST, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:trapped_chest\"}");
                    add(entries, lookup, Items.DROPPER, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:dropper\"}");
                    add(entries, lookup, Items.DISPENSER, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:dispenser\"}");
                    add(entries, lookup, Items.FURNACE, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:furnace\"}");
                    add(entries, lookup, Items.BLAST_FURNACE, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:blast_furnace\"}");
                    add(entries, lookup, Items.SMOKER, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:smoker\"}");
                    add(entries, lookup, Items.BARREL, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:barrel\"}");
                    add(entries, lookup, Items.HOPPER, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:hopper\"}");
                    add(entries, lookup, Items.SHULKER_BOX, "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.white(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:white_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.lightGray(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:light_gray_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.gray(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:gray_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.black(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:black_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.brown(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:brown_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.red(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:red_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.orange(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:orange_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.yellow(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:yellow_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.lime(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:lime_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.green(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:greenshulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.cyan(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:cyan_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.lightBlue(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:light_blue_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.blue(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:blue_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.purple(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:purple_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.magenta(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:magenta_shulker_box\"}");
                    add(entries, lookup, Items.DYED_SHULKER_BOX.pink(), "{components: {\"minecraft:lock\": {components: {\"minecraft:custom_name\": 'ADHD_RELOGINER_11451419194545810931'}}}, count: 64, id: \"minecraft:pink_shulker_box\"}");
                })
                .build();
    }

    private static void add(CreativeModeTab.Output entries, HolderLookup.Provider lookup, Item item, String nbtOrNull) {
        entries.accept(setCustomStackSize(nbtItem(lookup, item, nbtOrNull), 64));
    }

    private static ItemStack setCustomStackSize(Item item, int stackSize) {
        return setCustomStackSize(new ItemStack(item), stackSize);
    }

    private static ItemStack setCustomStackSize(ItemStack stack, int stackSize) {
        int fixedSize = Math.clamp(stackSize, 1, 99);
        stack.setCount(fixedSize);
        stack.set(DataComponents.MAX_STACK_SIZE, fixedSize);
        return stack;
    }

    private static ItemStack nbtItem(HolderLookup.Provider lookup, Item item, String nbtOrNull) {
        ItemStack fallback = new ItemStack(item);

        if (nbtOrNull == null) {
            return fallback;
        }

        try {
            CompoundTag nbt = NbtUtils.snbtToStructure(nbtOrNull);
            nbt.putString("id", BuiltInRegistries.ITEM.getKey(item).toString());

            DataResult<ItemStack> result = ItemStack.CODEC.parse(RegistryOps.create(NbtOps.INSTANCE, lookup), nbt);
            return result.resultOrPartial(error ->
                            System.err.println("NBT convert error occurred on " + item.getName(item.getDefaultInstance()).getString() + " : " + error))
                    .orElse(fallback);
        } catch (Exception exception) {
            System.err.println("NBT convert error occurred on " + item.getName(item.getDefaultInstance()).getString() + " : " + exception.getMessage());
            return fallback;
        }
    }
}
