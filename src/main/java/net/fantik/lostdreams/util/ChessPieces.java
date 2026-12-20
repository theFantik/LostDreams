package net.fantik.lostdreams.util;

import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.world.level.block.state.BlockState;

/** Сечения фигур снизу вверх. Радиусы в десятых блока, отрицательные слои отмечают ободки. */
public final class ChessPieces {
    private ChessPieces() {}

    public enum PieceType {
        PAWN(-31, 26, 21, -16, 12, 12, 12, -21, 15, 21, 21, 12),
        ROOK(-27, 23, -16, 15, 15, 16, -21, 23, 23),
        KNIGHT(-32, 30, -23, 21),
        BISHOP(-37, 34, 30, -26, 23, 20, 16, 16, 16, 16, 16, 16, -23, 31, -26, 20, 23, 21, 15, 10, 0),
        QUEEN(-37, 35, -30, 25, 21, 16, 15, 15, 16, -23, 21, 26, 31, -30, 30, 30),
        KING(-42, 40, -35, 31, 30, -26, 23, 21, 21, 21, 21, 21, 21, -26, 32, 36, -31, 26, 23, 20, 14, 14);

        private final int[] radii;

        PieceType(int... radii) {
            this.radii = radii;
        }
    }

    // Профиль коня, от гривы к морде. Цифра задаёт полуширину, звёздочка отмечает уши.
    private static final String[] KNIGHT = {
            "..2221...", ".12221...", ".12221...", ".1222211.", ".12221111",
            "..1222111", "..112211.", "...*1*..."
    };

    /** Пишет только данный столбец, включая фигуры на стыке четырёх чанков. */
    public static void writeColumn(BlockState[] column, int base, int dx, int dz,
                                   PieceType type, boolean white, int rotation) {
        BlockState body = (white ? ModBlocks.CHESS_WHITE_PART : ModBlocks.CHESS_BLACK_PART)
                .get().defaultBlockState();
        BlockState trim = (white ? ModBlocks.CHESS_LIGHTGRAY_PART : ModBlocks.CHESS_GRAY_PART)
                .get().defaultBlockState();
        int x = switch (rotation) {
            case 1 -> dz;
            case 2 -> -dx;
            case 3 -> -dz;
            default -> dx;
        };
        int z = switch (rotation) {
            case 1 -> -dx;
            case 2 -> -dz;
            case 3 -> dx;
            default -> dz;
        };
        int d2 = x * x + z * z;
        for (int y = 0; y < type.radii.length; y++) {
            int r = type.radii[y];
            if (100 * d2 > r * r) continue;
            if (type == PieceType.ROOK && y >= 7 && (d2 < 4 || x == 0 || z == 0)) continue;
            if (type == PieceType.QUEEN && y >= 14 && (d2 == 1 || (y == 15 && x * z != 0))) continue;
            if (type == PieceType.BISHOP && y >= 16 && x == y - 17) continue;
            column[base + y] = type == PieceType.ROOK && y >= 6 && !white
                    ? ModBlocks.CHESS_LIGHTGRAY_PART.get().defaultBlockState() : r < 0 ? trim : body;
        }
        int top = base + type.radii.length;
        if (type == PieceType.KNIGHT) {
            for (int y = 0; y < KNIGHT.length; y++) {
                char width = KNIGHT[y].charAt(x + 4);
                if (width == '*') {
                    if (Math.abs(z) == 1) column[top + y] = trim;
                } else if (width != '.' && Math.abs(z) <= width - '0') {
                    boolean mane = x < 0 && KNIGHT[y].charAt(x + 3) == '.';
                    boolean eye = y == 5 && x == 1 && Math.abs(z) == 2;
                    column[top + y] = eye ? (white ? ModBlocks.CHESS_GRAY_PART : ModBlocks.CHESS_LIGHTGRAY_PART)
                            .get().defaultBlockState() : mane ? trim : body;
                }
            }
        } else if (type == PieceType.KING && d2 <= 1) {
            if (d2 == 0) {
                column[top] = body;
                column[top + 2] = body;
                column[top + 3] = ModBlocks.CHESS_GRAY_FENCE.get().defaultBlockState();
            }
            column[top + 1] = trim;
        } else if ((type == PieceType.QUEEN || type == PieceType.BISHOP) && d2 == 0) {
            column[top] = ModBlocks.CHESS_GRAY_FENCE.get().defaultBlockState();
        }
    }
}
