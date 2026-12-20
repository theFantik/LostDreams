package net.fantik.lostdreams.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class IslandShapeUtil {

    private static final BlockState[] RANDOM_ORES = {
            Blocks.COAL_ORE.defaultBlockState(),
            Blocks.IRON_ORE.defaultBlockState(),
            Blocks.COPPER_ORE.defaultBlockState(),
            Blocks.GOLD_ORE.defaultBlockState(),
            Blocks.REDSTONE_ORE.defaultBlockState(),
            Blocks.LAPIS_ORE.defaultBlockState(),
    };

    /** Возвращает высоту общей площадки относительно base. */
    public static int buildIsland(WorldGenLevel level, BlockPos base,
                                  int rX, int rZ, RandomSource random,
                                  BlockState top, BlockState middle, BlockState bottom) {
        boolean rounded = random.nextInt(10) == 0;
        int surfaceY = rounded ? 0 : Math.max(0, (rX + rZ) / 8 - 1);
        int depth = rounded ? Math.max(3, (rX + rZ) / 4) : Math.max(5, (rX + rZ) / 2);
        depth += random.nextInt(3) - 1;

        // Плавные изгибы берега и небольшой наклон нижней части свои у каждого острова.
        double phase = random.nextDouble() * Math.TAU;
        double detail = random.nextDouble() * Math.TAU;
        double taper = 0.48 + random.nextDouble() * 0.30;
        double leanX = 0.28 * Math.cos(phase);
        double leanZ = 0.28 * Math.sin(phase);
        for (int x = -rX; x <= rX; x++) {
            for (int z = -rZ; z <= rZ; z++) {
                double u = (double) x / rX;
                double v = (double) z / rZ;
                double radiusSq = u * u + v * v;
                if (radiusSq > 1.12 * 1.12) continue;
                double angle = Math.atan2(v, u);
                double coast = 0.98 + 0.085 * Math.sin(3 * angle + phase)
                        + 0.055 * Math.sin(5 * angle + detail);
                if (radiusSq > coast * coast) continue;

                // Радиус сплошного центра >= 0.84. Дом 5x5 всегда опирается на все 25 столбцов.
                double distance = Math.min(1, Math.sqrt(radiusSq) / coast);
                double profile = rounded ? Math.sqrt(1 - distance * distance) : Math.pow(1 - distance, taper);
                double slope = 1 + u * leanX + v * leanZ;
                int floor = -Math.max(1, (int) Math.round(depth * profile * slope));

                for (int y = floor; y <= surfaceY; y++) {
                    double ratio = (double) (y - floor) / (surfaceY - floor);
                    BlockState state = y == surfaceY ? top : ratio > 0.4 ? middle : bottom;
                    if (y < surfaceY - 1 && ratio < 0.4
                            && (state.is(Blocks.STONE) || state.is(Blocks.DEEPSLATE)
                            || state.is(Blocks.SANDSTONE) || state.is(Blocks.RED_SANDSTONE)
                            || state.is(Blocks.NETHERRACK) || state.is(Blocks.BLACKSTONE))
                            && random.nextFloat() < 0.06f) {
                        state = RANDOM_ORES[random.nextInt(RANDOM_ORES.length)];
                    }
                    level.setBlock(base.offset(x, y, z), state, 2);
                }
            }
        }
        return surfaceY;
    }

    public static boolean canPlace(WorldGenLevel level, BlockPos base) {
        return level.getBlockState(base).isAir();
    }
}
