package net.fantik.lostdreams.world;

import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Башня занимает до четырёх клеток. Центр находится на пересечении линий доски. */
record ChessTower(int u, int v, int width, int height, Style style, boolean white) {
    enum Style { DIAMOND, GABLE, SPIRE, CITADEL }

    boolean covers(int tileX, int tileZ) {
        return (tileX == u || tileX == u + 1) && (tileZ == v || tileZ == v + 1);
    }

    void write(BlockState[] column, int ground, int base, int x, int z) {
        // Расстояния до центра симметричны относительно стыка блоков.
        int ax = x < 0 ? -x - 1 : x;
        int az = z < 0 ? -z - 1 : z;
        int edge = Math.max(ax, az);
        int along = Math.min(ax, az);
        int radius = width / 2 - 1;
        if (edge > radius) return;
        int top = base + height;
        BlockState wall = white ? ChessLandscape.WHITE : ChessLandscape.BLACK;
        BlockState trim = white ? ChessLandscape.PEARL : ChessLandscape.SLATE;
        BlockState accent = white ? ChessLandscape.WHITE : ChessLandscape.PEARL;
        boolean check = ((Math.floorDiv(x, 2) + Math.floorDiv(z, 2)) & 1) == 0;
        boolean corner = edge == radius && along == radius;

        if (style == Style.DIAMOND || style == Style.GABLE) {
            // Ромб на фасаде переходит в ступенчатый скат. На стенах клетка чередуется и по Y.
            int ridge = top - (style == Style.DIAMOND ? edge : (edge + along) / 3);
            int panel = style == Style.DIAMOND ? top - 3 * radius + along - 4 : top - radius - 3;
            int across = ax >= az ? z : x;
            for (int y = ground + 1; y <= ridge; y++) {
                boolean checker = ((Math.floorDiv(across, 2) + y / 2) & 1) == 0;
                BlockState state = wall;
                if (y >= panel && edge >= radius - 1) {
                    if (edge == radius && !checker && y > panel && y < ridge) continue;
                    state = checker ? ChessLandscape.WHITE : ChessLandscape.BLACK;
                    if (y == panel) state = trim;
                } else if (y >= ridge - 1) {
                    state = check ? ChessLandscape.BLACK : ChessLandscape.PEARL;
                } else if (corner || (edge == radius && along == radius - 2) || y < base + 3) {
                    state = trim;
                }
                column[y] = state;
            }
            if (style == Style.GABLE && x == 0 && z == 0) {
                for (int dy = 1; dy <= 3; dy++) column[ridge + dy] = ModBlocks.CHESS_GRAY_FENCE.get().defaultBlockState();
            }
            return;
        }

        // Высокие контрфорсы, узкие тёмные ниши, пояса и зубцы по периметру.
        int shoulder = top - (style == Style.SPIRE ? radius * 2 + 3 : 5);
        boolean rib = along == radius - 1 || along == 0;
        for (int y = ground + 1; y <= shoulder; y++) {
            int h = shoulder - y;
            boolean belt = h <= 1 || h == 8 || h == 9 || y <= base + 2;
            if (edge == radius && !rib && !belt) continue;
            boolean recess = edge == radius - 1 && !rib && !belt;
            column[y] = recess && !white ? ChessLandscape.BLACK : belt ? trim : rib ? accent : wall;
        }
        if (style == Style.SPIRE) {
            int end = top - edge * 2 - (along + 1) / 2;
            for (int y = shoulder + 1; y <= end; y++) {
                column[y] = y == end || corner ? trim : check ? wall : accent;
            }
            if (x == 0 && z == 0) column[top + 1] = ModBlocks.CHESS_GRAY_FENCE.get().defaultBlockState();
        } else {
            boolean merlon = edge >= radius - 1 && (along == 0 || along >= radius - 1);
            int end = merlon ? top - (along == 0 ? 2 : 0) : shoulder + 1;
            for (int y = shoulder + 1; y <= end; y++) {
                column[y] = y == end || y == shoulder + 2 ? accent : wall;
            }
            if (corner || (edge == radius && along == 0)) column[end + 1] = ModBlocks.CHESS_GRAY_FENCE.get().defaultBlockState();
        }
    }
}
