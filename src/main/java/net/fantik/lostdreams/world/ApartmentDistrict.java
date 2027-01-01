package net.fantik.lostdreams.world;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.Arrays;

/** Each chunk owns one stairwell or street span. Neighbours agree on doors and bridges
 * from their coordinates, without looking up or writing any other chunk. */
public final class ApartmentDistrict {
    public static final int MIN_Y = -128, HEIGHT = 640, STREET = 16, ROOF = 448;
    public static final int CAVE_BOTTOM = -64, CAVE_TOP = -7;
    private static final int STOREY = 6, FLOORS = (ROOF - STREET) / STOREY;
    private static final ResourceKey<LootTable> FURNISHED = loot("furnished_apartment");
    private static final ResourceKey<LootTable> ABANDONED = loot("abandoned_apartment");
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState STONE = Blocks.STONE.defaultBlockState();
    private static final BlockState PANEL = ModBlocks.DUSTY_STONE.get().defaultBlockState();
    private static final BlockState BRICK = ModBlocks.DUSTY_STONE_BRICKS.get().defaultBlockState();
    private static final BlockState DUST = ModBlocks.DUST.get().defaultBlockState();
    private static final BlockState TRIM = Blocks.SMOOTH_STONE.defaultBlockState();
    private static final BlockState SLAB = Blocks.SMOOTH_STONE_SLAB.defaultBlockState();
    private static final BlockState LINTEL = Blocks.STONE_BRICK_SLAB.defaultBlockState()
            .setValue(SlabBlock.TYPE, SlabType.TOP);
    private static final BlockState DARK = Blocks.DEEPSLATE_TILES.defaultBlockState();
    private static final BlockState CHAIN = Blocks.CHAIN.defaultBlockState();
    private static final BlockState LAMP = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
    private static final BlockState PANE = ModBlocks.DUSTY_WINDOW.get().defaultBlockState();
    private static final BlockState SMOKED = Blocks.BLACK_STAINED_GLASS_PANE.defaultBlockState();
    private static final BlockState PATCH = Blocks.ANDESITE.defaultBlockState();
    private static final BlockState CAP = Blocks.POLISHED_ANDESITE_SLAB.defaultBlockState()
            .setValue(SlabBlock.TYPE, SlabType.TOP);
    private static final BlockState BARS = Blocks.IRON_BARS.defaultBlockState();

    private final long seed;
    private final int cx, cz;
    private final int sampleX, sampleZ;
    // Street chunks usually have no blocks in most of their vertical sections.
    private final BlockState[][] sections;
    private final BlockState[] column;

    private ApartmentDistrict(long seed, int cx, int cz, int sampleX, int sampleZ) {
        this.seed = seed;
        this.cx = cx;
        this.cz = cz;
        this.sampleX = sampleX;
        this.sampleZ = sampleZ;
        sections = sampleX < 0 ? new BlockState[HEIGHT / 16][] : null;
        column = sampleX < 0 ? null : new BlockState[HEIGHT];
    }

    private static ResourceKey<LootTable> loot(String path) {
        return ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "chests/" + path));
    }

    static void generate(long seed, ChunkAccess chunk) {
        var district = new ApartmentDistrict(seed, chunk.getPos().x, chunk.getPos().z, -1, -1);
        district.build();
        district.write(chunk);
    }

    static BlockState[] column(long seed, int x, int z) {
        var district = new ApartmentDistrict(seed, x >> 4, z >> 4, x & 15, z & 15);
        district.build();
        Arrays.setAll(district.column, i -> district.column[i] == null ? AIR : district.column[i]);
        return district.column;
    }

    private void write(ChunkAccess chunk) {
        var surface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        var ocean = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        boolean[] surfaceFound = new boolean[256];
        boolean[] oceanFound = new boolean[256];

        // Only used during NOISE. Like the vanilla noise generator, acquire a section
        // once and use its unlocked setter. Lighting is initialized at a later stage.
        for (int i = sections.length - 1; i >= 0; i--) {
            BlockState[] blocks = sections[i];
            int baseY = MIN_Y + i * 16;
            if (blocks == null || chunk.isOutsideBuildHeight(baseY)) continue;
            var section = chunk.getSection(chunk.getSectionIndex(baseY));
            section.acquire();
            try {
                for (int col = 0; col < 256; col++) {
                    int x = col & 15, z = col >> 4;
                    for (int dy = 15; dy >= 0; dy--) {
                        BlockState state = blocks[col * 16 + dy];
                        if (state == null || state.isAir()) continue;
                        section.setBlockState(x, dy, z, state, false);
                        // Top-down order means each heightmap needs only its first match.
                        int y = baseY + dy;
                        if (!surfaceFound[col]) surfaceFound[col] = surface.update(x, y, z, state);
                        if (!oceanFound[col]) oceanFound[col] = ocean.update(x, y, z, state);
                        if (state.getBlock() instanceof EntityBlock block) {
                            createBlockEntity(chunk, x, y, z, state, block);
                        }
                    }
                }
            } finally {
                section.release();
            }
        }
    }

    private void createBlockEntity(ChunkAccess chunk, int x, int y, int z, BlockState state, EntityBlock block) {
        BlockPos pos = chunk.getPos().getBlockAt(x, y, z);
        var entity = block.newBlockEntity(pos, state);
        if (entity instanceof ChestBlockEntity chest) {
            chest.setLootTable(ruined((y - STREET) / STOREY, x < 8) ? ABANDONED : FURNISHED,
                    hash(pos.getX(), pos.getZ(), y));
        }
        if (entity != null) chunk.setBlockEntity(entity);
    }

    private BlockState[] sectionAt(int y) {
        int index = (y - MIN_Y) >> 4;
        if (sections[index] == null) sections[index] = new BlockState[4096];
        return sections[index];
    }

    private void put(int x, int y, int z, BlockState state) {
        if (column == null) sectionAt(y)[(z * 16 + x) * 16 + (y & 15)] = state;
        else if (x == sampleX && z == sampleZ) column[y - MIN_Y] = state;
    }

    private void box(int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        if (column != null) {
            if (sampleX < x1 || sampleX > x2 || sampleZ < z1 || sampleZ > z2) return;
            Arrays.fill(column, y1 - MIN_Y, y2 + 1 - MIN_Y, state);
            return;
        }
        for (int y = y1; y <= y2; ) {
            BlockState[] blocks = sectionAt(y);
            int last = Math.min(y2, y + 15 - (y & 15));
            for (int z = z1; z <= z2; z++) {
                for (int x = x1; x <= x2; x++) {
                    int offset = (z * 16 + x) * 16;
                    Arrays.fill(blocks, offset + (y & 15), offset + (last & 15) + 1, state);
                }
            }
            y = last + 1;
        }
    }

    private long hash(int x, int z, int salt) {
        long h = seed + 341873128712L * x + 132897987541L * z + 0x9E3779B97F4A7C15L * salt;
        h = (h ^ (h >>> 30)) * 0xbf58476d1ce4e5b9L;
        h = (h ^ (h >>> 27)) * 0x94d049bb133111ebL;
        return h ^ (h >>> 31);
    }

    private int roll(int salt, int bound) {
        return Math.floorMod(hash(cx, cz, salt), bound);
    }

    private int floors(int x, int z) {
        if ((x & 3) == 3) return 0;
        // A few cross wings join the long blocks, leaving deep enclosed courtyards.
        if ((z & 1) != 0 && ((x & 3) != 1 || Math.floorMod(hash(x, z, 9), 3) != 0)) return 0;
        long group = hash(x >> 2, z, 1);
        int base = 23 + Math.floorMod(group, 52);
        int step = Math.floorMod(hash(x, z, 2), 17) - 8;
        return Math.min(FLOORS, (group & 7) == 0 ? FLOORS : base + step);
    }

    private void build() {
        fields();
        caves();
        int count = floors(cx, cz);
        box(0, STREET - 1, 0, 15, STREET - 1, 15, BRICK);
        box(0, STREET, 0, 15, STREET, 15, STONE);
        if (count == 0) {
            street();
            return;
        }
        for (int x : new int[]{1, 13}) {
            for (int z : new int[]{1, 13}) box(x, 0, z, x + 1, STREET - 2, z + 1, BRICK);
        }
        int west = floors(cx - 1, cz), east = floors(cx + 1, cz);
        int north = floors(cx, cz - 1), south = floors(cx, cz + 1);
        for (int f = 0; f < count; f++) {
            int y = STREET + f * STOREY;
            box(1, y + STOREY, 1, 14, y + STOREY, 14, STONE);
            boolean front = f == 0 || north > f || crossing(cx, cz - 1, f, false);
            boolean rear = f == 0 || south > f || crossing(cx, cz + 1, f, false);
            facade(y, f, 0, north > f, front);
            facade(y, f, 1, south > f, rear);
            facade(y, f, 2, west > f, f == 0 || west > f || crossing(cx - 1, cz, f, true));
            facade(y, f, 3, east > f, f == 0 || east > f || crossing(cx + 1, cz, f, true));
            landing(y, f, front);
            stairwell(y, f);
        }
        roof(STREET + count * STOREY);
    }

    private void fields() {
        box(0, CAVE_BOTTOM, 0, 15, -4, 15, STONE);
        box(0, -3, 0, 15, -1, 15, Blocks.DIRT.defaultBlockState());
        var farmland = Blocks.FARMLAND.defaultBlockState().setValue(FarmBlock.MOISTURE, 7);
        var potatoes = Blocks.POTATOES.defaultBlockState().setValue(CropBlock.AGE, 7);
        for (int x = 0; x < 16; x++) {
            if (((cx << 4) + x) % 6 == 0) {
                box(x, 0, 0, x, 0, 15, Blocks.WATER.defaultBlockState());
            } else {
                box(x, 0, 0, x, 0, 15, farmland);
                box(x, 1, 0, x, 1, 15, potatoes);
                box(x, 2, 0, x, 2, 15, Blocks.LIGHT.defaultBlockState());
            }
        }
    }

    private boolean hasMineLadder() {
        return (cx & 3) == 3 && (cz & 3) == 0;
    }

    private int caveFloor(int x, int z) {
        // Bound the slope so adjacent blocks never differ by more than one step.
        return -34 + (int) Math.round(6 * Math.sin((x + (seed & 255)) * 0.08)
                + 5 * Math.cos((z + ((seed >>> 8) & 255)) * 0.085) + 6 * Math.sin((x + z) * 0.036));
    }

    private void caves() {
        // Intersecting, meandering galleries. All samples use world coordinates, including
        // on the negative side of a chunk boundary. Keep a stone roof under the canals.
        double a = (seed & 255) * 0.023;
        double b = (seed >>> 8 & 255) * 0.023;
        for (int x = 0; x < 16; x++) {
            if (column != null && x != sampleX) continue;
            int wx = cx * 16 + x;
            for (int z = 0; z < 16; z++) {
                if (column != null && z != sampleZ) continue;
                int wz = cz * 16 + z;
                double dx = Math.floorMod(wx + 4 + 32, 64) - 32;
                double dz = Math.floorMod(wz - 12 + 32, 64) - 32;
                double u = dx - 10 * Math.sin(dz * Math.PI / 32) * Math.cos(wz * 0.06 + a);
                double v = dz - 10 * Math.sin(dx * Math.PI / 32) * Math.cos(wx * 0.07 + b);
                double width = 6.8 + 1.85 * Math.sin(wx * 0.26 + wz * 0.15 + a)
                        + 1.65 * Math.cos(wz * 0.29 - wx * 0.14 + b);
                double gallery = width - Math.min(Math.abs(u), Math.abs(v));
                double chamber = 12.5 - Math.sqrt(dx * dx + dz * dz);
                double depth = Math.max(gallery, chamber);
                if (depth <= 0) continue;

                int floor = caveFloor(wx, wz);
                int roof = Math.min(CAVE_TOP, floor + 3 + (int) (depth * 0.92) + Math.floorMod(hash(wx, wz, 2021), 3));
                box(x, floor + 1, z, x, roof, z, AIR);
                int vein = Math.floorMod(hash(wx >> 1, wz >> 1, 2022), 9);
                if (vein < 4) put(x, floor, z, vein == 0 ? PATCH : PANEL);
                if (vein >= 4 && vein <= 7) put(x, roof + 1, z, PANEL);
                if (depth < 1.7 || Math.floorMod(hash(wx >> 1, wz >> 1, 2023), 5) < 2) {
                    put(x, floor + 1, z, DUST);
                }
                if (depth > 5 && chamber < 8 && Math.floorMod(hash(wx, wz, 2024), 17) == 0) {
                    box(x, roof - 1, z, x, roof, z, PATCH);
                    put(x, roof - 2, z, Blocks.POINTED_DRIPSTONE.defaultBlockState()
                            .setValue(PointedDripstoneBlock.TIP_DIRECTION, Direction.DOWN));
                }
            }
        }
    }

    private boolean crossing(int x, int z, int f, boolean eastWest) {
        if (f == 0 || floors(x, z) > 0) return false;
        int dx = eastWest ? 1 : 0, dz = 1 - dx;
        if (floors(x - dx, z - dz) <= f || floors(x + dx, z + dz) <= f) return false;
        return f % 9 == 2 + Math.floorMod(hash(x, z, f / 9 + 110), 6);
    }

    private void street() {
        // The ladder is reachable from the fields, including when the nearest canal runs under it.
        box(11, 0, 11, 14, 0, 13, BRICK);
        box(11, 1, 11, 14, 2, 13, AIR);
        int bottom = hasMineLadder() ? caveFloor(cx * 16 + 12, cz * 16 + 12) + 1 : 1;
        box(13, bottom, 12, 13, STREET, 12, BRICK);
        box(12, bottom, 12, 12, STREET, 12, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.WEST));
        if (hasMineLadder()) {
            // Keep the first step clear even where the gallery rises towards the west.
            box(11, bottom - 1, 12, 12, bottom - 1, 12, BRICK);
            box(11, bottom, 12, 11, bottom + 2, 12, AIR);
            box(11, 1, 11, 13, 1, 11, SLAB);
            put(11, 1, 13, Blocks.LANTERN.defaultBlockState());
            put(13, bottom + 3, 13, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
        }
        put(13, STREET + 1, 12, Blocks.LANTERN.defaultBlockState());
        put(13, 3, 13, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.SOUTH));
        for (int i = 0; i < 16; i++) {
            put(i, STREET, 1, BRICK);
            put(1, STREET, i, BRICK);
            put(14, STREET, i, TRIM);
        }
        if ((cx & 3) == 3 && (cz & 1) == 1 && roll(15, 3) == 0) {
            // Dry service shaft. The collar isolates it from irrigation water.
            box(4, 0, 4, 10, 2, 10, AIR);
            box(4, 0, 4, 10, 0, 10, BRICK);
            box(5, CAVE_BOTTOM, 5, 9, STREET, 9, AIR);
            box(4, STREET, 4, 10, STREET, 4, BRICK);
            box(4, STREET, 10, 10, STREET, 10, BRICK);
            box(4, STREET + 1, 4, 10, STREET + 1, 4, connected(BARS, true));
            box(4, STREET + 1, 10, 10, STREET + 1, 10, connected(BARS, true));
        }
        boolean eastWest = (cx & 3) == 3;
        int dx = eastWest ? 1 : 0, dz = 1 - dx;
        int limit = Math.min(floors(cx - dx, cz - dz), floors(cx + dx, cz + dz));
        for (int f = 1; f < limit; f++) {
            int y = STREET + f * STOREY;
            if (crossing(cx, cz, f, eastWest)) {
                bridge(y, eastWest, roll(270 + f, 3) == 0);
            } else if (roll(370 + f, 5) == 0) {
                var cable = CHAIN.setValue(ChainBlock.AXIS, eastWest ? Direction.Axis.X : Direction.Axis.Z);
                for (int w = 0; w <= 1; w++) {
                    int line = 1 + w * 13;
                    int wireY = y + (w == 0 ? 4 : 3);
                    if (eastWest) box(0, wireY, line, 15, wireY, line, cable);
                    else box(line, wireY, 0, line, wireY, 15, cable);
                    if (w == 1 && roll(f + 417, 3) == 0) {
                        if (eastWest) box(0, wireY - 1, line, 15, wireY - 1, line, cable);
                        else box(line, wireY - 1, 0, line, wireY - 1, 15, cable);
                    }
                }
            }
        }
    }

    private void bridge(int y, boolean eastWest, boolean covered) {
        for (int i = 0; i < 16; i++) {
            for (int j = -2; j <= 2; j++) {
                int x = eastWest ? i : 3 + j;
                int z = eastWest ? 7 + j : i;
                boolean edge = Math.abs(j) == 2;
                put(x, y, z, edge ? BRICK : STONE);
                if (edge) {
                    put(x, y + 1, z, (i % 5 == 0 || covered) ? PANEL : connected(BARS, eastWest));
                    if (covered) box(x, y + 2, z, x, y + 3, z, i % 5 == 0 ? BRICK : connected(PANE, eastWest));
                    if (i < 3 || i > 12) put(x, y - 1, z, LINTEL);
                }
                if (covered) put(x, y + 4, z, BRICK);
            }
        }
        if (covered) put(eastWest ? 7 : 3, y + 3, 7, LAMP);
    }

    private static BlockState connected(BlockState block, boolean alongX) {
        return alongX ? block.setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true)
                      : block.setValue(BlockStateProperties.NORTH, true).setValue(BlockStateProperties.SOUTH, true);
    }

    // Faces 0/1 run along X, 2/3 along Z. Depth zero projects into the street.
    private void face(int side, int u, int y, int depth, BlockState state) {
        int v = (side & 1) == 0 ? depth : 15 - depth;
        if (side < 2) put(u, y, v, state);
        else put(v, y, u, state);
    }

    private void facade(int y, int f, int side, boolean joined, boolean passage) {
        boolean across = side < 2;
        int salt = 500 + side * 100 + f;
        boolean balcony = !joined && !passage && (side == 0 || side == 1 || roll(salt, 4) == 1);
        boolean glazed = roll(225 + side, 3) == 0 || roll(1800 + salt, 5) == 0;
        boolean band = f % 6 == 0;
        boolean cornice = !joined && !passage && (f + roll(244 + side, 8)) % 10 == 0;
        boolean left = roll(170 + side, 2) == 0;
        var glass = connected(PANE, across);
        var smoke = connected(SMOKED, across);
        boolean darkLeft = roll(2400 + salt, 6) == 0;
        boolean darkRight = roll(3000 + salt, 6) == 0;
        var railing = connected(BARS, across);
        for (int u = 1; u <= 14; u++) {
            boolean entry = passage && (across ? u == 3 || u == 4 : u == 7 || u == 8);
            boolean window = !joined && (u >= 3 && u <= 5 || u >= 10 && u <= 12
                    || side == 1 && u >= 7 && u <= 8);
            boolean bay = balcony && (left ? u >= 2 && u <= 6 : u >= 9 && u <= 13);
            boolean post = u == 2 || u == 6 || u == 9 || u == 13;
            boolean worn = roll(900 + side * 17 + u, 5) == 0;
            int repair = roll(4000 + side * 2000 + f * 16 + u, 31);
            boolean shaded = u <= 5 ? darkLeft : u >= 10 && darkRight;
            if (side == 0 && (u <= 5 && !passage || u >= 10) && condition(f, u <= 5) == 0) shaded = false;
            if (!joined) face(side, u, y, 1, band || worn ? BRICK : TRIM);
            for (int h = 1; h <= 5; h++) {
                BlockState wall = h == 1 && (band || worn) || h == 5 && band ? BRICK : PANEL;
                if (h <= 3 && repair < 3) wall = repair == 0 ? PATCH : BRICK;
                if (h >= 4 && repair == 7) wall = STONE;
                if (window && h >= 2 && h <= 4) wall = shaded ? smoke : glass;
                if (entry && h <= 3) wall = AIR;
                face(side, u, y + h, 1, wall);
            }
            if (entry || joined) {
                face(side, u, y, 0, STONE);
                if (!entry) for (int h = 1; h <= 5; h++) face(side, u, y + h, 0, BRICK);
                continue;
            }
            if (band || cornice) face(side, u, y + 5, 0, cornice ? CAP : LINTEL);
            if (bay) {
                face(side, u, y, 0, BRICK);
                face(side, u, y + 1, 0, post ? BRICK : glazed ? (band ? TRIM : PANEL) : railing);
                if (glazed || post) {
                    for (int h = 2; h <= 4; h++) face(side, u, y + h, 0, post ? BRICK : glass);
                }
                face(side, u, y + 5, 0, LINTEL);
            } else if (window && u != 7 && u != 8) {
                face(side, u, y + 1, 0, LINTEL);
            } else if (u == 1 || u == 14) {
                for (int h = 0; h <= 5; h++) face(side, u, y + h, 0, worn ? BRICK : STONE);
            } else if (u == 6 && side != 1) {
                for (int h = 0; h <= 5; h++) face(side, u, y + h, 0, h == 0 ? DARK : CHAIN);
            } else if ((u == 9 || u == 2) && roll(salt + u, 4) == 0) {
                face(side, u, y + 1, 0, CAP);
                face(side, u, y + 2, 0, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
            }
        }
    }

    private void landing(int y, int f, boolean front) {
        partition(8, y, 2, 8, 6);
        partition(5, y, 9, 5, 13);
        partition(11, y, 9, 11, 13);
        partition(2, y, 6, 13, 6);
        if (front) {
            // The bridge passes through a lobby instead of an apartment.
            box(3, y + 1, 6, 4, y + 3, 6, AIR);
            box(6, y + 1, 2, 7, y + 1, 2, SLAB);
        } else {
            room(y, f, true);
        }
        room(y, f, false);
        if (f == 0 || roll(1050 + f, 4) == 0) {
            put(4, y + 5, 8, CHAIN);
            put(4, y + 4, 8, LAMP);
        }
        if (roll(1140 + f, 3) == 0) {
            put(12, y + 1, 11, DUST);
            put(12, y + 1, 12, DUST);
            put(13, y + 1, 12, DUST);
        }
        if (roll(1230 + f, 6) == 0) box(12, y + 1, 13, 12, y + 5, 13, CHAIN);
    }

    private void partition(int x1, int y, int z1, int x2, int z2) {
        box(x1, y + 1, z1, x2, y + 2, z2, BRICK);
        box(x1, y + 3, z1, x2, y + 5, z2, PANEL);
    }

    private int condition(int f, boolean left) {
        return roll(1400 + f * 2 + (left ? 0 : 1), 24);
    }

    private boolean ruined(int f, boolean left) {
        int condition = condition(f, left);
        return condition == 1 || condition == 2;
    }

    private void room(int y, int f, boolean left) {
        int door = left ? 5 : 10;
        int outside = left ? 2 : 13;
        int inside = left ? 7 : 9;
        int center = left ? 4 : 11;
        int condition = condition(f, left);
        boolean ruined = ruined(f, left);
        if (condition <= 1 || condition % 4 == 3) {
            var state = (ruined ? Blocks.DARK_OAK_DOOR : Blocks.SPRUCE_DOOR).defaultBlockState()
                    .setValue(DoorBlock.FACING, Direction.NORTH);
            put(door, y + 1, 6, state);
            put(door, y + 2, 6, state.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        } else {
            box(door, y + 1, 6, door, y + 2, 6, AIR);
        }
        if (ruined || condition % 5 == 0 && condition > 0) {
            put(inside, y + 1, 5, DUST);
            put(center, y + 1, 3, DUST);
            put(center, y + 1, 4, DUST);
        }
        if (ruined || condition == 4) {
            put(outside, y + 5, 5, Blocks.COBWEB.defaultBlockState());
            put(inside, y + 4, 2, Blocks.COBWEB.defaultBlockState());
            put(center, y + 3, 1, AIR);
        }
        if (condition > 2) return;

        var bed = (ruined ? Blocks.GRAY_BED : Blocks.BLUE_BED).defaultBlockState()
                .setValue(BedBlock.FACING, Direction.NORTH);
        put(outside, y + 1, 4, bed.setValue(BedBlock.PART, BedPart.FOOT));
        put(outside, y + 1, 3, bed.setValue(BedBlock.PART, BedPart.HEAD));
        Direction facing = left ? Direction.WEST : Direction.EAST;
        put(inside, y + 1, 2, Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, facing));
        put(inside, y + 1, 3, Blocks.CRAFTING_TABLE.defaultBlockState());
        put(inside, y + 1, 4, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
        put(center, y + 5, 4, CHAIN);
        if (ruined) {
            put(center, y + 4, 4, CHAIN);
            put(outside, y + 1, 5, DUST);
        } else {
            put(center, y + 4, 4, LAMP);
            box(center, y + 1, 3, center + 1, y + 1, 4, Blocks.RED_CARPET.defaultBlockState());
            put(outside, y + 1, 5, Blocks.BOOKSHELF.defaultBlockState());
            put(outside, y + 2, 5, Blocks.LANTERN.defaultBlockState());
        }
    }

    private void stairwell(int y, int f) {
        // Two three-step flights turn on a shared landing under the tall rear window.
        box(6, y + 6, 10, 10, y + 6, 13, AIR);
        box(6, y + 3, 13, 10, y + 3, 13, TRIM);
        for (int i = 0; i < 3; i++) {
            int z = 10 + i;
            box(6, y + 1 + i, z, 7, y + 1 + i, z,
                    Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
            box(9, y + 6 - i, z, 10, y + 6 - i, z,
                    Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
            put(8, y + 1 + i, z, TRIM);
            put(8, y + 2 + i, z, connected(BARS, false));
            put(8, y + 6 - i, z, connected(BARS, false));
        }
        if (f % 3 == 0) {
            put(7, y + 5, 9, CHAIN);
            put(7, y + 4, 9, LAMP);
        }
    }

    private void roof(int y) {
        if (y >= ROOF) return;
        for (int i = 1; i <= 14; i++) {
            put(i, y + 1, 1, SLAB);
            put(i, y + 1, 14, SLAB);
            put(1, y + 1, i, SLAB);
            put(14, y + 1, i, SLAB);
        }
        box(3, y + 1, 3, 6, y + 2, 5, BRICK);
        box(3, y + 3, 3, 6, y + 3, 5, SLAB);
        box(12, y + 1, 5, 12, y + 4, 5, DARK);
        put(12, y + 5, 5, Blocks.STONE_BRICK_WALL.defaultBlockState());
    }
}
