package dev.nephwolf.simplesort.core;

import java.util.regex.Pattern;

/**
 * Pure (Minecraft-free) classification of an item by its registry path (the part after "minecraft:")
 * and one component-derived flag. First matching rule wins. Deliberately not tag based so it can be
 * tested headlessly against the whole item registry.
 */
public final class Categorizer {
    private Categorizer() {}

    private static Pattern p(String re) { return Pattern.compile(re); }

    private static final String WOODS = "(?:oak|spruce|birch|jungle|acacia|dark_oak|mangrove|cherry|pale_oak|poplar|crimson|warped|bamboo)";
    private static final String COLORS = "(?:white|orange|magenta|light_blue|yellow|lime|pink|gray|light_gray|cyan|purple|blue|brown|green|red|black)";

    private static final Pattern SPAWN = p("_spawn_egg$");
    private static final Pattern MISC_FIRST = p("banner_pattern$|smithing_template$|pottery_sherd$|^music_disc_|_map$|^spawner$|_command_block$|^command_block$");
    private static final Pattern BUCKET = p("^(?:\\w+_)?bucket$");
    private static final Pattern SHULKER = p("^(?:\\w+_)?shulker_box$");
    private static final Pattern COMBAT = p("^(?:bow|crossbow|shield|trident|mace|arrow|spectral_arrow|tipped_arrow|elytra|totem_of_undying|wind_charge|"
            + "\\w+_(?:sword|spear|helmet|chestplate|leggings|boots|horse_armor|nautilus_armor)|wolf_armor)$");
    private static final Pattern FOOD_PATH = p("(?:^|_)cake$|^(?:milk_bucket|sugar|egg|blue_egg|brown_egg)$");
    private static final Pattern TOOLS = p("^(?:\\w+_(?:pickaxe|axe|shovel|hoe|bucket)|bucket|shears|fishing_rod|flint_and_steel|brush|spyglass|compass|recovery_compass|clock|lead|name_tag|saddle|"
            + "carrot_on_a_stick|warped_fungus_on_a_stick|map|filled_map)$");
    private static final Pattern BREWING = p("^(?:potion|splash_potion|lingering_potion|ominous_bottle|brewing_stand|cauldron|glass_bottle|dragon_breath|nether_wart|blaze_powder|"
            + "fermented_spider_eye|magma_cream|glistering_melon_slice|experience_bottle)$");
    private static final Pattern MOB = p("^(?:rotten_flesh|bone|string|spider_eye|gunpowder|ender_pearl|ender_eye|blaze_rod|slime_ball|feather|leather|rabbit_hide|rabbit_foot|ghast_tear|"
            + "phantom_membrane|ink_sac|glow_ink_sac|prismarine_shard|prismarine_crystals|nautilus_shell|shulker_shell|scute|armadillo_scute|turtle_scute|nether_star|breeze_rod|heavy_core|"
            + "trial_key|ominous_trial_key|echo_shard|honeycomb|honeycomb_block|bone_block|sniffer_egg|turtle_egg|frogspawn|ghast_tear|fire_charge|goat_horn|dragon_egg|"
            + "\\w+_skull|\\w+_head)$");
    private static final Pattern WOOD = p("^(?:stripped_)?" + WOODS + "_(?:log|wood|planks|stairs|slab|fence|fence_gate|door|trapdoor|button|pressure_plate|sign|hanging_sign|boat|chest_boat|raft|chest_raft|stem|hyphae|block|mosaic|mosaic_stairs|mosaic_slab|shelf)$"
            + "|^(?:stick|bamboo|bowl|petrified_oak_slab)$");
    private static final Pattern EARTH = p("^(?:dirt|grass_block|podzol|mycelium|coarse_dirt|rooted_dirt|dirt_path|farmland|mud|packed_mud|clay|clay_ball|sand|red_sand|suspicious_sand|suspicious_gravel|gravel|"
            + "soul_sand|soul_soil|snow|snow_block|snowball|ice|packed_ice|blue_ice|crimson_nylium|warped_nylium|(?:pale_)?moss_block|(?:pale_)?moss_carpet|mud_bricks|mud_brick_(?:slab|stairs|wall)|"
            + "muddy_mangrove_roots|mangrove_roots|ice_ball|brittle_ice)$");
    private static final Pattern COLORED = p("^" + COLORS + "_(?:wool|carpet|terracotta|glazed_terracotta|concrete|concrete_powder|stained_glass|stained_glass_pane|banner|bed|candle|dye|harness|cushion)(?:_stairs|_slab)?$|^\\w+_bed$"
            + "|^(?:terracotta|glass|glass_pane|tinted_glass|candle|\\w+_dye)$");
    private static final Pattern FUNCTIONAL = p("^(?:crafting_table|furnace|blast_furnace|smoker|chest|ender_chest|copper_chest|\\w+_copper_chest|barrel|anvil|chipped_anvil|damaged_anvil|enchanting_table|"
            + "grindstone|stonecutter|loom|cartography_table|fletching_table|smithing_table|lectern|bookshelf|chiseled_bookshelf|composter|beacon|conduit|respawn_anchor|lodestone|"
            + "(?!redstone_)(?:\\w+_)?torch|(?:\\w+_)?lantern|campfire|soul_campfire|ladder|scaffolding|item_frame|glow_item_frame|painting|armor_stand|flower_pot|decorated_pot|"
            + "end_rod|sea_lantern|glowstone|jack_o_lantern|bell|cobweb|end_portal_frame|beehive|bee_nest|bundle|\\w+_bundle)$");
    private static final Pattern REDSTONE = p("^(?:redstone|redstone_torch|redstone_lamp|redstone_block|repeater|comparator|piston|sticky_piston|observer|hopper|dropper|dispenser|crafter|lever|tripwire_hook|tnt|target|"
            + "daylight_detector|(?:\\w+_)?lightning_rod|sculk_sensor|calibrated_sculk_sensor|note_block|jukebox|slime_block|honey_block|trapped_chest|copper_bulb|\\w+_copper_bulb|"
            + "rail|powered_rail|detector_rail|activator_rail|\\w+_minecart|minecart|stone_button|polished_blackstone_button|stone_pressure_plate|polished_blackstone_pressure_plate|"
            + "heavy_weighted_pressure_plate|light_weighted_pressure_plate|tripwire)$");
    private static final Pattern ORES = p("_ore$|^raw_\\w+$|_ingot$|_nugget$|^(?:coal|charcoal|diamond|emerald|lapis_lazuli|quartz|amethyst_shard|netherite_scrap|ancient_debris|glowstone_dust|flint|brick|nether_brick|resin_brick|resin_clump|"
            + "(?:coal|iron|gold|diamond|emerald|lapis|netherite)_block|iron_bars|chain|iron_chain|iron_door|iron_trapdoor|copper_bars|\\w+_chain|\\w+_bars)$"
            + "|copper|amethyst");
    private static final Pattern PLANTS = p("sapling|leaves|propagule|petals|blossom|flower|orchid|tulip|vine|kelp|seagrass|lily|fern|grass$|bush|azalea|dripleaf|roots|lichen|mushroom|fungus|sprouts|"
            + "wart_block|shroomlight|coral|seeds|pumpkin|melon|hay_block|cactus|sugar_cane|wheat|bone_meal|cocoa|pitcher|allium|poppy|dandelion|cornflower|peony|lilac|rose|leaf_litter|"
            + "shrub|sea_pickle|sponge|chorus|hanging_moss|azure_bluet|oxeye|torchflower|dead_bush|wildflowers|nether_sprouts");
    private static final Pattern STONE = p("stone|cobble|deepslate|tuff|granite|diorite|andesite|calcite|dripstone|basalt|blackstone|netherrack|brick|sandstone|prismarine|purpur|quartz|obsidian|bedrock|"
            + "sulfur|cinnabar|soulshale|smooth_|polished_|chiseled_|magma_block|infested_|resin|^(?:gilded_blackstone)$|_wall$");

    /** @param food has the vanilla FOOD component; @param bundle has the bundle contents component. */
    public static Category classify(String path, boolean food, boolean bundle) {
        if (SPAWN.matcher(path).find()) return Category.SPAWN_EGGS;
        if (MISC_FIRST.matcher(path).find()) return Category.MISC;
        if (bundle || SHULKER.matcher(path).matches()) return Category.FUNCTIONAL;
        if (COMBAT.matcher(path).matches()) return Category.COMBAT;
        if (BUCKET.matcher(path).matches() && !path.equals("milk_bucket")) return Category.TOOLS;
        if (food || FOOD_PATH.matcher(path).find()) return Category.FOOD;
        if (TOOLS.matcher(path).matches()) return Category.TOOLS;
        if (BREWING.matcher(path).matches()) return Category.BREWING;
        if (MOB.matcher(path).matches()) return Category.MOB_DROPS;
        if (WOOD.matcher(path).matches()) return Category.WOOD;
        if (EARTH.matcher(path).matches()) return Category.EARTH;
        if (COLORED.matcher(path).matches()) return Category.COLORED;
        if (FUNCTIONAL.matcher(path).matches()) return Category.FUNCTIONAL;
        if (REDSTONE.matcher(path).matches()) return Category.REDSTONE;
        if (ORES.matcher(path).find()) return Category.ORES;
        if (PLANTS.matcher(path).find()) return Category.PLANTS;
        if (STONE.matcher(path).find()) return Category.STONE;
        return Category.MISC;
    }
}
