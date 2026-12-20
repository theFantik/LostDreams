package net.fantik.lostdreams.entity;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class StalkerTests {
    private static final BlockPos CENTER = new BlockPos(2, 1, 2);

    private static LucidStalkerEntity boss(GameTestHelper helper) {
        helper.setBlock(CENTER.below(), Blocks.STONE);
        LucidStalkerEntity boss = helper.spawn(ModEntities.LUCID_STALKER.get(), CENTER);
        boss.setNoAi(true);
        return boss;
    }

    @GameTest(template = "empty")
    public static void stalkerEgg(GameTestHelper helper) {
        var boss = boss(helper);
        helper.assertTrue(SpawnEggItem.byId(boss.getType()) == ModItems.LUCID_STALKER_SPAWN_EGG.get(),
                "Stalker egg must resolve to the new boss");
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.assertTrue(boss.getExperienceReward(helper.getLevel(), player) == 100, "Missing boss XP");
        boss.hurt(player.damageSources().playerAttack(player), 1000);
        var drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, boss.getBoundingBox().inflate(1));
        helper.assertTrue(drops.stream().filter(e -> e.getItem().is(ModItems.FIRE_VORTEX.get()))
                .mapToInt(e -> e.getItem().getCount()).sum() == 1, "Expected one Fire Vortex");
        helper.assertTrue(boss.getMaxHealth() == 240 && boss.isPersistenceRequired(), "Boss attributes or persistence");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void spikeUnderRoof(GameTestHelper helper) {
        var boss = boss(helper);
        var target = helper.makeMockPlayer(GameType.SURVIVAL);
        target.setPos(boss.position());
        helper.setBlock(CENTER.above(3), Blocks.STONE);
        var level = helper.getLevel();
        StalkerSpellEntity.rain(level, boss, target);
        var spells = level.getEntitiesOfClass(StalkerSpellEntity.class, boss.getBoundingBox().inflate(0.1));
        helper.assertTrue(spells.size() == 1 && !spells.getFirst().isWave(), "Expected the central spike");
        var spike = spells.getFirst();
        helper.assertTrue(spike.height() > 2.8 && spike.height() <= 3, "Spike must begin below the ceiling");
        helper.runAfterDelay(StalkerSpellEntity.IMPACT - 3, () ->
                helper.assertTrue(spike.isAlive(), "The warning vanished before impact"));
        helper.runAfterDelay(StalkerSpellEntity.IMPACT + 12, () -> {
            helper.assertTrue(spike.isRemoved(), "The spike must expire");
            helper.assertBlockPresent(Blocks.STONE, CENTER.below());
            helper.assertBlockPresent(Blocks.STONE, CENTER.above(3));
            boss.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void cancelStalkerWave(GameTestHelper helper) {
        var boss = boss(helper);
        var target = helper.makeMockPlayer(GameType.SURVIVAL);
        target.setPos(boss.position());
        var level = helper.getLevel();
        helper.assertTrue(StalkerSpellEntity.wave(level, boss, target), "Wave should find the floor");
        var wave = level.getEntitiesOfClass(StalkerSpellEntity.class, boss.getBoundingBox()).getFirst();
        helper.assertTrue(wave.isWave(), "Expected a wave");
        boss.discard();
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(wave.isRemoved(), "A removed boss cannot keep attacking");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "sanctum", skyAccess = true)
    public static void altarCost(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var pos = helper.absolutePos(CENTER);
        helper.assertTrue(level.getEntitiesOfClass(LucidStalkerEntity.class, new AABB(pos).inflate(48),
                LucidStalkerEntity::isAlive).isEmpty(), "Another test left a living boss near the altar");
        var altar = ModBlocks.LUCID_ALTAR.get().defaultBlockState();
        level.setBlock(pos, altar, 2);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var essence = ModItems.LUCID_ESSENCE.get();
        var inventory = player.getInventory();
        inventory.setItem(0, new ItemStack(essence, 7));
        altar.useWithoutItem(level, player, hit);
        helper.assertTrue(inventory.countItem(essence) == 7, "Failed payment took essence");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(essence, 15));
        helper.setBlock(CENTER.above(3), Blocks.STONE);
        altar.useWithoutItem(level, player, hit);
        helper.assertTrue(inventory.countItem(essence) == 22, "Blocked spawn took essence");
        helper.setBlock(CENTER.above(3), Blocks.AIR);
        altar.useWithoutItem(level, player, hit);
        altar.useWithoutItem(level, player, hit);
        var bosses = level.getEntitiesOfClass(LucidStalkerEntity.class, new AABB(pos).inflate(6));
        helper.assertTrue(bosses.size() == 1 && inventory.countItem(essence) == 12,
                "Expected one spawn and one payment, got " + bosses.size() + " bosses and " + inventory.countItem(essence));
        bosses.getFirst().discard();
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sanctumChest(GameTestHelper helper) {
        var level = helper.getLevel();
        var table = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE,
                ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "chests/lucid_sanctum")));
        var params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO)
                .create(LootContextParamSets.CHEST);
        int minBooks = 2, maxBooks = 0, minGems = 2, maxGems = 0;
        for (int seed = 1; seed <= 128; seed++) {
            int enchanted = 0, gems = 0, books = 0, feathers = 0, zircon = 0;
            for (var stack : table.getRandomItems(params, seed)) {
                int n = stack.getCount();
                if (stack.is(Items.ENCHANTED_BOOK)) enchanted += n;
                else if (stack.is(Items.DIAMOND_BLOCK) || stack.is(Items.EMERALD_BLOCK)) gems += n;
                else if (stack.is(Items.BOOK)) books += n;
                else if (stack.is(ModBlocks.FEATHER_BLOCK.asItem())) feathers += n;
                else if (stack.is(ModItems.ZIRCON.get())) zircon += n;
                else helper.fail("Unexpected treasure " + stack);
            }
            minBooks = Math.min(minBooks, enchanted);
            maxBooks = Math.max(maxBooks, enchanted);
            minGems = Math.min(minGems, gems);
            maxGems = Math.max(maxGems, gems);
            helper.assertTrue(books >= 5 && books <= 15 && feathers >= 1 && feathers <= 3 && zircon >= 1 && zircon <= 15,
                    "Invalid chest at seed " + seed);
        }
        helper.assertTrue(minBooks == 0 && maxBooks == 2 && minGems == 0 && maxGems == 2, "Optional loot range");
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "vortex")
    public static void playerWave(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var vortex = ModItems.FIRE_VORTEX.get();
        helper.setBlock(CENTER.below(), Blocks.STONE);
        helper.setBlock(CENTER.east().below(), Blocks.STONE);
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(CENTER)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(vortex));
        var mob = helper.spawn(EntityType.COW, CENTER.east());
        mob.setNoAi(true);
        player.setShiftKeyDown(true);
        vortex.use(level, player, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        helper.assertTrue(player.getCooldowns().isOnCooldown(vortex), "Missing cooldown");
        helper.assertTrue(!vortex.use(level, player, InteractionHand.MAIN_HAND).getResult().consumesAction(),
                "Cooldown must be shared");
        helper.runAfterDelay(StalkerSpellEntity.CHARGE + 5, () -> {
            helper.assertTrue(mob.getHealth() < mob.getMaxHealth() && !player.isOnFire(), "Player wave missed");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "ledge")
    public static void waveOverLedge(GameTestHelper helper) {
        var level = helper.getLevel();
        var ledge = CENTER.above();
        helper.setBlock(CENTER, Blocks.STONE);
        helper.setBlock(CENTER.east().below(), Blocks.STONE);
        helper.setBlock(CENTER.west().below(), Blocks.STONE);
        helper.setBlock(CENTER.west().above(), Blocks.STONE);
        var boss = helper.spawn(ModEntities.LUCID_STALKER.get(), ledge);
        boss.setNoAi(true);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(helper.absolutePos(CENTER.east())));
        var below = helper.spawn(EntityType.CHICKEN, CENTER.east());
        var protectedMob = helper.spawn(EntityType.CHICKEN, CENTER.west());
        below.setNoAi(true);
        protectedMob.setNoAi(true);
        helper.assertTrue(StalkerSpellEntity.wave(level, boss, player), "Wave must start on raised ground");
        helper.runAfterDelay(StalkerSpellEntity.CHARGE + 6, () -> {
            helper.assertTrue(!below.isAlive(), "Wave missed a short mob one block below the ledge");
            helper.assertTrue(protectedMob.isAlive(), "Wave hit a mob through a solid block");
            boss.discard();
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "mount")
    public static void zirconAvoidance(GameTestHelper helper) {
        var level = helper.getLevel();
        var fire = ModBlocks.ZIRCON_CAMPFIRE.get().defaultBlockState();
        for (int x = 0; x < 5; x++) helper.setBlock(new BlockPos(x, 0, 2), Blocks.STONE);
        helper.setBlock(CENTER, fire);
        var bug = helper.spawn(ModEntities.NULL_BUG.get(), CENTER.east());
        var wisp = helper.spawn(ModEntities.LUCID_WASTE.get(), CENTER.west().above());
        var center = Vec3.atCenterOf(helper.absolutePos(CENTER));
        helper.runAfterDelay(12, () -> {
            helper.assertTrue(bug.position().distanceTo(center) > 1.6 && wisp.position().distanceTo(center) > 1.6,
                    "Both enemies must retreat from an empty lit campfire");
            helper.setBlock(CENTER, fire.setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
            helper.assertTrue(!bug.avoidCampfire.canUse() && !wisp.avoidCampfire.canUse(), "Extinguished fire repelled enemies");
            helper.succeed();
        });
    }

    @GameTest(template = "empty", batch = "campfire")
    public static void navigateAroundCampfireObstacle(GameTestHelper helper) {
        for (var pos : BlockPos.betweenClosed(0, 0, 0, 4, 0, 4)) helper.setBlock(pos, Blocks.STONE);
        for (var pos : BlockPos.betweenClosed(3, 1, 1, 3, 4, 3)) helper.setBlock(pos, Blocks.STONE);
        helper.setBlock(CENTER.west(), ModBlocks.ZIRCON_CAMPFIRE.get());
        var bug = helper.spawn(ModEntities.NULL_BUG.get(), CENTER);
        var wisp = helper.spawn(ModEntities.LUCID_WASTE.get(), CENTER.above(2));
        var start = Vec3.atBottomCenterOf(helper.absolutePos(CENTER));
        helper.succeedWhen(() -> {
            helper.assertTrue(bug.getX() > start.x + 1.5 || Math.abs(bug.getZ() - start.z) > 1.5,
                    "Bug did not go around the wall");
            helper.assertTrue(wisp.getX() > start.x + 1.5 || Math.abs(wisp.getZ() - start.z) > 1.5
                            || wisp.getY() > start.y + 3.5,
                    "Wisp did not fly around or over the wall");
        });
    }

    @GameTest(template = "empty")
    public static void movingMeteorDismount(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        var meteor = helper.spawn(ModEntities.METEOR_MOUNT.get(), CENTER.above(3));
        try {
            helper.assertTrue(player.startRiding(meteor), "Cannot board moving meteor");
            player.setKnownMovement(new Vec3(0.55, 0, 0.15));
            player.stopRiding();
            var start = meteor.position();
            meteor.tick();
            helper.assertTrue(meteor.getX() > start.x + 0.5 && meteor.getY() < start.y && meteor.getZ() > start.z,
                    "Flying meteor must keep momentum and start falling");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void meteorDismount(GameTestHelper helper) {
        var rider = helper.makeMockPlayer(GameType.SURVIVAL);
        var mount = helper.spawn(ModEntities.METEOR_MOUNT.get(), CENTER.above(2));
        helper.assertTrue(rider.startRiding(mount), "Failed to mount");
        helper.assertTrue(mount.isNoGravity(), "Flight must be allowed while mounted");
        rider.stopRiding();
        double y = mount.getY();
        helper.runAfterDelay(4, () -> {
            helper.assertTrue(!mount.isNoGravity() && mount.getY() < y, "Empty meteor did not start falling on the server");
            helper.succeed();
        });
    }
}
