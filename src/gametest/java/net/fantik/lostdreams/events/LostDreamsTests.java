package net.fantik.lostdreams.events;

import com.mojang.authlib.GameProfile;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.block.custom.DreamGeneratorBlock;
import net.fantik.lostdreams.block.custom.DreamGeneratorBlockEntity;
import net.fantik.lostdreams.item.ModCreativeModeTabs;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.world.dimension.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class LostDreamsTests {
    private static final BlockPos CENTER = new BlockPos(2, 1, 2);

    private static ServerPlayer player(ServerLevel level, UUID id) {
        return new ServerPlayer(level.getServer(), level, new GameProfile(id, "TestPlayer"),
                ClientInformation.createDefault());
    }

    @GameTest(template = "empty")
    public static void generatorInventory(GameTestHelper helper) {
        helper.setBlock(CENTER, ModBlocks.DREAM_GENERATOR.get());
        DreamGeneratorBlockEntity generator = helper.getBlockEntity(CENTER);
        generator.setItem(0, new ItemStack(Items.APPLE, 2));
        generator.removeItem(0, 1);
        helper.assertTrue(helper.getBlockState(CENTER).getValue(DreamGeneratorBlock.HAS_RESOURCE),
                "An occupied generator should show its contents");
        generator.clearContent();
        helper.assertTrue(!helper.getBlockState(CENTER).getValue(DreamGeneratorBlock.HAS_RESOURCE),
                "An empty generator should reset without a ticker");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void catcherRange(GameTestHelper helper) {
        helper.setBlock(CENTER, Blocks.CHEST);
        var level = helper.getLevel();
        var pos = helper.absolutePos(CENTER);
        helper.assertTrue(LucidCatcherHandler.getBlockEntitiesInRange(level, pos.west(48)).contains(pos),
                "Catcher must include the boundary");
        helper.assertTrue(!LucidCatcherHandler.getBlockEntitiesInRange(level, pos.west(48).above()).contains(pos),
                "Catcher must exclude positions outside the sphere");
        helper.setBlock(CENTER, Blocks.AIR);
        helper.assertTrue(!LucidCatcherHandler.getBlockEntitiesInRange(level, pos).contains(pos),
                "Removed chest is still visible");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void vanillaSpawns(GameTestHelper helper) {
        var level = helper.getLevel();
        helper.setBlock(CENTER.below(), Blocks.GRASS_BLOCK);
        helper.runAfterDelay(3, () -> {
            for (var type : List.of(EntityType.SHEEP, EntityType.COW, EntityType.CHICKEN)) {
                helper.assertTrue(SpawnPlacements.checkSpawnRules(type, level, MobSpawnType.NATURAL,
                        helper.absolutePos(CENTER), level.random), "Vanilla spawn blocked for " + type);
            }
            helper.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void dimensionBounds(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (var key : List.of(SkyBlockDimension.SKYBLOCK_KEY, ApartmentsDimension.APARTMENTS_KEY,
                SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY, ChessDimension.CHESS_KEY, RetrowaveDimension.KEY, NullZoneDimension.NULL_ZONE_KEY)) {
            ServerLevel level = server.getLevel(key);
            helper.assertTrue(level != null, "Missing dimension " + key);
            var generator = level.getChunkSource().getGenerator();
            helper.assertTrue(generator.getMinY() == level.getMinBuildHeight(), "minY mismatch " + key);
            helper.assertTrue(generator.getGenDepth() == level.getHeight(), "height mismatch " + key);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void gravityPreservesBase(GameTestHelper helper) {
        var asteroids = helper.getLevel().getServer().getLevel(SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY);
        var player = player(asteroids, UUID.randomUUID());
        var gravity = player.getAttribute(Attributes.GRAVITY);
        gravity.setBaseValue(0.16);
        SurrealAsteroidsHandler.onLogin(new PlayerEvent.PlayerLoggedInEvent(player));
        SurrealAsteroidsHandler.onLogin(new PlayerEvent.PlayerLoggedInEvent(player));
        helper.assertTrue(gravity.getBaseValue() == 0.16 && Math.abs(gravity.getValue() - 0.01) < 1e-7,
                "Gravity must preserve the base value and apply once");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void preserveIsland(GameTestHelper helper) {
        ServerLevel sky = helper.getLevel().getServer().getLevel(SkyBlockDimension.SKYBLOCK_KEY);
        UUID id = new UUID(0, 1);
        var player = player(sky, id);
        BlockPos base = new BlockPos(235, 80, 35);
        sky.setBlockAndUpdate(base, Blocks.DIAMOND_BLOCK.defaultBlockState());
        var first = SkyBlockIslandGenerator.getOrCreateLanding(sky, player);
        helper.assertTrue(first.isPresent() && sky.isEmptyBlock(first.get()) && sky.isEmptyBlock(first.get().above()),
                "No safe island landing");
        helper.assertTrue(sky.getBlockState(base).is(Blocks.DIAMOND_BLOCK), "Legacy island was overwritten");
        sky.setBlockAndUpdate(base, Blocks.AIR.defaultBlockState());
        var rescue = SkyBlockIslandGenerator.getOrCreateLanding(sky, player);
        helper.assertTrue(rescue.isPresent() && net.fantik.lostdreams.util.DreamLanding.safe(sky, rescue.get()),
                "No safe return after the island was mined");
        helper.assertTrue(sky.isEmptyBlock(base), "Returning to a mined island regenerated it");
        var other = player(sky, new UUID(1, 0));
        var second = SkyBlockIslandGenerator.getOrCreateLanding(sky, other);
        helper.assertTrue(second.isPresent() && second.get().distSqr(base) > 10000,
                "Players with equal UUID hashes must not share an island");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void sleepingVillager(GameTestHelper helper) {
        var level = helper.getLevel();
        var bed = helper.absolutePos(CENTER.above());
        var foot = Blocks.RED_BED.defaultBlockState();
        var head = foot.setValue(net.minecraft.world.level.block.BedBlock.PART,
                net.minecraft.world.level.block.state.properties.BedPart.HEAD);
        helper.setBlock(CENTER, ModBlocks.DREAM_GENERATOR.get());
        level.setBlock(bed, foot, 18);
        var pillow = bed.relative(foot.getValue(net.minecraft.world.level.block.BedBlock.FACING));
        level.setBlock(pillow, head, 18);
        var villager = helper.spawn(EntityType.VILLAGER, CENTER.above(2));
        villager.startSleeping(pillow);
        ModEvents.onSleepFinished(new net.neoforged.neoforge.event.level.SleepFinishedTimeEvent(level, 24000, 0));
        DreamGeneratorBlockEntity generator = helper.getBlockEntity(CENTER);
        helper.assertTrue(!generator.isEmpty(), "Sleeping villager missed the generator under the foot of the bed");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void creativeTabsIncludeAllBlocks(GameTestHelper helper) {
        var level = helper.getLevel();
        var params = new CreativeModeTab.ItemDisplayParameters(level.enabledFeatures(), true, level.registryAccess());
        var blocks = ModCreativeModeTabs.DREAM_BLOCK_TAB.get();
        blocks.buildContents(params);
        var shown = blocks.getDisplayItems().stream().map(ItemStack::getItem).toList();
        for (var block : ModBlocks.BLOCKS.getEntries()) {
            var item = block.get().asItem();
            if (item != Items.AIR) helper.assertTrue(shown.contains(item), "Missing block " + block.getId());
        }
        helper.assertTrue(shown.stream().distinct().count() == shown.size(), "Duplicate block in tab");
        var items = ModCreativeModeTabs.DREAM_ITEMS_TAB.get();
        items.buildContents(params);
        helper.assertTrue(items.getDisplayItems().stream().anyMatch(stack -> stack.is(ModItems.STRANGE_PILLOW.get())),
                "Missing strange pillow");
        helper.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void strangePillowWakeUp(GameTestHelper helper) {
        checkDream(helper, false);
    }

    @GameTest(template = "empty", batch = "retrowave_sleep", timeoutTicks = 200)
    public static void strangePillowToRetrowave(GameTestHelper helper) {
        checkDream(helper, true);
    }

    private static void checkDream(GameTestHelper helper, boolean fromChess) {
        var level = fromChess ? helper.getLevel().getServer().getLevel(ChessDimension.CHESS_KEY) : helper.getLevel();
        var foot = fromChess ? new BlockPos(-92, 257, -87) : helper.absolutePos(CENTER.above());
        var head = foot.north();
        var bed = Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.NORTH);
        level.setBlock(foot.below(), Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(head.below(), Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(foot, bed.setValue(BedBlock.PART, BedPart.FOOT), 18);
        level.setBlock(head, bed.setValue(BedBlock.PART, BedPart.HEAD), 18);
        var player = helper.makeMockServerPlayerInLevel();
        if (fromChess) player.teleportTo(level, foot.getX() + 1.5, foot.getY(), foot.getZ() + 0.5, 0, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.STRANGE_PILLOW.get()));
        player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(foot), Direction.UP, foot, false));
        for (var half : List.of(foot, head)) {
            var data = level.getBlockEntity(half).getPersistentData();
            helper.assertTrue(SleepEventHandler.CURSE_TYPE_STRANGE.equals(data.getString(SleepEventHandler.CURSE_TAG)),
                    "Missing pillow on bed half " + half);
        }
        helper.assertTrue(player.getMainHandItem().getCount() == 1, "Creative pillow consumed");
        player.startSleeping(head);
        // Exercise the successful branch of the Strange Pillow through the wake-up event.
        player.getRandom().setSeed(42L);
        player.stopSleepInBed(false, false);
        helper.runAfterDelay(6, () -> {
            try {
                helper.assertTrue(RetrowaveDimension.isRetrowave(player.level()) || (!fromChess && ChessDimension.isChessDim(player.level())),
                        "Wrong tier two dream destination");
                var feet = player.blockPosition();
                helper.assertTrue(!player.isSleeping() && player.level().isEmptyBlock(feet)
                        && player.level().isEmptyBlock(feet.above())
                        && player.level().getBlockState(feet.below()).isFaceSturdy(player.level(), feet.below(), Direction.UP),
                        "Unsafe dream landing at " + feet);
            } finally {
                level.getServer().getPlayerList().remove(player);
                if (fromChess) {
                    for (var pos : List.of(foot, head, foot.below(), head.below())) level.removeBlock(pos, false);
                }
            }
            helper.succeed();
        });
    }
}
