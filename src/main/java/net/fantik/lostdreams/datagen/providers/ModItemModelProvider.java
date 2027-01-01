package net.fantik.lostdreams.datagen.providers;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, LostDreams.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        for (var family : ModBlocks.STONE_FAMILIES) {
            blockItem(family.bricks());
            blockItem(family.stairs());
            blockItem(family.slab());
            blockItem(family.brickStairs());
            blockItem(family.brickSlab());
        }

        // Простые предметы (item/generated)
        basicItem(ModItems.STRANGE_PILLOW.get());
        ModItems.CHESS_EGGS.forEach(egg -> basicItem(egg.get()));
        basicItem(ModItems.NULL_BOAT.get());
        basicItem(ModItems.NULL_CHEST_BOAT.get());
        basicItem(ModItems.RETROWAVE_PALM_BOAT.get());
        basicItem(ModItems.RETROWAVE_PALM_CHEST_BOAT.get());
        blockItem(ModBlocks.RETROWAVE_PALM_LOG);
        blockItem(ModBlocks.RETROWAVE_PALM_WOOD);
        blockItem(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG);
        blockItem(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD);
        blockItem(ModBlocks.RETROWAVE_PALM_PLANKS);
        blockItem(ModBlocks.RETROWAVE_PALM_LEAVES);
        blockItem(ModBlocks.RETROWAVE_PALM_STAIRS);
        blockItem(ModBlocks.RETROWAVE_PALM_FENCE_GATE);
        withExistingParent("retrowave_palm_trapdoor", modLoc("block/retrowave_palm_trapdoor_bottom"));
        blockItem(ModBlocks.RETROWAVE_PALM_PRESSURE_PLATE);
        withExistingParent("retrowave_palm_sapling", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/retrowave_palm_sapling"));
        withExistingParent("retrowave_palm_door", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/retrowave_palm_door"));
        withExistingParent("retrowave_palm_fence", mcLoc("block/fence_inventory"))
                .texture("texture", modLoc("block/retrowave_palm_planks"));
        withExistingParent("retrowave_palm_button", mcLoc("block/button_inventory"))
                .texture("texture", modLoc("block/retrowave_palm_planks"));
        withExistingParent("retrowave_palm_slab",
                modLoc("block/retrowave_palm_slab"));
        basicItem(ModItems.RETROWAVE_PALM_SIGN_ITEM.get());
        basicItem(ModItems.DUSKWILLOW_SIGN_ITEM.get());
        basicItem(ModItems.RETROWAVE_PALM_HANGING_SIGN_ITEM.get());
        basicItem(ModItems.DUSKWILLOW_HANGING_SIGN_ITEM.get());

        basicItem(ModItems.DUSKWILLOW_BOAT.get());
        basicItem(ModItems.DUSKWILLOW_CHEST_BOAT.get());
        basicItem(ModItems.BOUND_THREAD.get());
        basicItem(ModItems.NULL_BOUND_THREAD.get());
        basicItem(ModItems.STRANGE_BOUND_THREAD.get());
        basicItem(ModItems.STRANGE_SLEEP_PARALYSIS_BLOOD.get());
        basicItem(ModItems.STRANGE_SLEEP_PARALYSIS_SPAWN_EGG.get());
        basicItem(ModItems.BLUE_CLAW.get());
        withExistingParent("blue_claw_sword", mcLoc("item/handheld")).texture("layer0", modLoc("item/blue_claw_sword"));
        withExistingParent("sturdy_torch", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/sturdy_torch"));
        withExistingParent("chess_gray_fence", mcLoc("block/fence_inventory"))
                .texture("texture", modLoc("block/chess_gray_part"));
        basicItem(ModItems.PILLOW.get());
        basicItem(ModItems.NULL_PILLOW.get());
        basicItem(ModItems.BUG_ANTENNA.get());
        basicItem(ModItems.SLEEP_PARALYSIS_BLOOD.get());
        basicItem(ModItems.NULL_SLEEP_PARALYSIS_BLOOD.get());
        basicItem(ModItems.DREAM_MYTHOLOGY.get());
        basicItem(ModItems.ACTIVATED_COAL.get());
        basicItem(ModItems.KINGS_HEART.get());
        withExistingParent("strange_staff", mcLoc("item/handheld")).texture("layer0", modLoc("item/strange_staff"));
        basicItem(ModItems.LUCID_ESSENCE.get());
        basicItem(ModItems.DREAM_CATCHER.get());
        basicItem(ModItems.LUCID_CATCHER.get());
        for (var portal : java.util.List.of(ModBlocks.NULL_ZONE_PORTAL, ModBlocks.ASTEROID_PORTAL,
                ModBlocks.SKYBLOCK_PORTAL, ModBlocks.GIGA_APARTMENTS_PORTAL, ModBlocks.CHESS_PORTAL, ModBlocks.RETROWAVE_PORTAL)) {
            String name = portal.getId().getPath();
            withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("block/" + name));
        }
        blockItem(ModBlocks.RETROWAVE_GROUND);
        blockItem(ModBlocks.RETROWAVE_STONE);
        // The node occupies only 6 x 3 x 6 pixels at the base of its block.
        var node = withExistingParent("retrowave_node", modLoc("block/retrowave_node"))
                .guiLight(BlockModel.GuiLight.FRONT).transforms();
        node.transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(0, 8.45f, 0).scale(1.5f);
        node.transform(ItemDisplayContext.GROUND).translation(0, 5, 0).scale(0.72f);
        node.transform(ItemDisplayContext.FIXED).rotation(0, 180, 0).translation(0, 8.45f, 0).scale(1.3f);
        node.transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 45, 0).translation(0, 4.55f, 0).scale(0.7f);
        node.transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0).translation(0, 3.5f, 4).scale(0.65f);
        blockItem(ModBlocks.DUSTY_STONE);
        blockItem(ModBlocks.DUSTY_STONE_BRICKS);
        withExistingParent("dusty_window", mcLoc("item/generated")).texture("layer0", modLoc("block/dusty_window"));
        basicItem(ModBlocks.DUST.get().asItem());
        basicItem(ModItems.NULL_BERRY.get());
        basicItem(ModItems.NULL_SEED.get());
        basicItem(ModItems.ZIRCON.get());
        basicItem(ModItems.ZIRCON_FERTILIZER.get());
        basicItem(ModItems.NULL_BUG_SPAWN_EGG.get());
        basicItem(ModItems.LUCID_WASTE_SPAWN_EGG.get());
        basicItem(ModItems.LUCID_STALKER_SPAWN_EGG.get());
        withExistingParent("dusty_spider_spawn_egg", mcLoc("item/template_spawn_egg"));
        withExistingParent("dusty_zombie_spawn_egg", mcLoc("item/template_spawn_egg"));
        withExistingParent("dusty_skeleton_spawn_egg", mcLoc("item/template_spawn_egg"));
        basicItem(ModItems.SLEEP_PARALYSIS_SPAWN_EGG.get());
        basicItem(ModItems.NULL_SLEEP_PARALYSIS_SPAWN_EGG.get());
        basicItem(ModItems.METEOR_SPAWN_EGG.get());
        basicItem(ModItems.METEOR_WATCHER_SPAWN_EGG.get());
        basicItem(ModItems.STRANGE_ESSENCE.get());
        basicItem(ModItems.NIGHTMARE_ESSENCE.get());
        basicItem(ModItems.METEOR_CORE.get());


        withExistingParent("zircon_torch",mcLoc("item/generated")).texture("layer0", modLoc("block/zircon_torch"));

        withExistingParent("meteor_mount_item", modLoc("item/meteor_mount"));





        // Блоки — наследуют от блочной модели
        blockItem(ModBlocks.DUSKWILLOW_LOG);
        blockItem(ModBlocks.NULL_LOG);
        blockItem(ModBlocks.DUSKWILLOW_WOOD);
        blockItem(ModBlocks.NULL_WOOD);
        blockItem(ModBlocks.STRIPPED_DUSKWILLOW_LOG);
        blockItem(ModBlocks.STRIPPED_NULL_LOG);
        blockItem(ModBlocks.STRIPPED_DUSKWILLOW_WOOD);
        blockItem(ModBlocks.STRIPPED_NULL_WOOD);
        blockItem(ModBlocks.DUSKWILLOW_PLANKS);
        blockItem(ModBlocks.NULL_PLANKS);
        blockItem(ModBlocks.DUSKWILLOW_LEAVES);
        blockItem(ModBlocks.DUSKWILLOW_STAIRS);
        blockItem(ModBlocks.NULL_STAIRS);
        blockItem(ModBlocks.NULL_STONE_STAIRS);
        blockItem(ModBlocks.DUSKWILLOW_FENCE_GATE);
        blockItem(ModBlocks.NULL_FENCE_GATE);
        withExistingParent("duskwillow_trapdoor", modLoc("block/duskwillow_trapdoor_bottom"));
        withExistingParent("null_trapdoor", modLoc("block/null_trapdoor_bottom"));
        blockItem(ModBlocks.DUSKWILLOW_PRESSURE_PLATE);
        blockItem(ModBlocks.NULL_PRESSURE_PLATE);
        blockItem(ModBlocks.ZIRCON_ORE);


        // Саженец — item/generated
        withExistingParent("duskwillow_sapling", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/duskwillow_sapling"));

        withExistingParent("null_blossom",mcLoc("item/generated")).texture("layer0", modLoc("block/null_blossom"));
        withExistingParent("null_grass",mcLoc("item/generated")).texture("layer0", modLoc("block/null_grass"));
        withExistingParent("null_berry_bush",mcLoc("item/generated")).texture("layer0", modLoc("block/null_berry_bush_stage3"));

        // Дверь — item/generated с нижней текстурой
        withExistingParent("duskwillow_door", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/duskwillow_door"));
        withExistingParent("null_door", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/null_door_item"));

        // Забор — inventory модель
        withExistingParent("duskwillow_fence", mcLoc("block/fence_inventory"))
                .texture("texture", modLoc("block/duskwillow_planks"));
        withExistingParent("null_fence", mcLoc("block/fence_inventory"))
                .texture("texture", modLoc("block/null_planks"));

        // Кнопка — inventory модель
        withExistingParent("duskwillow_button", mcLoc("block/button_inventory"))
                .texture("texture", modLoc("block/duskwillow_planks"));
        withExistingParent("null_button", mcLoc("block/button_inventory"))
                .texture("texture", modLoc("block/null_planks"));


        // Плита
        withExistingParent("duskwillow_slab",
                modLoc("block/duskwillow_slab"));
        withExistingParent("null_slab",
                modLoc("block/null_slab"));
        withExistingParent("null_stone_slab",
                modLoc("block/null_stone_slab"));



        // Простые блоки
        blockItem(ModBlocks.NULL_STONE);

        blockItem(ModBlocks.SURREAL_BLUE_ROCK);
        blockItem(ModBlocks.SURREAL_RED_ROCK);
        blockItem(ModBlocks.SURREAL_GREEN_ROCK);
        blockItem(ModBlocks.SURREAL_LIGHTBLUE_ROCK);
        blockItem(ModBlocks.SURREAL_PURPLE_ROCK);
        blockItem(ModBlocks.SURREAL_YELLOW_ROCK);
        blockItem(ModBlocks.SURREAL_GLOWCRYSTAL);
        blockItem(ModBlocks.SURREAL_BLUE_RANDOMITE_ORE);
        blockItem(ModBlocks.SURREAL_LIGHTBLUE_RANDOMITE_ORE);
        blockItem(ModBlocks.SURREAL_GREEN_RANDOMITE_ORE);
        blockItem(ModBlocks.SURREAL_PURPLE_RANDOMITE_ORE);
        blockItem(ModBlocks.SURREAL_RED_RANDOMITE_ORE);
        blockItem(ModBlocks.SURREAL_YELLOW_RANDOMITE_ORE);
        blockItem(ModBlocks.NULL_BRICKS);
        blockItem(ModBlocks.NULL_CRACKED_BRICKS);
        blockItem(ModBlocks.NULL_GROUND);
        blockItem(ModBlocks.LUCID_ALTAR);
        blockItem(ModBlocks.EMBER_RUNE);
        basicItem(ModItems.FIRE_VORTEX.get());
        basicItem(ModItems.CHESS_FUSION_EYE.get());
        basicItem(ModItems.SUMMONING_GRIMOIRE.get());
        basicItem(ModItems.FUSED_CHESS_KING_SPAWN_EGG.get());
        blockItem(ModBlocks.FEATHER_BLOCK);
        blockItem(ModBlocks.PINK_KNOWLEDGE_BLOCK);
        blockItem(ModBlocks.BLUE_KNOWLEDGE_BLOCK);
        blockItem(ModBlocks.GREEN_KNOWLEDGE_BLOCK);
        blockItem(ModBlocks.CHESS_BLACK_PART);
        blockItem(ModBlocks.CHESS_GRAY_PART);
        blockItem(ModBlocks.CHESS_LIGHTGRAY_PART);
        blockItem(ModBlocks.CHESS_WHITE_PART);
        blockItem(ModBlocks.DREAM_GENERATOR);
        blockItem(ModBlocks.DREAM_ADVANCED_GENERATOR);
        blockItem(ModBlocks.DREAM_ELITE_GENERATOR);
    }

    private <T extends Block> void blockItem(net.neoforged.neoforge.registries.DeferredBlock<T> block) {
        withExistingParent(block.getId().getPath(), modLoc("block/" + block.getId().getPath()));
    }
}
