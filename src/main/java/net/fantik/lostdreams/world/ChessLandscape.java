package net.fantik.lostdreams.world;

import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.util.ChessPieces;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import static net.fantik.lostdreams.util.ChessPieces.PieceType.*;
import static net.fantik.lostdreams.world.ChessTower.Style.*;

/** План в координатах клеток. Все части одной постройки рассчитываются по одному якорю. */
final class ChessLandscape {
    static final int CELL = ChessDimension.SQUARE_SIZE;
    static final int FLOOR = ChessDimension.BOARD_Y;
    private static final int DISTRICT = 32;
    static final BlockState WHITE = ModBlocks.CHESS_WHITE_PART.get().defaultBlockState();
    static final BlockState BLACK = ModBlocks.CHESS_BLACK_PART.get().defaultBlockState();
    static final BlockState SLATE = ModBlocks.CHESS_GRAY_PART.get().defaultBlockState();
    static final BlockState PEARL = ModBlocks.CHESS_LIGHTGRAY_PART.get().defaultBlockState();
    private static final BlockState POST = ModBlocks.CHESS_GRAY_FENCE.get().defaultBlockState();
    private static final BlockState TORCH = ModBlocks.STURDY_TORCH.get().defaultBlockState();

    private record Piece(int u, int v, ChessPieces.PieceType type, boolean white, int facing) {}
    private record Board(int x, int z, int elevation, int size) {}
    private record Lamp(int x, int z) {}

    // Парадная площадь. Позиции отмечены в клетках, фонари и подвесные доски — в блоках.
    private static final ChessTower[] TOWERS = {
            new ChessTower(-4, -4, 14, 48, DIAMOND, true),
            new ChessTower(2, 2, 14, 50, GABLE, true),
            new ChessTower(-2, -3, 14, 25, DIAMOND, false),
            new ChessTower(3, -1, 10, 37, CITADEL, false),
            new ChessTower(-4, -7, 12, 46, SPIRE, false),
            new ChessTower(2, -4, 8, 32, CITADEL, true),
            new ChessTower(4, -4, 8, 31, DIAMOND, true),
            new ChessTower(5, 0, 12, 37, SPIRE, false),
            new ChessTower(6, -3, 10, 36, SPIRE, false),
            new ChessTower(6, -6, 10, 40, SPIRE, false),
            new ChessTower(6, 3, 14, 47, SPIRE, false),
            new ChessTower(-7, -5, 14, 36, SPIRE, false),
            new ChessTower(-1, -7, 10, 41, SPIRE, false),
            new ChessTower(4, -8, 10, 33, SPIRE, false),
            new ChessTower(-8, 1, 12, 38, CITADEL, true),
            new ChessTower(-5, 6, 14, 31, GABLE, false),
            new ChessTower(2, 6, 14, 48, SPIRE, false)
    };

    private static final Piece[] PIECES = {
            new Piece(-3, -2, BISHOP, false, 0),
            new Piece(-3, -1, ROOK, false, 0),
            new Piece(-2, 0, KNIGHT, true, 1),
            new Piece(-1, 2, KNIGHT, false, 2),
            new Piece(0, 3, KING, false, 0),
            new Piece(0, -1, QUEEN, false, 0),
            new Piece(2, -1, PAWN, true, 0),
            new Piece(5, -2, BISHOP, true, 0),
            new Piece(2, -5, PAWN, true, 0),
            new Piece(1, -8, ROOK, true, 0),
            new Piece(3, -6, ROOK, false, 0),
            new Piece(-6, 0, BISHOP, false, 0),
            new Piece(-6, -2, QUEEN, true, 0),
            new Piece(5, 3, PAWN, true, 0),
            new Piece(0, 6, KNIGHT, true, 3),
            new Piece(-4, -8, KING, true, 0),
            new Piece(6, 6, BISHOP, false, 0)
    };

    private static final Lamp[] LAMPS = {
            new Lamp(-14, 26), new Lamp(-2, 32), new Lamp(9, 36),
            new Lamp(-3, 1), new Lamp(-3, 7), new Lamp(21, 10),
            new Lamp(8, -15), new Lamp(14, -23), new Lamp(21, -23),
            new Lamp(35, -12)
    };
    private static final Board[] BOARDS = {
            new Board(6, -12, 53, 18), new Board(30, -20, 47, 10),
            new Board(44, -10, 52, 10), new Board(-12, -50, 55, 8),
            new Board(45, -42, 38, 14), new Board(25, -55, 35, 10),
            new Board(52, -22, 36, 10), new Board(60, 29, 52, 12),
            new Board(-50, 17, 42, 12), new Board(-16, 54, 44, 10)
    };
    private static final ChessPieces.PieceType[] TYPES = ChessPieces.PieceType.values();
    private static final ChessTower.Style[] STYLES = ChessTower.Style.values();

    private final long seed;

    ChessLandscape(long seed) {
        this.seed = seed;
    }

    private long hash(int x, int z) {
        long h = seed + x * 341873128712L + z * 132897987541L;
        h = (h ^ (h >>> 30)) * 0xbf58476d1ce4e5b9L;
        h = (h ^ (h >>> 27)) * 0x94d049bb133111ebL;
        return h ^ (h >>> 31);
    }

    // Вне площади — уступы разных размеров. Высота не меняется посередине одной клетки.
    private int terrace(int tx, int tz) {
        long large = hash(Math.floorDiv(tx, 8), Math.floorDiv(tz, 8));
        long small = hash(Math.floorDiv(tx, 3), Math.floorDiv(tz, 3));
        int level = (int) (large & 7) * 3 + (int) ((small >>> 13) & 3) * 2 - 13;
        if ((hash(tx, tz) & 15) == 0) level -= 8;
        double blend = plainWeight(tx, tz, false);
        if (blend <= 0) return level;

        // Мягкая смена высоты, с теми же масштабами крупного и мелкого рельефа, что у старой доски.
        double x = tx * CELL + CELL / 2;
        double z = tz * CELL + CELL / 2;
        double plain = 6 * noise(x * 0.004, z * 0.004) + noise(x * 0.025, z * 0.025);
        return (int) Math.round(Mth.lerp(blend, level, plain));
    }

    private double noise(double x, double z) {
        int a = Mth.floor(x), b = Mth.floor(z);
        double u = x - a, v = z - b;
        return Mth.lerp2(u * u * (3 - 2 * u), v * v * (3 - 2 * v),
                hash(a, b), hash(a + 1, b), hash(a, b + 1), hash(a + 1, b + 1)) / Long.MAX_VALUE;
    }

    // Только вне парадных площадей. Каждый четвёртый участок 16x16 может содержать равнину.
    // Для построек проверяем ближайшую к центру равнины клетку всего участка 4x4.
    private double plainWeight(int tx, int tz, boolean structure) {
        int a = Math.floorDiv(tx + 8, 16), b = Math.floorDiv(tz + 8, 16);
        if (((a | b) & 1) == 0) return 0;
        long value = hash(a + 173, b - 127);
        if ((value & 3) != 0) return 0;
        int cx = a * 16 + (int) ((value >>> 3) % 3) - 1;
        int cz = b * 16 + (int) ((value >>> 5) % 3) - 1;
        if (structure) {
            int x0 = Math.floorDiv(tx, 4) * 4, z0 = Math.floorDiv(tz, 4) * 4;
            tx = Mth.clamp(cx, x0, x0 + 3);
            tz = Mth.clamp(cz, z0, z0 + 3);
        }
        double x = (tx - cx) / (5.0 + ((value >>> 7) & 1));
        double z = (tz - cz) / (5.0 + ((value >>> 8) & 1));
        return Mth.clamp((1.0 - x * x - z * z) * 2.5, 0, 1);
    }

    private static int courtyard(int u, int v) {
        if (u >= 0 && u <= 4 && v <= 0) {
            if (v <= -6) return ChessDimension.MAX_TERRACE_Y - FLOOR;
            if (v <= -4) return 15;
            if (v <= -2) return 12;
            return 9;
        }
        if (u >= 5) return v <= -2 ? 8 : -6;
        if (v <= -4) return u >= -3 ? 10 : -4;
        if ((u <= -3 && v - u >= 4) || (u == -2 && v >= 3) || v >= 5) return -16;
        if (u <= -5) return -9;
        return 0;
    }

    private static boolean inPlaza(int u, int v) {
        return u >= -8 && u < 8 && v >= -8 && v < 8;
    }

    private static int local(int tile) {
        return Math.floorMod(tile + DISTRICT / 2, DISTRICT) - DISTRICT / 2;
    }

    private static ChessTower tower(int tx, int tz, int u, int v, boolean plaza, long region) {
        if (plaza) {
            for (ChessTower tower : TOWERS) {
                if (tower.covers(u, v)) return tower;
            }
            return null;
        }
        // В каждом квадрате 4x4 ровно одно место под башню 2x2, без пересечений.
        if ((region & 7) == 0) return null;
        int a = Math.floorDiv(tx, 4) * 4 + (int) ((region >>> 4) % 3);
        int b = Math.floorDiv(tz, 4) * 4 + (int) ((region >>> 7) % 3);
        if (tx < a || tx > a + 1 || tz < b || tz > b + 1) return null;
        return new ChessTower(a, b, 10 + 2 * (int) ((region >>> 10) & 3),
                towerHeight(region), STYLES[(int) (region >>> 17) & 3], (region & 8) == 0);
    }

    private static int towerHeight(long region) {
        int height = 23 + (int) ((region >>> 12) % 32);
        // Основание самого высокого шпиля должно оставаться над любой террасой.
        return STYLES[(int) (region >>> 17) & 3] == SPIRE ? Math.max(height, 36) : height;
    }

    private static Piece piece(int u, int v, boolean plaza, long value) {
        if (plaza) {
            for (Piece piece : PIECES) {
                if (piece.u == u && piece.v == v) return piece;
            }
        } else if ((value >>> 8) % 7 == 0) {
            var type = TYPES[(int) ((value >>> 11) % TYPES.length)];
            return new Piece(u, v, type, (value & 16) == 0, (int) (value >>> 5) & 3);
        }
        return null;
    }

    // Рассчитывается один раз на клетку, а не на каждый блок башни.
    final class Tile {
        private final int tx, tz, u, v, elevation;
        private final int north, south, west, east;
        private final boolean plaza, light, plain;
        private final ChessTower tower;
        private final Piece piece;
        private final boolean lamp;
        private final Board board;

        Tile(int tx, int tz) {
            this.tx = tx;
            this.tz = tz;
            u = local(tx);
            v = local(tz);
            light = ((tx + tz) & 1) == 0;
            plaza = inPlaza(u, v);
            long region = hash(Math.floorDiv(tx, 4), Math.floorDiv(tz, 4));
            long value = hash(tx, tz);
            elevation = plaza ? courtyard(u, v) : terrace(tx, tz);
            north = relativeHeight(tx, tz - 1);
            south = relativeHeight(tx, tz + 1);
            west = relativeHeight(tx - 1, tz);
            east = relativeHeight(tx + 1, tz);
            plain = plainWeight(tx, tz, false) > 0;
            boolean clear = plainWeight(tx, tz, true) > 0;
            tower = clear ? null : tower(tx, tz, u, v, plaza, region);
            piece = !plain && tower == null ? piece(u, v, plaza, value) : null;
            lamp = !plaza && !plain && tower == null && piece == null && (value >>> 16) % 6 == 0;
            if (!plaza && !clear && (region & 1) != 0) {
                int cx = Math.floorDiv(tx, 4) * 4 * CELL + ((region & 32) == 0 ? 9 : 27);
                int cz = Math.floorDiv(tz, 4) * 4 * CELL + ((region & 64) == 0 ? 9 : 27);
                int altitude = Math.max(towerHeight(region) + 6, 42 + (int) ((region >>> 23) % 12));
                board = new Board(cx, cz, altitude, 10 + 2 * (int) (region >>> 29 & 3));
            } else {
                board = null;
            }
        }

        private int relativeHeight(int a, int b) {
            int cu = local(a), cv = local(b);
            int h = inPlaza(cu, cv) ? courtyard(cu, cv) : terrace(a, b);
            return h - elevation;
        }

        // Край нижней клетки подходит к стене ступенями и узкими контрфорсами.
        private int ledge(int delta, int distance, int along, long variation) {
            if (delta < 3 || distance > 1) return 0;
            int depth = switch (along) {
                case 0, 8 -> 1;
                case 1, 7 -> 2;
                case 4 -> 4;
                default -> 6;
            };
            if (distance == 1 && depth > 2) return 0;
            return Math.max(0, delta - depth - 4 * distance - (int) (variation & 1));
        }

        int height(int x, int z) {
            int dz = z - tz * CELL;
            int dx = x - tx * CELL;
            if (plaza) {
                // Девять ступеней к верхней доске и три коротких марша между террасами.
                if (u == 1 && v == 1) return FLOOR + (dx >= 2 && dx <= 6 ? CELL - dz : 0);
                if (u == 1 && (v == -1 || v == -3 || v == -5) && dx >= 2 && dx <= 6 && dz < 3) {
                    return FLOOR + elevation + 3 - dz;
                }
            }
            int h = FLOOR + elevation;
            if (plain || piece != null || tower != null || (plaza && u == 1 && v < 0)) return h;
            long variation = hash(x, z);
            int n = ledge(north, dz, dx, variation);
            int s = ledge(south, CELL - 1 - dz, dx, variation);
            int w = ledge(west, dx, dz, variation);
            int e = ledge(east, CELL - 1 - dx, dz, variation);
            return h + Math.max(Math.max(n, s), Math.max(w, e));
        }

        boolean isPlain() {
            return plain;
        }

        boolean allowsCaveEntrance(int x, int z) {
            if (tower != null || piece != null || lamp) return false;
            if (!plaza) return true;
            if (u == 1 && v >= -5 && v <= 1) return false;
            int px = u * CELL + Math.floorMod(x, CELL);
            int pz = v * CELL + Math.floorMod(z, CELL);
            for (Lamp post : LAMPS) {
                if (Math.abs(px - post.x) <= 1 && Math.abs(pz - post.z) <= 1) return false;
            }
            return true;
        }

        BlockState underground() {
            return light ? PEARL : SLATE;
        }

        void decorate(BlockState[] column, int bottom, int x, int z, int surface) {
            int dx = x - tx * CELL;
            int dz = z - tz * CELL;
            int px = u * CELL + dx;
            int pz = v * CELL + dz;
            int ground = surface - bottom;
            long wear = hash(x, z);
            BlockState face = light ? WHITE : BLACK;
            BlockState trim = underground();
            // Сколы и вертикальные рёбра только в оттенках своей клетки.
            boolean edge = dx == 0 || dx == CELL - 1 || dz == 0 || dz == CELL - 1;
            int facing = edge ? 6 + (int) (wear & 7) : 4;
            for (int i = 0; i < facing; i++) {
                column[ground - i] = (wear >>> (i * 4) & 127) == 0 ? trim : face;
            }

            if (tower != null) {
                int ox = (plaza ? px : x) - (tower.u() + 1) * CELL;
                int oz = (plaza ? pz : z) - (tower.v() + 1) * CELL;
                tower.write(column, ground, FLOOR - bottom, ox, oz);
            } else if (piece != null) {
                ChessPieces.writeColumn(column, ground + 1, dx - CELL / 2, dz - CELL / 2,
                        piece.type, piece.white, piece.facing);
            }
            if (plaza) {
                for (Lamp light : LAMPS) {
                    if (px == light.x && pz == light.z) placeLamp(column, ground);
                }
                for (Board floating : BOARDS) placeBoard(column, bottom, px, pz, floating);
            } else {
                if (lamp && dx == 1 && dz == 1) placeLamp(column, ground);
                if (board != null) placeBoard(column, bottom, x, z, board);
            }
        }
    }

    private static void placeLamp(BlockState[] states, int ground) {
        states[ground + 1] = POST;
        states[ground + 2] = POST;
        states[ground + 3] = TORCH;
    }

    private static void placeBoard(BlockState[] states, int bottom, int x, int z, Board board) {
        int i = x - board.x + board.size / 2;
        int j = z - board.z + board.size / 2;
        if (i < 0 || j < 0 || i >= board.size || j >= board.size) return;
        states[FLOOR + board.elevation - bottom] = ((i / 2 + j / 2) & 1) == 0 ? WHITE : BLACK;
    }
}
