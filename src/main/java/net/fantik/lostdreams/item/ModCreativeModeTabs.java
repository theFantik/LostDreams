package net.fantik.lostdreams.item;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LostDreams.MOD_ID);

    public static final Supplier<CreativeModeTab> DREAM_ITEMS_TAB = CREATIVE_MODE_TAB.register("dream_items_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.PILLOW.get()))
                    .title(Component.translatable("creativetab.lostdreams.dream_items"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.PILLOW);
                        output.accept(ModItems.NULL_PILLOW);
                        output.accept(ModItems.STRANGE_PILLOW);
                        output.accept(ModItems.BOUND_THREAD);
                        output.accept(ModItems.NULL_BOUND_THREAD);
                        output.accept(ModItems.STRANGE_BOUND_THREAD);
                        output.accept(ModItems.BLUE_CLAW_SWORD);
                        output.accept(ModItems.NULL_BOAT);
                        output.accept(ModItems.NULL_CHEST_BOAT);
                        output.accept(ModItems.RETROWAVE_PALM_BOAT);
                        output.accept(ModItems.RETROWAVE_PALM_CHEST_BOAT);

                        output.accept(ModItems.DUSKWILLOW_BOAT);
                        output.accept(ModItems.DUSKWILLOW_CHEST_BOAT);
                        output.accept(ModItems.DREAM_CATCHER);
                        output.accept(ModItems.LUCID_CATCHER);
                        output.accept(ModItems.DREAM_MYTHOLOGY);
                        output.accept(ModItems.ACTIVATED_COAL);
                        output.accept(ModItems.STRANGE_STAFF);
                        output.accept(ModItems.KINGS_HEART);
                        output.accept(ModItems.FIRE_VORTEX);
                        output.accept(ModItems.CHESS_FUSION_EYE);
                        output.accept(ModItems.SUMMONING_GRIMOIRE);
                        output.accept(ModItems.NULL_BERRY);
                        output.accept(ModItems.NULL_SEED);
                        output.accept(ModItems.ZIRCON);
                        output.accept(ModItems.ZIRCON_FERTILIZER);
                    }).build());

    public static final Supplier<CreativeModeTab> DREAM_BLOCK_TAB = CREATIVE_MODE_TAB.register("dream_blocks_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModBlocks.FEATHER_BLOCK))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "dream_items_tab"))
                    .title(Component.translatable("creativetab.lostdreams.dream_blocks"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModBlocks.LUCID_ALTAR);
                        output.accept(ModBlocks.EMBER_RUNE);
                        output.accept(ModBlocks.FEATHER_BLOCK);
                        output.accept(ModBlocks.NULL_GROUND);
                        output.accept(ModBlocks.NULL_BLOSSOM);
                        output.accept(ModBlocks.NULL_GRASS);
                        output.accept(ModBlocks.NULL_BERRY_BUSH);
                        output.accept(ModBlocks.NULL_BRICKS);
                        output.accept(ModBlocks.NULL_CRACKED_BRICKS);
                        output.accept(ModBlocks.NULL_STONE);
                        output.accept(ModBlocks.ZIRCON_ORE);
                        output.accept(ModBlocks.ZIRCON_CAMPFIRE);
                        output.accept(ModItems.ZIRCON_TORCH_ITEM);
                        output.accept(ModBlocks.NULL_STONE_SLAB);
                        output.accept(ModBlocks.NULL_STONE_STAIRS);
                        output.accept(ModBlocks.NULL_DOOR);
                        output.accept(ModBlocks.NULL_BUTTON);
                        output.accept(ModBlocks.NULL_FENCE);
                        output.accept(ModBlocks.NULL_SLAB);
                        output.accept(ModBlocks.NULL_PLANKS);
                        output.accept(ModBlocks.NULL_WOOD);
                        output.accept(ModBlocks.NULL_STAIRS);
                        output.accept(ModBlocks.NULL_TRAPDOOR);
                        output.accept(ModBlocks.NULL_PRESSURE_PLATE);
                        output.accept(ModBlocks.NULL_FENCE_GATE);
                        output.accept(ModBlocks.NULL_SIGN);
                        output.accept(ModBlocks.NULL_HANGING_SIGN);
                        output.accept(ModBlocks.STRIPPED_NULL_LOG);
                        output.accept(ModBlocks.NULL_LOG);
                        output.accept(ModBlocks.STRIPPED_NULL_WOOD);
                        output.accept(ModBlocks.PINK_KNOWLEDGE_BLOCK);
                        output.accept(ModBlocks.BLUE_KNOWLEDGE_BLOCK);
                        output.accept(ModBlocks.GREEN_KNOWLEDGE_BLOCK);
                        output.accept(ModBlocks.RETROWAVE_PALM_SIGN);
                        output.accept(ModBlocks.DUSKWILLOW_SIGN);
                        output.accept(ModBlocks.RETROWAVE_PALM_HANGING_SIGN);
                        output.accept(ModBlocks.DUSKWILLOW_HANGING_SIGN);
                        output.accept(ModBlocks.RETROWAVE_PALM_LOG);
                        output.accept(ModBlocks.RETROWAVE_PALM_WOOD);
                        output.accept(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG);
                        output.accept(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD);
                        output.accept(ModBlocks.RETROWAVE_PALM_LEAVES);
                        output.accept(ModBlocks.RETROWAVE_PALM_SAPLING);
                        output.accept(ModBlocks.RETROWAVE_PALM_PLANKS);
                        output.accept(ModBlocks.RETROWAVE_PALM_STAIRS);
                        output.accept(ModBlocks.RETROWAVE_PALM_SLAB);
                        output.accept(ModBlocks.RETROWAVE_PALM_FENCE);
                        output.accept(ModBlocks.RETROWAVE_PALM_FENCE_GATE);
                        output.accept(ModBlocks.RETROWAVE_PALM_DOOR);
                        output.accept(ModBlocks.RETROWAVE_PALM_TRAPDOOR);
                        output.accept(ModBlocks.RETROWAVE_PALM_BUTTON);
                        output.accept(ModBlocks.RETROWAVE_PALM_PRESSURE_PLATE);

                        output.accept(ModBlocks.DUSKWILLOW_LOG);
                        output.accept(ModBlocks.DUSKWILLOW_WOOD);
                        output.accept(ModBlocks.STRIPPED_DUSKWILLOW_LOG);
                        output.accept(ModBlocks.STRIPPED_DUSKWILLOW_WOOD);
                        output.accept(ModBlocks.DUSKWILLOW_LEAVES);
                        output.accept(ModBlocks.DUSKWILLOW_SAPLING);
                        output.accept(ModBlocks.DUSKWILLOW_PLANKS);
                        output.accept(ModBlocks.DUSKWILLOW_STAIRS);
                        output.accept(ModBlocks.DUSKWILLOW_SLAB);
                        output.accept(ModBlocks.DUSKWILLOW_FENCE);
                        output.accept(ModBlocks.DUSKWILLOW_FENCE_GATE);
                        output.accept(ModBlocks.DUSKWILLOW_DOOR);
                        output.accept(ModBlocks.DUSKWILLOW_TRAPDOOR);
                        output.accept(ModBlocks.DUSKWILLOW_BUTTON);
                        output.accept(ModBlocks.DUSKWILLOW_PRESSURE_PLATE);
                        addStoneFamily(output, ModBlocks.SURREAL_BLUE_ROCK_FAMILY);
                        addStoneFamily(output, ModBlocks.SURREAL_RED_ROCK_FAMILY);
                        addStoneFamily(output, ModBlocks.SURREAL_YELLOW_ROCK_FAMILY);
                        addStoneFamily(output, ModBlocks.SURREAL_GREEN_ROCK_FAMILY);
                        addStoneFamily(output, ModBlocks.SURREAL_LIGHTBLUE_ROCK_FAMILY);
                        addStoneFamily(output, ModBlocks.SURREAL_PURPLE_ROCK_FAMILY);
                        output.accept(ModBlocks.SURREAL_GLOWCRYSTAL);
                        output.accept(ModBlocks.SURREAL_BLUE_RANDOMITE_ORE);
                        output.accept(ModBlocks.SURREAL_LIGHTBLUE_RANDOMITE_ORE);
                        output.accept(ModBlocks.SURREAL_RED_RANDOMITE_ORE);
                        output.accept(ModBlocks.SURREAL_YELLOW_RANDOMITE_ORE);
                        output.accept(ModBlocks.SURREAL_GREEN_RANDOMITE_ORE);
                        output.accept(ModBlocks.SURREAL_PURPLE_RANDOMITE_ORE);
                        output.accept(ModBlocks.CHESS_WHITE_PART);
                        output.accept(ModBlocks.CHESS_LIGHTGRAY_PART);
                        output.accept(ModBlocks.CHESS_GRAY_PART);
                        output.accept(ModBlocks.CHESS_BLACK_PART);
                        output.accept(ModBlocks.CHESS_GRAY_FENCE);
                        output.accept(ModItems.STURDY_TORCH_ITEM);
                        output.accept(ModBlocks.NULL_ZONE_PORTAL);
                        output.accept(ModBlocks.ASTEROID_PORTAL);
                        output.accept(ModBlocks.SKYBLOCK_PORTAL);
                        output.accept(ModBlocks.GIGA_APARTMENTS_PORTAL);
                        output.accept(ModBlocks.RETROWAVE_GROUND);
                        addStoneFamily(output, ModBlocks.RETROWAVE_STONE_FAMILY);
                        output.accept(ModBlocks.RETROWAVE_NODE);
                        output.accept(ModBlocks.RETROWAVE_PORTAL);
                        output.accept(ModBlocks.CHESS_PORTAL);
                        output.accept(ModBlocks.DUSTY_STONE);
                        output.accept(ModBlocks.DUSTY_STONE_BRICKS);
                        output.accept(ModBlocks.DUSTY_WINDOW);
                        output.accept(ModBlocks.DUST);
                        output.accept(ModBlocks.TEST_PORTAL);
                        output.accept(ModBlocks.DREAM_GENERATOR);
                        output.accept(ModBlocks.DREAM_ADVANCED_GENERATOR);
                        output.accept(ModBlocks.DREAM_ELITE_GENERATOR);
                    }).build());

    public static final Supplier<CreativeModeTab> DREAM_MOBS_TAB = CREATIVE_MODE_TAB.register("dream_mobs_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.BUG_ANTENNA.get()))
                    .withTabsBefore(ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "dream_blocks_tab"))
                    .title(Component.translatable("creativetab.lostdreams.dream_mobs"))
                    .displayItems((itemDisplayParameters, output) -> {
                        output.accept(ModItems.BUG_ANTENNA);
                        output.accept(ModItems.SLEEP_PARALYSIS_BLOOD);
                        output.accept(ModItems.NULL_SLEEP_PARALYSIS_BLOOD);
                        output.accept(ModItems.STRANGE_SLEEP_PARALYSIS_BLOOD);
                        output.accept(ModItems.BLUE_CLAW);
                        output.accept(ModItems.NULL_BUG_SPAWN_EGG);
                        output.accept(ModItems.LUCID_ESSENCE);
                        output.accept(ModItems.LUCID_WASTE_SPAWN_EGG);
                        output.accept(ModItems.LUCID_STALKER_SPAWN_EGG);
                        ModItems.CHESS_EGGS.forEach(output::accept);
                        output.accept(ModItems.FUSED_CHESS_KING_SPAWN_EGG);
                        output.accept(ModItems.DUSTY_SPIDER_SPAWN_EGG);
                        output.accept(ModItems.DUSTY_ZOMBIE_SPAWN_EGG);
                        output.accept(ModItems.DUSTY_SKELETON_SPAWN_EGG);
                        output.accept(ModItems.SLEEP_PARALYSIS_SPAWN_EGG);
                        output.accept(ModItems.NULL_SLEEP_PARALYSIS_SPAWN_EGG);
                        output.accept(ModItems.STRANGE_SLEEP_PARALYSIS_SPAWN_EGG);
                        output.accept(ModItems.METEOR_SPAWN_EGG);
                        output.accept(ModItems.METEOR_WATCHER_SPAWN_EGG);
                        output.accept(ModItems.METEOR_CORE);
                        output.accept(ModItems.METEOR_MOUNT_ITEM);
                        output.accept(ModItems.STRANGE_ESSENCE);
                        output.accept(ModItems.NIGHTMARE_ESSENCE);
                    }).build());


    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }

    private static void addStoneFamily(CreativeModeTab.Output output, ModBlocks.StoneFamily family) {
        output.accept(family.stone());
        output.accept(family.slab());
        output.accept(family.stairs());
        output.accept(family.bricks());
        output.accept(family.brickSlab());
        output.accept(family.brickStairs());
    }
}
