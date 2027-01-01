package net.fantik.lostdreams.events;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.effect.ModEffects;
import net.fantik.lostdreams.world.ApartmentDistrict;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class ApartmentTests {
    private static ProtoChunk generate(ServerLevel level, int cx, int cz) {
        var chunk = new ProtoChunk(new ChunkPos(cx, cz), UpgradeData.EMPTY, level,
                level.registryAccess().registryOrThrow(Registries.BIOME), null);
        var source = level.getChunkSource();
        source.getGenerator().fillFromNoise(Blender.empty(), source.randomState(), level.structureManager(), chunk).join();
        return chunk;
    }

    @GameTest(template = "empty", batch = "apartments")
    public static void mineLadderAndDust(GameTestHelper helper) {
        ServerLevel level = helper.getLevel().getServer().getLevel(ApartmentsDimension.APARTMENTS_KEY);
        var shaft = generate(level, -1, 0);
        var base = new BlockPos(-4, 0, 12);
        while (base.getY() > -63 && shaft.getBlockState(base).is(Blocks.LADDER)) {
            helper.assertTrue(shaft.getBlockState(base.east()).is(ModBlocks.DUSTY_STONE_BRICKS.get()), "Unsupported ladder");
            base = base.below();
        }
        helper.assertTrue(base.getY() < -10 && base.getY() > -60
                && shaft.getBlockState(base.west()).is(ModBlocks.DUSTY_STONE_BRICKS.get())
                && shaft.getBlockState(base.west().above()).isAir()
                && shaft.getBlockState(base.west().above(2)).isAir(), "Unreachable gallery");
        int dust = 0;
        for (var pos : BlockPos.betweenClosed(new BlockPos(-16, -60, 0), new BlockPos(-1, -4, 15))) {
            if (!shaft.getBlockState(pos).is(ModBlocks.DUST.get())) continue;
            helper.assertTrue(!shaft.getBlockState(pos.below()).isAir(), "Floating dust at " + pos);
            dust++;
        }
        helper.assertTrue(dust >= 10, "Too little dust in cave");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "apartments")
    public static void layersAndStairs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel().getServer().getLevel(ApartmentsDimension.APARTMENTS_KEY);
        BlockPos field = new BlockPos(-59, 0, -57);
        helper.assertTrue(level.getBlockState(field).is(Blocks.FARMLAND)
                && level.getBlockState(field.west()).is(Blocks.WATER)
                && level.getBlockState(field.above()).is(Blocks.POTATOES)
                && level.getBlockState(field.above()).getValue(CropBlock.AGE) == 7
                && level.getBlockState(field.above(2)).getLightEmission(level, field.above(2)) == 15,
                "The potato layer must be irrigated and lit");
        for (int y = 1; y <= ApartmentDistrict.STREET; y++) {
            helper.assertTrue(level.getBlockState(new BlockPos(-4, y, -52)).is(Blocks.LADDER), "Ladder gap at " + y);
        }
        var source = level.getChunkSource();
        var chunk = generate(level, -4, -4);
        for (var pos : List.of(new BlockPos(-58, 17, -54), new BlockPos(-55, 17, -60))) {
            var column = source.getGenerator().getBaseColumn(pos.getX(), pos.getZ(), level, source.randomState());
            for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++) {
                var actual = chunk.getBlockState(pos.atY(y));
                helper.assertTrue(column.getBlock(y) == actual, "Column mismatch at " + pos.atY(y));
                if (y > 448) helper.assertTrue(actual.isAir(), "Blocked headroom at " + pos.atY(y));
            }
        }
        for (int i = 0; i < 3; i++) {
            helper.assertTrue(level.getBlockState(new BlockPos(-58, 17 + i, -54 + i)).is(Blocks.STONE_BRICK_STAIRS)
                    && level.getBlockState(new BlockPos(-55, 22 - i, -54 + i)).is(Blocks.STONE_BRICK_STAIRS),
                    "Broken staircase");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "apartments")
    public static void apartmentLoot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel().getServer().getLevel(ApartmentsDimension.APARTMENTS_KEY);
        boolean furnished = false, abandoned = false;
        for (int cz = -4; cz >= -8; cz -= 2) {
            for (int cx = -4; cx <= -2; cx++) {
                // Opening a chest consumes its loot table. Use a new chunk even on a reused test world.
                var chunk = generate(level, cx, cz);
                for (int y = 17; y < 448; y += 6) {
                    for (int x : new int[]{7, 9}) {
                        BlockPos pos = new BlockPos(16 * cx + x, y, 16 * cz + 4);
                        if (!(chunk.getBlockEntity(pos) instanceof ChestBlockEntity chest)) continue;
                        helper.assertTrue(chest.getLootTable() != null, "Missing apartment loot table");
                        boolean rich = chest.getLootTable().location().getPath().equals("chests/furnished_apartment");
                        helper.assertTrue(rich || chest.getLootTable().location().getPath().equals("chests/abandoned_apartment"),
                                "Unexpected chest table");
                        BlockPos bed = pos.offset(x == 7 ? -5 : 4, 0, 0);
                        helper.assertTrue(chunk.getBlockState(bed).is(rich ? Blocks.BLUE_BED : Blocks.GRAY_BED)
                                && chunk.getBlockEntity(bed.north()) != null
                                && chunk.getBlockState(pos.north()).is(Blocks.CRAFTING_TABLE)
                                && chunk.getBlockState(pos.north(2)).is(Blocks.FURNACE), "Incomplete flat at " + pos);
                        chest.setLevel(level);
                        helper.assertTrue(!chest.isEmpty() && (chest.countItem(Items.COOKED_BEEF) > 0) == rich,
                                "Unexpected supplies at " + pos);
                        if (rich) furnished = true;
                        else abandoned = true;
                        if (furnished && abandoned) {
                            helper.succeed();
                            return;
                        }
                    }
                }
            }
        }
        helper.fail("Missing apartment variant");
    }

    @GameTest(template = "empty", batch = "apartments")
    public static void dustNeedsShovel(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(new BlockPos(2, 1, 2));
        var dust = ModBlocks.DUST.get().defaultBlockState();
        var shovel = new ItemStack(Items.WOODEN_SHOVEL);
        var drops = Block.getDrops(dust, level, pos, null, null, shovel);
        helper.assertTrue(shovel.isCorrectToolForDrops(dust) && drops.size() == 1
                && drops.getFirst().is(ModBlocks.DUST.get().asItem())
                && Block.getDrops(dust, level, pos, null).isEmpty()
                && Block.getDrops(dust, level, pos, null, null, new ItemStack(Items.IRON_PICKAXE)).isEmpty(),
                "Dust must only drop for a shovel");
        var input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.STONE), drops.getFirst()));
        var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
        var result = recipe.value().assemble(input, level.registryAccess());
        helper.assertTrue(result.is(ModBlocks.DUSTY_STONE.get().asItem()) && result.getCount() == 1,
                "One dust and one stone must make one dusty stone");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "apartments")
    public static void tierOneAndReturnHome(GameTestHelper helper) {
        var level = helper.getLevel();
        var head = helper.absolutePos(new BlockPos(2, 2, 2));
        var bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        for (var part : List.of(head, head.south())) {
            level.setBlock(part.below(), Blocks.STONE.defaultBlockState(), 2);
            level.setBlock(part, bed.setValue(BedBlock.PART, part.equals(head) ? BedPart.HEAD : BedPart.FOOT), 18);
        }
        level.setBlock(head.east().below(), Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(head.above(2), Blocks.STONE.defaultBlockState(), 2);
        var player = helper.makeMockServerPlayerInLevel();
        try {
            player.setRespawnPosition(Level.OVERWORLD, head, 0, false, false);
            SleepEventHandler.teleportToTierOne(player, new BlockPos(-55, 80, -62), 0.73f);
            var feet = player.blockPosition();
            helper.assertTrue(ApartmentsDimension.isApartments(player.level()) && feet.getY() == 17
                    && player.level().isEmptyBlock(feet) && player.level().isEmptyBlock(feet.above())
                    && player.level().getBlockState(feet.below()).isFaceSturdy(player.level(), feet.below(), Direction.UP),
                    "Unsafe apartment arrival at " + feet);
            player.setPos(player.getX(), -64, player.getZ());
            FallToOverworld.onPlayerTick(new PlayerTickEvent.Post(player));
            helper.assertTrue(player.level() == level && player.blockPosition().closerThan(head, 3)
                    && player.getY() < head.getY() + 2 && player.hasEffect(ModEffects.AFTER_DREAMING),
                    "Player did not wake beside the bed");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }
}
