package net.fantik.lostdreams.entity;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import java.util.function.Consumer;
import java.util.ArrayList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class FusedKingTests {
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;

    // Use a real survival inventory. The vanilla GameTest mock is always creative.
    private static final class Arena implements AutoCloseable {
        final ServerPlayer player;
        final ServerLevel level;
        final BlockPos pos;
        final AABB area;
        final EmbeddedChannel channel;

        Arena(GameTestHelper helper) {
            level = helper.getLevel();
            pos = helper.absolutePos(BlockPos.ZERO).above(48);
            area = new AABB(pos).inflate(12, 6, 12);
            for (var block : BlockPos.betweenClosed(pos.offset(-9,-1,-9), pos.offset(9,-1,9))) {
                level.setBlock(block, Blocks.STONE.defaultBlockState(), 2);
            }
            var cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "chess-test"), false);
            var connection = new Connection(PacketFlow.SERVERBOUND);
            channel = new EmbeddedChannel(connection);
            player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(), cookie.clientInformation());
            level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
            player.setGameMode(GameType.SURVIVAL);
            player.teleportTo(pos.getX()+.5, pos.getY(), pos.getZ()+.5);
        }

        <T extends Entity> T spawn(EntityType<T> type, int x, int z) {
            T entity = type.create(level);
            entity.moveTo(player.getX()+x, player.getY(), player.getZ()+z, 0, 0);
            level.addFreshEntity(entity);
            return entity;
        }

        ChessPieceEntity piece(String name, int x) {
            var type = ModEntities.CHESS_FIGURES.stream().filter(f -> f.id().equals(name)).findFirst().orElseThrow();
            return spawn(type.type().get(), x, 0);
        }

        <T extends Entity> List<T> find(Class<T> type) {
            return level.getEntitiesOfClass(type, area);
        }

        @Override public void close() {
            for (var entity : find(Entity.class)) if (entity != player) entity.discard();
            level.getServer().getPlayerList().remove(player);
            channel.finishAndReleaseAll();
            for (var block : BlockPos.betweenClosed(pos.offset(-9,-1,-9), pos.offset(9,-1,9))) {
                level.removeBlock(block, false);
            }
        }
    }

    @GameTest(template = "empty", batch = "fk_deploy")
    public static void guardsAndVolley(GameTestHelper helper) {
        try (Arena arena = new Arena(helper)) {
            var king = arena.spawn(ModEntities.FUSED_CHESS_KING.get(), 0, -7);
            var zombie = arena.spawn(EntityType.ZOMBIE, 3, 1);
            king.setTarget(arena.player);
            for (int i=0; i<100; i++) king.customServerAiStep();
            helper.assertTrue(king.getMaxHealth() == 720 && king.getHealth() == 720, "King health");
            var guards = arena.find(ChessPieceEntity.class);
            helper.assertTrue(guards.size() == 4 && guards.stream().filter(ChessPieceEntity::white).count() == 2, "Both colors must deploy");
            for (var guard : guards) {
                helper.assertTrue(guard.canAttack(arena.player) && !guard.canAttack(king) && !guard.canAttack(zombie)
                        && guards.stream().noneMatch(guard::canAttack) && !guard.shouldDropLoot(), "Royal guard targets");
            }
            helper.assertTrue(arena.find(ChessFireball.class).size() == 1, "First volley");
            arena.find(ChessFireball.class).forEach(Entity::discard);
            guards.forEach(Entity::discard);
            var tag = king.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            tag.putInt("NextMove", 0);
            king.load(tag);
            king.setHealth(king.getMaxHealth()/2);
            king.setTarget(arena.player);
            for (int i=0; i<105; i++) king.customServerAiStep();
            var elite = arena.find(ChessPieceEntity.class);
            helper.assertTrue(elite.size() == 6 && elite.stream().allMatch(p ->
                    p.getAttributeValue(Attributes.ATTACK_DAMAGE) > p.getAttributeBaseValue(Attributes.ATTACK_DAMAGE)), "Elite guards");
            var shots = arena.find(ChessFireball.class);
            helper.assertTrue(shots.size() == 2 && (shots.getFirst().getX()-king.getX()) *
                    (shots.getLast().getX()-king.getX()) < 0, "Second volley must fire from opposite hands");
            king.discard();
            elite.forEach(ChessPieceEntity::tick);
            helper.assertTrue(elite.stream().allMatch(Entity::isRemoved), "Orphaned guards");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fk_spikes")
    public static void markedSquares(GameTestHelper helper) {
        try (Arena arena = new Arena(helper)) {
            var king = arena.spawn(ModEntities.FUSED_CHESS_KING.get(), 0, -7);
            ChessSpike.pattern(arena.level, king, arena.pos, false);
            var spikes = arena.find(ChessSpike.class);
            helper.assertTrue(spikes.size() == 25 && spikes.stream().allMatch(spike ->
                    ((spike.getBlockX() - arena.pos.getX() + spike.getBlockZ() - arena.pos.getZ()) & 1) == 0
                            && spike.getBlockY() == arena.pos.getY() && spike.time(0) == -25), "Wrong checkerboard");
            spikes.forEach(Entity::discard);
            ChessSpike.pattern(arena.level, king, arena.pos, true);
            var fast = arena.find(ChessSpike.class);
            helper.assertTrue(fast.size() == 25 && fast.stream().allMatch(spike -> spike.time(0) == -13), "Rage delay");
            helper.assertTrue(arena.level.getBlockState(arena.pos.below()).is(Blocks.STONE), "Floor altered");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fk_eye")
    public static void wildFusion(GameTestHelper helper) {
        try (Arena a = new Arena(helper)) {
            var eye = new ItemStack(ModItems.CHESS_FUSION_EYE.get());
            a.player.setItemInHand(HAND, eye);
            var first = a.piece("black_knight",-2);
            var second = a.piece("white_pawn",2);
            var wrong = a.piece("black_rook",3);
            var before = first.getMaxHealth();
            a.player.interactOn(first, HAND);
            a.player.interactOn(wrong, HAND);
            helper.assertTrue(eye.getDamageValue()==0 && !first.fused() && wrong.isAlive(), "Same color accepted");
            a.player.interactOn(second, HAND);
            helper.assertTrue(eye.getDamageValue()==2 && first.fused() && first.canAttack(a.player)
                    && first.getMaxHealth() == before*2 && second.isRemoved(), "Wild fusion failed");
            var restored = first.getType().create(a.level);
            restored.load(first.saveWithoutId(new net.minecraft.nbt.CompoundTag()));
            helper.assertTrue(restored instanceof ChessPieceEntity piece && piece.fused() && piece.getMaxHealth()==before*2,
                    "Fusion did not survive save");
            first.hurt(a.level.damageSources().playerAttack(a.player), 500);
            helper.assertTrue(eye.getDamageValue()==0, "Eye was not repaired");
            var drops = a.find(ItemEntity.class);
            helper.assertTrue(drops.size()==1 && drops.stream().allMatch(i -> i.getItem().is(Items.DIAMOND)
                    || i.getItem().is(Items.NETHERITE_INGOT) || i.getItem().is(Items.ENCHANTED_GOLDEN_APPLE)), "Fusion drops");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fk_book")
    public static void summonFuseRecall(GameTestHelper helper) {
        try (Arena a = new Arena(helper)) {
            var book = new ItemStack(ModItems.SUMMONING_GRIMOIRE.get());
            a.player.setItemInHand(HAND, book);
            for (int i=0; i<2; i++) book.use(a.level, a.player, HAND);
            var allies = a.find(ChessPieceEntity.class);
            helper.assertTrue(allies.size()==2 && allies.getFirst().white()!=allies.getLast().white(), "Summon both colors");
            var left = allies.getFirst();
            var right = allies.getLast();
            var types = allies.stream().map(Entity::getType).toList();
            var zombie = a.spawn(EntityType.ZOMBIE, 3, 3);
            var eye = new ItemStack(ModItems.CHESS_FUSION_EYE.get());
            a.player.setItemInHand(HAND, eye);
            a.player.interactOn(left,HAND);
            a.player.interactOn(right,HAND);
            helper.assertTrue(left.fused() && right.isRemoved() && left.belongsTo(a.player)
                    && left.canAttack(zombie) && !left.canAttack(a.player) && !left.shouldDropLoot(), "Bound fusion allegiance");
            helper.assertTrue(left.doHurtTarget(zombie) && zombie.getHealth()<zombie.getMaxHealth(), "Ally did not attack monster");
            a.player.setItemInHand(HAND, book);
            a.player.setShiftKeyDown(true);
            book.use(a.level, a.player, HAND);
            helper.assertTrue(left.isRemoved(), "Recall failed");
            a.player.setShiftKeyDown(false);
            for (int i=0; i<2; i++) book.use(a.level, a.player, HAND);
            var restored = a.find(ChessPieceEntity.class);
            helper.assertTrue(restored.size()==2 && restored.stream().allMatch(p -> !p.fused() && p.belongsTo(a.player)
                    && types.contains(p.getType()) && p.getMaxHealth()==p.getAttributeBaseValue(Attributes.MAX_HEALTH)), "Recall must split pair");
            for (int i=0; i<7; i++) book.use(a.level, a.player, HAND);
            helper.assertTrue(a.find(ChessPieceEntity.class).size()==6, "Roster limit");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "grimoire_assist")
    public static void grimoireAssist(GameTestHelper helper) {
        try (Arena a = new Arena(helper)) {
            var book = new ItemStack(ModItems.SUMMONING_GRIMOIRE.get());
            a.player.setItemInHand(HAND, book);
            book.use(a.level, a.player, HAND);
            var ally = a.find(ChessPieceEntity.class).getFirst();
            var neutral = a.spawn(EntityType.COW, 3, 0);
            var attacker = a.piece("black_bishop", -4);
            helper.assertFalse(ally.canAttack(neutral) || ally.canAttack(attacker), "Unprovoked attack");
            helper.assertTrue(neutral.hurt(a.level.damageSources().playerAttack(a.player), 1), "Owner strike");
            ally.targetSelector.tick();
            helper.assertTrue(ally.getTarget() == neutral && ally.canAttack(neutral), "Owner's target ignored");
            for (int i = 0; i < 61; i++) a.player.tick();
            helper.assertTrue(a.player.hurt(a.level.damageSources().mobAttack(attacker), 2), "Incoming strike");
            ally.targetSelector.tick();
            helper.assertTrue(ally.getTarget() == attacker && ally.canAttack(attacker), "Owner's attacker ignored");
            helper.assertFalse(ally.canAttack(a.player), "Friendly fire");
            attacker.discard();
            ally.targetSelector.tick();
            helper.assertTrue(ally.getTarget() != attacker, "Obsolete attack order");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "grimoire_mount")
    public static void rideAndRecall(GameTestHelper helper) {
        try (Arena a = new Arena(helper)) {
            var guest = new FakePlayer(a.level, new GameProfile(UUID.randomUUID(), "chess-guest"));
            var knight = a.piece("white_knight", 2);
            helper.assertFalse(knight.mobInteract(a.player, HAND).consumesAction(), "Rode a wild knight");
            knight.bindTo(a.player);
            var state = knight.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            knight.load(state);
            helper.assertFalse(knight.mobInteract(guest, HAND).consumesAction(), "Another player's mount");
            var reserve = new net.minecraft.nbt.CompoundTag();
            var entries = new net.minecraft.nbt.ListTag();
            var entry = new net.minecraft.nbt.CompoundTag();
            entry.putString("Piece", "white_knight");
            entry.putUUID("Deployed", knight.getUUID());
            entries.add(entry);
            reserve.put("LostDreamsGrimoire", entries);
            a.player.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, reserve);
            helper.assertTrue(knight.mobInteract(a.player, HAND).consumesAction()
                    && knight.getControllingPassenger() == a.player && knight.canJump(), "Cannot ride owned knight");
            a.player.setYRot(55);
            a.player.zza = 1;
            var input = knight.getRiddenInput(a.player, net.minecraft.world.phys.Vec3.ZERO);
            knight.tickRidden(a.player, input);
            helper.assertTrue(input.z > 0 && knight.getYRot() == 55 && knight.getRiddenSpeed(a.player) > 0, "Steering");
            var book = new ItemStack(ModItems.SUMMONING_GRIMOIRE.get());
            a.player.setItemInHand(HAND, book);
            a.player.setShiftKeyDown(true);
            book.use(a.level, a.player, HAND);
            helper.assertTrue(knight.isRemoved() && !a.player.isPassenger(), "Recall left a rider attached");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "nightmare_drops")
    public static void nightmareDrops(GameTestHelper helper) {
        var home = helper.getLevel();
        for (var level : List.of(home,
                home.getServer().getLevel(net.fantik.lostdreams.world.dimension.ChessDimension.CHESS_KEY),
                home.getServer().getLevel(net.fantik.lostdreams.world.dimension.RetrowaveDimension.KEY),
                home.getServer().getLevel(net.fantik.lostdreams.world.dimension.SkyBlockDimension.SKYBLOCK_KEY))) {
            boolean expected = level != home && !net.fantik.lostdreams.world.dimension.SkyBlockDimension.isSkyBlock(level);
            var point = new BlockPos(20, 157, 20);
            level.getChunkAt(point);
            for (var type : List.of(EntityType.COW, EntityType.ZOMBIE, ModEntities.FUSED_CHESS_KING.get())) {
                var mob = type.create(level);
                mob.moveTo(20.5,157,20.5);
                level.addFreshEntity(mob);
                // Remote chunks do not necessarily track entities yet. Observe the actual spawned items.
                var drops = new ArrayList<ItemEntity>();
                Consumer<EntityJoinLevelEvent> capture = event -> {
                    if (event.getLevel() == level && event.getEntity() instanceof ItemEntity item
                            && item.distanceToSqr(mob) < 9) drops.add(item);
                };
                NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, capture);
                try {
                    mob.hurt(level.damageSources().genericKill(), 10000);
                    helper.assertTrue(mob.isDeadOrDying(), "Fixture mob survived");
                } finally {
                    NeoForge.EVENT_BUS.unregister(capture);
                }
                int total = drops.stream().map(ItemEntity::getItem).filter(s -> s.is(ModItems.NIGHTMARE_ESSENCE.get()))
                        .mapToInt(ItemStack::getCount).sum();
                helper.assertTrue(total == (expected ? 1 : 0), "Essence count " + total + " for " + type + " in " + level.dimension());
                drops.forEach(Entity::discard);
                mob.discard();
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fk_owners")
    public static void separateOwnersAndArmies(GameTestHelper helper) {
        try (Arena a = new Arena(helper)) {
            var guest = new FakePlayer(a.level, new GameProfile(UUID.randomUUID(), "chess-guest"));
            var book = new ItemStack(ModItems.SUMMONING_GRIMOIRE.get());
            a.player.setItemInHand(HAND, book);
            book.use(a.level, a.player, HAND);
            var ally = a.find(ChessPieceEntity.class).getFirst();
            var other = a.piece(ally.white() ? "black_queen" : "white_queen", -1);
            other.bindTo(guest);
            var guard = a.piece(ally.white() ? "black_rook" : "white_rook", 2);
            var boss = a.spawn(ModEntities.FUSED_CHESS_KING.get(), 0, -6);
            guard.enlist(boss, false);
            helper.assertTrue(!ally.canFuse(guest) && !other.canFuse(a.player) && !guard.canFuse(a.player)
                    && ally.canAttack(guard) && !guard.canAttack(ally) && !ally.canAttack(other), "Mixed allegiances");
            double damage = guard.getAttributeValue(Attributes.ATTACK_DAMAGE);
            boss.setHealth(boss.getMaxHealth()/2);
            boss.customServerAiStep();
            helper.assertTrue(guard.getAttributeValue(Attributes.ATTACK_DAMAGE) > damage, "Living guards did not strengthen");
            guest.setItemInHand(HAND, book.copy());
            guest.setShiftKeyDown(true);
            guest.getMainHandItem().use(a.level, guest, HAND);
            helper.assertTrue(ally.isAlive(), "A second player recalled the first army");
            a.player.setShiftKeyDown(true);
            book.use(a.level, a.player, HAND);
            helper.assertTrue(!ally.isAlive() && other.isAlive() && guard.isAlive(), "Recall crossed owners");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fk_depletion")
    public static void exhaustedEye(GameTestHelper helper) {
        try (Arena a = new Arena(helper)) {
            var eye = new ItemStack(ModItems.CHESS_FUSION_EYE.get());
            eye.setDamageValue(eye.getMaxDamage() - 2);
            a.player.setItemInHand(HAND, eye);
            var first = a.piece("white_bishop", -1);
            var partner = a.piece("black_rook", 1);
            a.player.interactOn(first, HAND);
            a.player.interactOn(partner, HAND);
            helper.assertTrue(!eye.isEmpty() && eye.getDamageValue()==eye.getMaxDamage() && first.fused(), "Eye should survive exhaustion");
            var left = a.piece("white_knight", -3);
            var right = a.piece("black_pawn", 3);
            a.player.interactOn(left, HAND);
            a.player.interactOn(right, HAND);
            helper.assertTrue(!left.fused() && right.isAlive(), "Exhausted eye fused again");
            first.hurt(a.level.damageSources().playerAttack(a.player), 500);
            helper.assertTrue(eye.getDamageValue()==eye.getMaxDamage()-2, "Eye failed to recharge");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "fk_rewards")
    public static void rewards(GameTestHelper helper) {
        try (Arena a = new Arena(helper)) {
            var boss = a.spawn(ModEntities.FUSED_CHESS_KING.get(), 0, -5);
            boss.hurt(a.level.damageSources().playerAttack(a.player), 2000);
            var loot = a.find(ItemEntity.class);
            helper.assertTrue(loot.size()==2 && loot.stream().anyMatch(i -> i.getItem().is(ModItems.CHESS_FUSION_EYE.get()))
                    && loot.stream().anyMatch(i -> i.getItem().is(ModItems.SUMMONING_GRIMOIRE.get())), "Missing relics");
        }
        helper.succeed();
    }
}
