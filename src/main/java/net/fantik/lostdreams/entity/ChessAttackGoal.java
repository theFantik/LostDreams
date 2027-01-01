package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.util.ChessPieces.PieceType;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;
import java.util.List;

import static net.fantik.lostdreams.util.ChessPieces.PieceType.*;

final class ChessAttackGoal extends Goal {
    private static final int CELL = ChessDimension.SQUARE_SIZE;
    private static final int REACH = 3;
    private static final int HEIGHT = 4;
    private static final int WINDUP = 7;

    private final ChessPieceEntity piece;
    private ChessPieceEntity enemy;
    private int nextScan;
    private int hitAt;
    private int nextAttack;

    ChessAttackGoal(ChessPieceEntity piece) {
        this.piece = piece;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    static boolean threatens(PieceType rank, boolean white, int dx, int dz) {
        int x = Math.abs(dx), z = Math.abs(dz);
        int distance = Math.max(x, z);
        if (distance == 0 || distance > REACH) return false;
        return switch (rank) {
            case PAWN -> x == 1 && dz == (white ? -1 : 1);
            case ROOK -> x == 0 || z == 0;
            case BISHOP -> x == z;
            case KNIGHT -> x * z == 2;
            case QUEEN -> x == z || x == 0 || z == 0;
            case KING -> distance == 1;
        };
    }

    private static int cellX(ChessPieceEntity mob) { return Math.floorDiv(mob.getBlockX(), CELL); }
    private static int cellZ(ChessPieceEntity mob) { return Math.floorDiv(mob.getBlockZ(), CELL); }

    private boolean inRange(ChessPieceEntity other) {
        return piece.regular() && other.regular() && other.isAlive() && other.level() == piece.level() && other.white() != piece.white()
                && Math.abs(other.getY() - piece.getY()) <= HEIGHT
                && threatens(piece.rank(), piece.white(), cellX(other) - cellX(piece), cellZ(other) - cellZ(piece));
    }

    private boolean clear(ChessPieceEntity other, List<ChessPieceEntity> nearby) {
        if (!piece.canAttack(other) || !piece.hasLineOfSight(other)) return false;
        if (piece.rank() == KNIGHT) return true;

        // A whole intervening square is occupied even when the blocker is off the centre line.
        int x = cellX(piece), z = cellZ(piece);
        int dx = cellX(other) - x, dz = cellZ(other) - z;
        int distance = Math.max(Math.abs(dx), Math.abs(dz));
        for (int step = 1; step < distance; step++) {
            int sx = x + step * Integer.signum(dx), sz = z + step * Integer.signum(dz);
            for (var blocker : nearby) {
                if (cellX(blocker) == sx && cellZ(blocker) == sz) return false;
            }
        }
        return true;
    }

    private List<ChessPieceEntity> nearby() {
        int radius = switch (piece.rank()) {
            case PAWN, KING -> 2 * CELL;
            case KNIGHT -> 3 * CELL;
            default -> (REACH + 1) * CELL;
        };
        return piece.level().getEntitiesOfClass(ChessPieceEntity.class, piece.getBoundingBox().inflate(radius, HEIGHT, radius),
                mob -> mob != piece && mob.regular() && mob.isAlive() && Math.abs(mob.getY() - piece.getY()) <= HEIGHT);
    }

    private ChessPieceEntity choose(List<ChessPieceEntity> nearby, ChessPieceEntity ignored) {
        ChessPieceEntity best = null;
        double shortest = Double.MAX_VALUE;
        for (var candidate : nearby) {
            if (candidate == ignored || !inRange(candidate)) continue;
            double distance = piece.distanceToSqr(candidate);
            if (distance < shortest && clear(candidate, nearby)) {
                best = candidate;
                shortest = distance;
            }
        }
        return best;
    }

    @Override
    public boolean canUse() {
        if (!piece.regular() || piece.getTarget() != null || piece.tickCount < nextScan) return false;
        nextScan = piece.tickCount + 10 + piece.getRandom().nextInt(6);
        enemy = choose(nearby(), null);
        return enemy != null;
    }

    @Override
    public void start() {
        piece.getNavigation().stop();
        piece.setTarget(enemy);
    }

    @Override
    public boolean canContinueToUse() {
        return enemy != null && piece.getTarget() == enemy && inRange(enemy);
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        if (!canContinueToUse()) return;
        piece.getLookControl().setLookAt(enemy, 45, 30);
        if (hitAt == 0) {
            if (piece.tickCount < nextAttack) return;
            if (!clear(enemy, nearby())) {
                stop();
                return;
            }
            piece.windUp();
            hitAt = piece.tickCount + WINDUP;
            nextAttack = piece.tickCount + piece.attackInterval();
        } else if (piece.tickCount >= hitAt) {
            // Someone can interpose or leave a threatened square during the animation.
            hitAt = 0;
            var pieces = nearby();
            if (!clear(enemy, pieces)) {
                stop();
                return;
            }
            var second = piece.rank() == QUEEN ? choose(pieces, enemy) : null;
            piece.strike(enemy);
            if (second != null) piece.strike(second);
        }
    }

    @Override
    public void stop() {
        if (enemy != null && piece.getTarget() == enemy) piece.setTarget(null);
        enemy = null;
        hitAt = 0;
    }
}
