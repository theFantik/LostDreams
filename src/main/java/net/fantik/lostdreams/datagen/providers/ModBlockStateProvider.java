package net.fantik.lostdreams.datagen.providers;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.block.PortalBlock;
import net.fantik.lostdreams.block.custom.NullBerryBushBlock;
import net.fantik.lostdreams.block.custom.NullCropBlock;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, LostDreams.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (var family : ModBlocks.STONE_FAMILIES) {
            var stone = blockTexture(family.stone().get());
            var bricks = blockTexture(family.bricks().get());
            simpleBlock(family.stone().get());
            simpleBlock(family.bricks().get());
            stairsBlock(family.stairs().get(), stone);
            slabBlock(family.slab().get(), stone, stone);
            stairsBlock(family.brickStairs().get(), bricks);
            slabBlock(family.brickSlab().get(), bricks, bricks);
        }

        // Простые блоки
        simpleBlock(ModBlocks.NULL_STONE.get());
        simpleBlock(ModBlocks.SURREAL_GLOWCRYSTAL.get());
        simpleBlock(ModBlocks.NULL_BRICKS.get());
        simpleBlock(ModBlocks.NULL_CRACKED_BRICKS.get());
        simpleBlock(ModBlocks.NULL_GROUND.get());
        simpleBlock(ModBlocks.LUCID_ALTAR.get(), models().getExistingFile(modLoc("block/lucid_altar")));
        simpleBlock(ModBlocks.EMBER_RUNE.get());
        simpleBlock(ModBlocks.FEATHER_BLOCK.get());
        simpleBlock(ModBlocks.PINK_KNOWLEDGE_BLOCK.get());
        simpleBlock(ModBlocks.BLUE_KNOWLEDGE_BLOCK.get());
        simpleBlock(ModBlocks.GREEN_KNOWLEDGE_BLOCK.get());
        fenceBlock(ModBlocks.CHESS_GRAY_FENCE.get(), blockTexture(ModBlocks.CHESS_GRAY_PART.get()));
        simpleBlock(ModBlocks.STURDY_TORCH.get(), models().torch("sturdy_torch", modLoc("block/sturdy_torch"))
                .renderType("cutout"));
        var wallTorch = models().withExistingParent("sturdy_wall_torch", mcLoc("block/template_torch_wall"))
                .texture("torch", modLoc("block/sturdy_torch")).renderType("cutout");
        horizontalBlock(ModBlocks.STURDY_WALL_TORCH.get(), wallTorch, 90);

        simpleBlock(ModBlocks.CHESS_BLACK_PART.get());
        simpleBlock(ModBlocks.CHESS_WHITE_PART.get());
        simpleBlock(ModBlocks.CHESS_LIGHTGRAY_PART.get());
        simpleBlock(ModBlocks.CHESS_GRAY_PART.get());
        simpleBlock(ModBlocks.SURREAL_BLUE_RANDOMITE_ORE.get());
        simpleBlock(ModBlocks.SURREAL_LIGHTBLUE_RANDOMITE_ORE.get());
        simpleBlock(ModBlocks.SURREAL_GREEN_RANDOMITE_ORE.get());
        simpleBlock(ModBlocks.SURREAL_PURPLE_RANDOMITE_ORE.get());
        simpleBlock(ModBlocks.SURREAL_RED_RANDOMITE_ORE.get());
        simpleBlock(ModBlocks.SURREAL_YELLOW_RANDOMITE_ORE.get());

        horizontalBlock(ModBlocks.DREAM_GENERATOR.get(),
                models().orientableWithBottom(
                        "dream_generator",
                        modLoc("block/dream_generator_side"),  // сторона
                        modLoc("block/dream_generator_front"), // перед (без ресурсов)
                        modLoc("block/dream_generator_bottom"), // низ
                        modLoc("block/dream_generator_top")    // верх
                ).texture("particle", modLoc("block/dream_generator_side"))
        );
        horizontalBlock(ModBlocks.DREAM_ADVANCED_GENERATOR.get(),
                models().orientableWithBottom(
                        "dream_advanced_generator",
                        modLoc("block/dream_advanced_generator_side"),  // сторона
                        modLoc("block/dream_advanced_generator_front"), // перед (без ресурсов)
                        modLoc("block/dream_advanced_generator_bottom"), // низ
                        modLoc("block/dream_advanced_generator_top")    // верх
                ).texture("particle", modLoc("block/dream_advanced_generator_side"))
        );
        horizontalBlock(ModBlocks.DREAM_ELITE_GENERATOR.get(),
                models().orientableWithBottom(
                        "dream_elite_generator",
                        modLoc("block/dream_elite_generator_side"),  // сторона
                        modLoc("block/dream_elite_generator_front"), // перед (без ресурсов)
                        modLoc("block/dream_elite_generator_bottom"), // низ
                        modLoc("block/dream_elite_generator_top")    // верх
                ).texture("particle", modLoc("block/dream_elite_generator_side"))
        );



        //  дерево
        logBlock(ModBlocks.RETROWAVE_PALM_LOG.get());
        logBlock(ModBlocks.STRIPPED_RETROWAVE_PALM_LOG.get());
        axisBlock(ModBlocks.RETROWAVE_PALM_WOOD.get(),
                modLoc("block/retrowave_palm_log"),
                modLoc("block/retrowave_palm_log"));
        axisBlock(ModBlocks.STRIPPED_RETROWAVE_PALM_WOOD.get(),
                modLoc("block/stripped_retrowave_palm_log"),
                modLoc("block/stripped_retrowave_palm_log"));
        simpleBlock(ModBlocks.RETROWAVE_PALM_PLANKS.get());
        simpleBlock(ModBlocks.RETROWAVE_PALM_LEAVES.get(), models().cubeAll("retrowave_palm_leaves",
                blockTexture(ModBlocks.RETROWAVE_PALM_LEAVES.get())).renderType("cutout_mipped"));
        simpleBlock(ModBlocks.RETROWAVE_PALM_SAPLING.get(),
                models().cross("retrowave_palm_sapling",
                        blockTexture(ModBlocks.RETROWAVE_PALM_SAPLING.get())).renderType("cutout"));
        stairsBlock(ModBlocks.RETROWAVE_PALM_STAIRS.get(),
                blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()));
        slabBlock(ModBlocks.RETROWAVE_PALM_SLAB.get(),
                blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()),
                blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()));
        fenceBlock(ModBlocks.RETROWAVE_PALM_FENCE.get(),
                blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()));
        fenceGateBlock(ModBlocks.RETROWAVE_PALM_FENCE_GATE.get(),
                blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()));
        doorBlockWithRenderType(ModBlocks.RETROWAVE_PALM_DOOR.get(),
                modLoc("block/retrowave_palm_door_bottom"),
                modLoc("block/retrowave_palm_door_top"), "cutout");
        trapdoorBlockWithRenderType(ModBlocks.RETROWAVE_PALM_TRAPDOOR.get(),
                modLoc("block/retrowave_palm_trapdoor"), true, "cutout");
        buttonBlock(ModBlocks.RETROWAVE_PALM_BUTTON.get(),
                blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()));
        pressurePlateBlock(ModBlocks.RETROWAVE_PALM_PRESSURE_PLATE.get(),
                blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()));
        var palmSign = models().getBuilder("retrowave_palm_sign")
                .texture("particle", blockTexture(ModBlocks.RETROWAVE_PALM_PLANKS.get()));
        simpleBlock(ModBlocks.RETROWAVE_PALM_SIGN.get(), palmSign);
        simpleBlock(ModBlocks.RETROWAVE_PALM_WALL_SIGN.get(), palmSign);
        simpleBlock(ModBlocks.RETROWAVE_PALM_HANGING_SIGN.get(), palmSign);
        simpleBlock(ModBlocks.RETROWAVE_PALM_WALL_HANGING_SIGN.get(), palmSign);
        var willowSign = models().getBuilder("duskwillow_sign")
                .texture("particle", blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()));
        simpleBlock(ModBlocks.DUSKWILLOW_SIGN.get(), willowSign);
        simpleBlock(ModBlocks.DUSKWILLOW_WALL_SIGN.get(), willowSign);
        simpleBlock(ModBlocks.DUSKWILLOW_HANGING_SIGN.get(), willowSign);
        simpleBlock(ModBlocks.DUSKWILLOW_WALL_HANGING_SIGN.get(), willowSign);

        logBlock(ModBlocks.DUSKWILLOW_LOG.get());
        logBlock(ModBlocks.NULL_LOG.get());
        logBlock(ModBlocks.STRIPPED_NULL_LOG.get());
        logBlock(ModBlocks.STRIPPED_DUSKWILLOW_LOG.get());
        axisBlock(ModBlocks.DUSKWILLOW_WOOD.get(),
                modLoc("block/duskwillow_log"),
                modLoc("block/duskwillow_log"));
        axisBlock(ModBlocks.STRIPPED_DUSKWILLOW_WOOD.get(),
                modLoc("block/stripped_duskwillow_log"),
                modLoc("block/stripped_duskwillow_log"));
        axisBlock(ModBlocks.NULL_WOOD.get(),
                modLoc("block/null_log"),
                modLoc("block/null_log"));
        axisBlock(ModBlocks.STRIPPED_NULL_WOOD.get(),
                modLoc("block/stripped_null_log"),
                modLoc("block/stripped_null_log"));


        simpleBlock(ModBlocks.DUSKWILLOW_PLANKS.get());
        simpleBlock(ModBlocks.NULL_PLANKS.get());
        simpleBlock(ModBlocks.DUSKWILLOW_LEAVES.get());

        simpleBlock(ModBlocks.NULL_BLOSSOM.get(),
                models().cross("null_blossom",
                        blockTexture(ModBlocks.NULL_BLOSSOM.get())).renderType("cutout"));

        simpleBlock(ModBlocks.NULL_GRASS.get(),
                models().cross("null_grass",
                        blockTexture(ModBlocks.NULL_GRASS.get())).renderType("cutout"));



        // Саженец
        simpleBlock(ModBlocks.DUSKWILLOW_SAPLING.get(),
                models().cross("duskwillow_sapling",
                        blockTexture(ModBlocks.DUSKWILLOW_SAPLING.get())).renderType("cutout"));

        // Ступеньки
        stairsBlock(ModBlocks.DUSKWILLOW_STAIRS.get(),
                blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()));
        stairsBlock(ModBlocks.NULL_STAIRS.get(),
                blockTexture(ModBlocks.NULL_PLANKS.get()));
        stairsBlock(ModBlocks.NULL_STONE_STAIRS.get(),
                blockTexture(ModBlocks.NULL_STONE.get()));

        // Плита
        slabBlock(ModBlocks.DUSKWILLOW_SLAB.get(),
                blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()),
                blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()));
        slabBlock(ModBlocks.NULL_SLAB.get(),
                blockTexture(ModBlocks.NULL_PLANKS.get()),
                blockTexture(ModBlocks.NULL_PLANKS.get()));
        slabBlock(ModBlocks.NULL_STONE_SLAB.get(),
                blockTexture(ModBlocks.NULL_STONE.get()),
                blockTexture(ModBlocks.NULL_STONE.get()));


        // Забор
        fenceBlock(ModBlocks.DUSKWILLOW_FENCE.get(),
                blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()));
        fenceBlock(ModBlocks.NULL_FENCE.get(),
                blockTexture(ModBlocks.NULL_PLANKS.get()));

        // Калитка
        fenceGateBlock(ModBlocks.DUSKWILLOW_FENCE_GATE.get(),
                blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()));
        fenceGateBlock(ModBlocks.NULL_FENCE_GATE.get(),
                blockTexture(ModBlocks.NULL_PLANKS.get()));

        // Дверь
        doorBlockWithRenderType(ModBlocks.DUSKWILLOW_DOOR.get(),
                modLoc("block/duskwillow_door_bottom"),
                modLoc("block/duskwillow_door_top"), "cutout");
        doorBlockWithRenderType(ModBlocks.NULL_DOOR.get(),
                modLoc("block/null_door_bottom"),
                modLoc("block/null_door_top"), "cutout");

        // Люк
        trapdoorBlockWithRenderType(ModBlocks.DUSKWILLOW_TRAPDOOR.get(),
                modLoc("block/duskwillow_trapdoor"), true, "cutout");
        trapdoorBlockWithRenderType(ModBlocks.NULL_TRAPDOOR.get(),
                modLoc("block/null_trapdoor"), true, "cutout");

        // Кнопка
        buttonBlock(ModBlocks.DUSKWILLOW_BUTTON.get(),
                blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()));
        buttonBlock(ModBlocks.NULL_BUTTON.get(),
                blockTexture(ModBlocks.NULL_PLANKS.get()));

        // Плита давления
        pressurePlateBlock(ModBlocks.DUSKWILLOW_PRESSURE_PLATE.get(),
                blockTexture(ModBlocks.DUSKWILLOW_PLANKS.get()));
        pressurePlateBlock(ModBlocks.NULL_PRESSURE_PLATE.get(),
                blockTexture(ModBlocks.NULL_PLANKS.get()));

        getVariantBuilder(ModBlocks.NULL_BERRY_BUSH.get())
                .partialState().with(NullBerryBushBlock.AGE, 0)
                .modelForState().modelFile(
                        models().cross("null_berry_bush_stage0",
                                        modLoc("block/null_berry_bush_stage0"))
                                .renderType("cutout")).addModel()
                .partialState().with(NullBerryBushBlock.AGE, 1)
                .modelForState().modelFile(
                        models().cross("null_berry_bush_stage1",
                                        modLoc("block/null_berry_bush_stage1"))
                                .renderType("cutout")).addModel()
                .partialState().with(NullBerryBushBlock.AGE, 2)
                .modelForState().modelFile(
                        models().cross("null_berry_bush_stage2",
                                        modLoc("block/null_berry_bush_stage2"))
                                .renderType("cutout")).addModel()
                .partialState().with(NullBerryBushBlock.AGE, 3)
                .modelForState().modelFile(
                        models().cross("null_berry_bush_stage3",
                                        modLoc("block/null_berry_bush_stage3"))
                                .renderType("cutout")).addModel();

        getVariantBuilder(ModBlocks.NULL_CROP.get())
                .partialState().with(NullCropBlock.AGE, 0)
                .modelForState().modelFile(
                        models().cross("null_crop_stage0",
                                        modLoc("block/null_crop_stage0"))
                                .renderType("cutout")).addModel()
                .partialState().with(NullCropBlock.AGE, 1)
                .modelForState().modelFile(
                        models().cross("null_crop_stage1",
                                        modLoc("block/null_crop_stage1"))
                                .renderType("cutout")).addModel()
                .partialState().with(NullCropBlock.AGE, 2)
                .modelForState().modelFile(
                        models().cross("null_crop_stage2",
                                        modLoc("block/null_crop_stage2"))
                                .renderType("cutout")).addModel()
                .partialState().with(NullCropBlock.AGE, 3)
                .modelForState().modelFile(
                        models().cross("null_crop_stage3",
                                        modLoc("block/null_crop_stage3"))
                                .renderType("cutout")).addModel();

        // Для каждого портал-блока
        getVariantBuilder(ModBlocks.NULL_ZONE_PORTAL.get())
                .partialState().with(PortalBlock.AXIS, Direction.Axis.X)
                .modelForState().modelFile(models().getExistingFile(
                        modLoc("block/null_zone_portal_x"))).addModel()
                .partialState().with(PortalBlock.AXIS, Direction.Axis.Z)
                .modelForState().modelFile(models().getExistingFile(
                        modLoc("block/null_zone_portal_z"))).addModel();

        portal(ModBlocks.ASTEROID_PORTAL);
        portal(ModBlocks.SKYBLOCK_PORTAL);
        portal(ModBlocks.GIGA_APARTMENTS_PORTAL);
        portal(ModBlocks.RETROWAVE_PORTAL);
        portal(ModBlocks.CHESS_PORTAL);
        simpleBlock(ModBlocks.DUSTY_STONE.get());
        simpleBlock(ModBlocks.DUSTY_STONE_BRICKS.get());
        paneBlockWithRenderType(ModBlocks.DUSTY_WINDOW.get(), modLoc("block/dusty_window"),
                modLoc("block/dusty_window_edge"), "translucent");
        simpleBlock(ModBlocks.DUST.get(), models().withExistingParent("dust", mcLoc("block/carpet"))
                .texture("wool", modLoc("block/dust")));

        // В registerStatesAndModels()

// Цирконовая руда
        simpleBlock(ModBlocks.ZIRCON_ORE.get());

// Факел (стоячий)
        simpleBlock(ModBlocks.ZIRCON_TORCH.get(),
                models().torch("zircon_torch",
                                modLoc("block/zircon_torch"))
                        .renderType("cutout"));
    }

    private void portal(DeferredBlock<PortalBlock> portal) {
        var texture = blockTexture(portal.get());
        var variants = getVariantBuilder(portal.get());
        for (Direction.Axis axis : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) {
            String parent = axis == Direction.Axis.X ? "block/nether_portal_ns" : "block/nether_portal_ew";
            var model = models().withExistingParent(portal.getId().getPath() + "_" + axis.getName(), mcLoc(parent))
                    .texture("portal", texture).texture("particle", texture).renderType("translucent");
            variants.partialState().with(PortalBlock.AXIS, axis).modelForState().modelFile(model).addModel();
        }
    }
}
