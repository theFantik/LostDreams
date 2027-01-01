package net.fantik.lostdreams.world;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.UpgradeData;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class ApartmentGenerationTests {
    private static final Heightmap.Types[] WORLDGEN_MAPS = {
            Heightmap.Types.WORLD_SURFACE_WG, Heightmap.Types.OCEAN_FLOOR_WG
    };

    @GameTest(template = "empty", batch = "apartments")
    public static void sectionWritesMatchColumns(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(ApartmentsDimension.APARTMENTS_KEY);
        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        long seed = 42L;
        // Cover a tower, a street with suspended spans and a crossroads.
        for (ChunkPos pos : new ChunkPos[]{new ChunkPos(-2, -2), new ChunkPos(-1, -2), new ChunkPos(3, 1)}) {
            var chunk = new ProtoChunk(pos, UpgradeData.EMPTY, level, biomes, null);
            ApartmentDistrict.generate(seed, chunk);
            var cursor = new BlockPos.MutableBlockPos();
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    int worldX = pos.getBlockX(x), worldZ = pos.getBlockZ(z);
                    var column = ApartmentDistrict.column(seed, worldX, worldZ);
                    for (int i = 0; i < column.length; i++) {
                        cursor.set(worldX, ApartmentDistrict.MIN_Y + i, worldZ);
                        if (chunk.getBlockState(cursor) != column[i]) helper.fail("Block mismatch at " + cursor);
                        if (column[i].hasBlockEntity() && chunk.getBlockEntity(cursor) == null)
                            helper.fail("Missing block entity at " + cursor);
                    }
                    for (var type : WORLDGEN_MAPS) {
                        int top = column.length - 1;
                        while (top >= 0 && !type.isOpaque().test(column[top])) top--;
                        if (chunk.getHeight(type, x, z) != ApartmentDistrict.MIN_Y + top)
                            helper.fail("Incorrect " + type + " at " + worldX + ", " + worldZ);
                    }
                }
            }
        }
        helper.succeed();
    }
}
