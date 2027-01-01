package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.util.ChessPieces.PieceType;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static net.fantik.lostdreams.util.ChessPieces.PieceType.*;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class ChessMobTests {
    private static ChessPieceEntity piece(ServerLevel level, PieceType rank, boolean white, int x, int y, int z) {
        var entry = ModEntities.CHESS_FIGURES.stream().filter(f -> f.rank() == rank && f.white() == white)
                .findFirst().orElseThrow();
        var entity = entry.type().get().create(level);
        entity.moveTo(x + 0.5, y, z + 0.5, 0, 0);
        entity.setNoGravity(true);
        entity.setNoAi(true);
        entity.setPersistenceRequired();
        level.addFreshEntity(entity);
        return entity;
    }

    @GameTest(template = "empty", batch = "cm_board")
    public static void capturePatterns(GameTestHelper helper) {
        int[] expected = {2, 12, 8, 12, 24, 8};
        for (var rank : PieceType.values()) {
            for (boolean white : List.of(false, true)) {
                int count = 0;
                for (int dx = -5; dx <= 5; dx++) {
                    for (int dz = -5; dz <= 5; dz++) {
                        if (ChessAttackGoal.threatens(rank, white, dx, dz)) count++;
                    }
                }
                helper.assertTrue(count == expected[rank.ordinal()] && !ChessAttackGoal.threatens(rank, white, 0, 0),
                        "Bad capture pattern for " + rank);
            }
        }
        helper.assertTrue(ChessAttackGoal.threatens(PAWN, true, -1, -1)
                && !ChessAttackGoal.threatens(PAWN, false, -1, -1)
                && ChessAttackGoal.threatens(PAWN, false, 1, 1)
                && !ChessAttackGoal.threatens(PAWN, true, 1, 1), "Pawns face the wrong way");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "cm_board", timeoutTicks = 300)
    public static void armiesAndLoot(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(ChessDimension.CHESS_KEY);
        var generator = level.getChunkSource().getGenerator();
        var origin = new BlockPos(0, 65, 0);
        var pool = generator.getMobsAt(level.getBiome(origin), level.structureManager(), MobCategory.MONSTER, origin);
        helper.assertTrue(pool.unwrap().size() == 12 && ModItems.CHESS_EGGS.size() == 12, "Incomplete army");
        BlockPos landing = null;
        for (int x = -16; x <= 16 && landing == null; x++) {
            var column = new BlockPos(x, 65, 1);
            level.getChunkAt(column);
            var pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            if (SpawnPlacements.checkSpawnRules(ModEntities.CHESS_FIGURES.getFirst().type().get(), level,
                    MobSpawnType.NATURAL, pos, level.random)) landing = pos;
        }
        helper.assertTrue(landing != null, "No valid terrace found");
        for (var entry : ModEntities.CHESS_FIGURES) {
            var type = entry.type().get();
            helper.assertTrue(pool.unwrap().stream().anyMatch(e -> e.type == type), "Missing " + entry.id());
            var entity = type.create(level);
            entity.moveTo(landing.getX() + 0.5, landing.getY(), landing.getZ() + 0.5, 0, 0);
            helper.assertTrue(SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, landing, level.random)
                    && entity.checkSpawnRules(level, MobSpawnType.NATURAL)
                    && !SpawnPlacements.checkSpawnRules(type, helper.getLevel(), MobSpawnType.NATURAL, landing, level.random)
                    && !SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL, landing.below(30), level.random),
                    "Spawn check failed for " + entry.id());
            if (entry.rank() != KING) continue;
            var table = level.getServer().reloadableRegistries().getLootTable(type.getDefaultLootTable());
            var params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, entity)
                    .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                    .withParameter(LootContextParams.ORIGIN, entity.position()).create(LootContextParamSets.ENTITY);
            var drops = table.getRandomItems(params);
            helper.assertTrue(drops.size() == 1 && drops.getFirst().is(ModItems.KINGS_HEART.get())
                    && drops.getFirst().getCount() == 1, "Missing heart from " + entry.id());
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "cm_interpose")
    public static void blockedFileAndKnight(GameTestHelper helper) {
        var level = helper.getLevel();
        var rook = piece(level, ROOK, true, -5, 95, 4);
        var king = piece(level, KING, false, 14, 95, 4);
        var screen = piece(level, PAWN, true, 6, 95, 8);
        var knight = piece(level, KNIGHT, true, -5, 95, -5);
        var wall = new BlockPos(3, 96, 4);
        try {
            helper.assertFalse(new ChessAttackGoal(rook).canUse(), "Rook shot through an occupied square");
            helper.assertTrue(new ChessAttackGoal(knight).canUse(), "Knight could not jump over another piece");
            screen.discard();
            level.setBlock(wall, Blocks.STONE.defaultBlockState(), 2);
            helper.assertFalse(new ChessAttackGoal(rook).canUse(), "Rook saw through a wall");
            level.removeBlock(wall, false);
            var attack = new ChessAttackGoal(rook);
            helper.assertTrue(attack.canUse(), "Open file rejected across coordinate zero");
            attack.start();
            attack.tick();
            var late = piece(level, BISHOP, true, 5, 95, 2);
            try {
                rook.tickCount += 8;
                attack.tick();
                helper.assertTrue(king.getHealth() == king.getMaxHealth(), "Late interposition was ignored");
            } finally {
                late.discard();
            }
        } finally {
            level.removeBlock(wall, false);
            for (var e : List.of(rook, king, screen, knight)) e.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "cm_effects")
    public static void pieceSkills(GameTestHelper helper) {
        var level = helper.getLevel();
        var knight = piece(level, KNIGHT, true, 4, 102, 4);
        var bishop = piece(level, BISHOP, true, 13, 102, 4);
        var pawn = piece(level, PAWN, true, 4, 102, 13);
        var twin = piece(level, PAWN, true, 2, 102, 12);
        var king = piece(level, KING, true, 4, 102, 2);
        var enemy = piece(level, KING, false, 22, 102, 13);
        try {
            helper.assertFalse(king.strike(twin), "Friendly fire");
            knight.setHealth(10);
            knight.strike(enemy);
            helper.assertTrue(enemy.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Missing knight slow");
            enemy.invulnerableTime = 0;
            bishop.strike(enemy);
            helper.assertTrue(knight.getHealth() == 14, "Bishop did not heal");
            enemy.invulnerableTime = 0;
            pawn.strike(enemy);
            helper.assertTrue(pawn.hasEffect(MobEffects.DAMAGE_RESISTANCE), "Pawn formation inactive");
            enemy.invulnerableTime = 0;
            king.strike(enemy);
            helper.assertTrue(knight.hasEffect(MobEffects.DAMAGE_RESISTANCE), "King did not protect ally");
        } finally {
            for (var e : List.of(knight, bishop, pawn, twin, king, enemy)) e.discard();
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "cm_duel", timeoutTicks = 200)
    public static void queenChoosesTwoTargets(GameTestHelper helper) {
        var level = helper.getLevel();
        var pos = helper.absolutePos(BlockPos.ZERO);
        int x = Math.floorDiv(pos.getX(), 9) * 9 + 4;
        int z = Math.floorDiv(pos.getZ(), 9) * 9 + 4;
        var queen = piece(level, QUEEN, true, x, 98, z);
        var line = piece(level, KING, false, x - 9, 98, z);
        var diagonal = piece(level, KING, false, x + 9, 98, z + 9);
        var safe = piece(level, KING, false, x + 18, 98, z - 9);
        queen.setNoAi(false);
        helper.runAfterDelay(32, () -> {
            try {
                helper.assertTrue(line.getHealth() < line.getMaxHealth() && diagonal.getHealth() < diagonal.getMaxHealth()
                        && safe.getHealth() == safe.getMaxHealth(), "Queen hit the wrong targets");
            } finally {
                for (var e : List.of(queen, line, diagonal, safe)) e.discard();
            }
            helper.succeed();
        });
    }
}
