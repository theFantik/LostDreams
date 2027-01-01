package net.fantik.lostdreams.util;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.block.PortalBlock;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.fantik.lostdreams.world.dimension.SkyBlockDimension;
import net.fantik.lostdreams.world.dimension.SurrealAsteroidsDimension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class PortalTests {
    @GameTest(template = "empty", batch = "neon", timeoutTicks = 300)
    public static void allReturnsOverWater(GameTestHelper helper) {
        for (var definition : PortalRegistry.getAll()) returnOverWater(helper, definition);
        helper.succeed();
    }

    private static void returnOverWater(GameTestHelper helper, PortalDefinition def) {
        var home = helper.getLevel();
        var origin = home.getServer().getLevel(def.getDestination());
        BlockPos entry = PortalTeleporter.createPortal(origin, new BlockPos(-321, 75, -327), def);
        helper.assertTrue(entry != null, "Missing frame for " + def.getDestination());
        var center = entry.atY(180);
        // No solid surface within the entire flat-exit search radius.
        for (var pos : BlockPos.betweenClosed(center.offset(-13, 0, -13), center.offset(14, 6, 13))) {
            helper.assertTrue(home.isEmptyBlock(pos), "Water fixture needs empty space");
        }
        for (var pos : BlockPos.betweenClosed(center.offset(-13, 0, -13), center.offset(14, 0, 13))) {
            home.setBlock(pos, Blocks.WATER.defaultBlockState(), 18);
        }
        var pig = EntityType.PIG.create(origin);
        pig.setPos(Vec3.atBottomCenterOf(entry));
        var trip = PortalTeleporter.destination(origin, pig, entry, def);
        helper.assertTrue(trip != null && trip.newLevel() == home, "Missing trip home");
        var exit = BlockPos.containing(trip.pos());
        helper.assertTrue(home.getBlockState(exit).is(def.getPortalBlock()), "Return did not land in the frame");
        var returning = EntityType.PIG.create(home);
        returning.setPos(trip.pos());
        var back = PortalTeleporter.destination(home, returning, exit, def);
        helper.assertTrue(back != null && back.newLevel() == origin
                && BlockPos.containing(back.pos()).distManhattan(entry) <= 1, "Failed to reuse " + def.getDestination());
        for (int z = -2; z <= 2; z++) {
            var floor = exit.offset(0, -1, z);
            helper.assertTrue(home.getBlockState(floor).is(def.getFrameBlock())
                    && home.getBlockState(floor.below()).is(Blocks.WATER), "Unsafe landing or water overwritten");
        }
        for (var pos : BlockPos.betweenClosed(center.offset(-13, 0, -13), center.offset(14, 6, 13))) {
            if (!home.isEmptyBlock(pos)) home.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        }
        for (var pos : BlockPos.betweenClosed(entry.offset(-1, -1, -2), entry.offset(2, 3, 2))) {
            var state = origin.getBlockState(pos);
            if (state.is(def.getPortalBlock()) || state.is(def.getFrameBlock())) {
                origin.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
            }
        }
    }

    @GameTest(template = "empty", batch = "ceiling_landing")
    public static void landingUnderBuildLimit(GameTestHelper helper) {
        var level = helper.getLevel();
        var center = new BlockPos(-61, level.getMaxBuildHeight() - 1, 97);
        var roof = BlockPos.betweenClosed(center.offset(-25, 0, -25), center.offset(25, 0, 25));
        for (var pos : roof) level.setBlock(pos, Blocks.STONE.defaultBlockState(), 18);
        var def = PortalRegistry.findByPortalBlock(ModBlocks.RETROWAVE_PORTAL.get());
        BlockPos exit = PortalTeleporter.createPortal(level, center, def);
        helper.assertTrue(exit != null && exit.getY() + 3 < center.getY(), "Portal above build limit");
        for (var pos : BlockPos.betweenClosed(exit.offset(-1,-1,-2), exit.offset(2,3,2))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        }
        var feet = DreamLanding.find(level, center).orElseThrow();
        helper.assertTrue(DreamLanding.safe(level, feet) && feet.getY() + 1 < center.getY(), "Unsafe player under roof");
        for (var pos : BlockPos.betweenClosed(feet.offset(-1,-1,-1), feet.offset(1,-1,1))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        }
        for (var pos : roof) {
            helper.assertTrue(level.getBlockState(pos).is(Blocks.STONE), "Damaged roof");
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "dream_landing")
    public static void dryLandingOverWater(GameTestHelper helper) {
        var level = helper.getLevel();
        var center = new BlockPos(138, 175, -132);
        var area = BlockPos.betweenClosed(center.offset(-25, 0, -25), center.offset(25, 0, 25));
        for (var pos : area) level.setBlock(pos, Blocks.WATER.defaultBlockState(), 18);
        BlockPos feet = DreamLanding.find(level, center).orElseThrow();
        helper.assertTrue(DreamLanding.safe(level, feet) && level.getBlockState(feet.below(2)).is(Blocks.WATER),
                "Missing dry platform above water");
        for (var pos : BlockPos.betweenClosed(feet.offset(-1,-1,-1), feet.offset(1,-1,1))) {
            helper.assertTrue(level.getBlockState(pos).is(Blocks.COBBLESTONE), "Incomplete platform");
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        }
        for (var pos : area) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mixedPortalFrames(GameTestHelper helper) {
        checkFrames(helper, ModBlocks.NULL_ZONE_PORTAL.get(), ModItems.ACTIVATED_COAL.get(), ModBlocks.NULL_STONE.get());
        checkFrames(helper, ModBlocks.ASTEROID_PORTAL.get(), ModItems.STRANGE_STAFF.get(), ModBlocks.SURREAL_RED_ROCK.get(),
                ModBlocks.SURREAL_GREEN_ROCK.get(), ModBlocks.SURREAL_YELLOW_ROCK.get(),
                ModBlocks.SURREAL_LIGHTBLUE_ROCK.get(), ModBlocks.SURREAL_PURPLE_ROCK.get(), ModBlocks.SURREAL_BLUE_ROCK.get());
        checkFrames(helper, ModBlocks.SKYBLOCK_PORTAL.get(), ModItems.STRANGE_STAFF.get(), ModBlocks.PINK_KNOWLEDGE_BLOCK.get(),
                ModBlocks.GREEN_KNOWLEDGE_BLOCK.get(), ModBlocks.BLUE_KNOWLEDGE_BLOCK.get());
        checkFrames(helper, ModBlocks.RETROWAVE_PORTAL.get(), ModItems.KINGS_HEART.get(), ModBlocks.RETROWAVE_STONE.get());
        helper.assertTrue(PortalRegistry.findByFrame(ModBlocks.RETROWAVE_GROUND.get()) == null, "Ground is not stone");
        checkFrames(helper, ModBlocks.CHESS_PORTAL.get(), ModItems.KINGS_HEART.get(), ModBlocks.CHESS_BLACK_PART.get(),
                ModBlocks.CHESS_LIGHTGRAY_PART.get(), ModBlocks.CHESS_GRAY_PART.get(), ModBlocks.CHESS_WHITE_PART.get());
        checkFrames(helper, ModBlocks.GIGA_APARTMENTS_PORTAL.get(), ModItems.STRANGE_STAFF.get(), ModBlocks.DUSTY_STONE.get());
        helper.assertTrue(PortalRegistry.findByFrame(ModBlocks.SURREAL_BLUE_RANDOMITE_ORE.get()) == null,
                "Ore should not activate an asteroid frame");
        helper.succeed();
    }

    private static void checkFrames(GameTestHelper helper, Block portal, Item tool, Block... materials) {
        var level = helper.getLevel();
        var def = PortalRegistry.findByPortalBlock(portal);
        for (Block material : materials) {
            helper.assertTrue(PortalRegistry.findByFrame(material) == def, "Wrong frame mapping for " + material);
        }
        var player = helper.makeMockServerPlayerInLevel();
        try {
            BlockPos base = helper.absolutePos(new BlockPos(1, 2, 1));
            for (Direction dir : new Direction[]{Direction.EAST, Direction.SOUTH}) {
                int index = 0;
                for (int i = -1; i <= 2; i++) {
                    for (int y = -1; y <= 3; y++) {
                        boolean edge = i == -1 || i == 2 || y == -1 || y == 3;
                        level.setBlock(base.relative(dir, i).above(y),
                                (edge ? materials[index++ % materials.length] : Blocks.AIR).defaultBlockState(), 18);
                    }
                }
                var hit = new BlockHitResult(Vec3.atCenterOf(base.below()), Direction.UP, base.below(), false);
                var hand = dir == Direction.EAST ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
                player.getAbilities().instabuild = false;
                for (var wrong : new Item[]{Items.FLINT_AND_STEEL, Items.FIRE_CHARGE, ModItems.STRANGE_STAFF.get(),
                        ModItems.ACTIVATED_COAL.get(), ModItems.KINGS_HEART.get()}) {
                    if (wrong == tool) continue;
                    var held = new ItemStack(wrong);
                    player.setItemInHand(hand, held);
                    player.gameMode.useItemOn(player, level, held, hand, hit);
                    helper.assertTrue(!level.getBlockState(base).is(portal), "Opened with " + wrong);
                    if (wrong != Items.FLINT_AND_STEEL && wrong != Items.FIRE_CHARGE) {
                        helper.assertTrue(!held.isEmpty() && held.getDamageValue() == 0, "Spent wrong key");
                    }
                    level.setBlock(base, Blocks.AIR.defaultBlockState(), 18);
                }
                var key = new ItemStack(tool);
                boolean creative = dir == Direction.SOUTH;
                player.getAbilities().instabuild = creative;
                if (!key.isDamageableItem()) key.setCount(2);
                player.setItemInHand(hand, key);
                player.gameMode.useItemOn(player, level, key, hand, hit);
                player.gameMode.useItemOn(player, level, key, hand, hit);
                helper.assertTrue(key.isDamageableItem() ? key.getDamageValue() == (creative ? 0 : 1)
                        : key.getCount() == (creative ? 2 : 1), "Incorrect activation cost for " + tool);
                for (int i = 0; i < 2; i++) {
                    for (int y = 0; y < 3; y++) {
                        var state = level.getBlockState(base.relative(dir, i).above(y));
                        helper.assertTrue(state.is(def.getPortalBlock()) && state.getValue(PortalBlock.AXIS) == dir.getAxis(),
                                "Failed to ignite " + dir.getAxis() + " frame with " + tool);
                    }
                }
                level.setBlockAndUpdate(base.below(), materials[0].defaultBlockState());
                helper.assertTrue(base.equals(PortalTeleporter.findExistingPortal(level, base.above(140), def)),
                        "Did not find the mixed frame across a large Y difference");
                level.setBlockAndUpdate(base.below(), Blocks.STONE.defaultBlockState());
                helper.assertTrue(level.isEmptyBlock(base.relative(dir).above(2)), "Broken frame stayed active");
                // The two frames share a bottom block. Remove the first before testing the other axis.
                for (BlockPos pos : BlockPos.betweenClosed(base.relative(dir, -1).below(), base.relative(dir, 2).above(3))) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
                }
            }
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
    }

    @GameTest(template = "empty")
    public static void newPortalLandings(GameTestHelper helper) {
        var server = helper.getLevel().getServer();
        for (var key : java.util.List.of(ApartmentsDimension.APARTMENTS_KEY, SkyBlockDimension.SKYBLOCK_KEY,
                ChessDimension.CHESS_KEY, RetrowaveDimension.KEY)) {
            var level = server.getLevel(key);
            var def = PortalRegistry.getAll().stream().filter(d -> d.getDestination().equals(key)).findFirst().orElseThrow();
            var near = new BlockPos(8, 172, 8);
            BlockPos exit = PortalTeleporter.findExistingPortal(level, near, def);
            if (exit == null) exit = PortalTeleporter.createPortal(level, near, def);
            helper.assertTrue(exit != null && level.getBlockState(exit).is(def.getPortalBlock()), "Missing exit in " + key);
            helper.assertTrue(def.isFrame(level.getBlockState(exit.below()).getBlock()), "Missing frame floor");
            helper.assertTrue(PortalTeleporter.findExistingPortal(level, near, def) != null, "Unable to find exit from entry height");
            if (SkyBlockDimension.isSkyBlock(level)) {
                helper.assertTrue(level.getBlockState(exit.below().south(2)).isFaceSturdy(level,
                        exit.below().south(2), Direction.UP), "Unsafe skyblock landing");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void asteroidLanding(GameTestHelper helper) {
        var level = helper.getLevel().getServer().getLevel(SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY);
        var def = PortalRegistry.findByPortalBlock(ModBlocks.ASTEROID_PORTAL.get());
        var origin = new BlockPos(8, 288, 8);
        var obstacle = origin.south(2);
        level.setBlockAndUpdate(obstacle, Blocks.CHEST.defaultBlockState());
        var exit = PortalTeleporter.createPortal(level, origin, def);
        helper.assertTrue(exit != null && !origin.equals(exit) && level.getBlockState(obstacle).is(Blocks.CHEST),
                "Landing did not avoid a chest");
        for (BlockPos floor : BlockPos.betweenClosed(exit.offset(-1, -1, -2), exit.offset(2, -1, 2))) {
            helper.assertTrue(level.getBlockState(floor).is(def.getFrameBlock()), "Missing platform at " + floor);
            if (floor.getZ() != exit.getZ()) {
                helper.assertTrue(level.isEmptyBlock(floor.above()) && level.isEmptyBlock(floor.above(2)), "Blocked exit");
            }
        }
        helper.assertTrue(exit.equals(PortalTeleporter.findExistingPortal(level, exit, def)), "Cannot reuse asteroid portal");
        level.removeBlock(obstacle, false);
        for (BlockPos pos : BlockPos.betweenClosed(exit.offset(-1, -1, -2), exit.offset(2, 3, 2))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void portalSearch(GameTestHelper helper) {
        var level = helper.getLevel();
        var def = PortalRegistry.findByPortalBlock(ModBlocks.NULL_ZONE_PORTAL.get());
        BlockPos base = helper.absolutePos(new BlockPos(1, 2, 2));
        for (int x = -1; x <= 2; x++) {
            level.setBlock(base.offset(x, -2, 0), Blocks.STONE.defaultBlockState(), 18);
        }
        helper.assertTrue(PortalTeleporter.isAreaClearForPortal(level, base, 2, 3), "Empty footprint was rejected");
        level.setBlock(base, Blocks.CHEST.defaultBlockState(), 18);
        helper.assertTrue(!PortalTeleporter.isAreaClearForPortal(level, base, 2, 3), "Would overwrite a chest");
        level.setBlock(base.below(), def.getFrameBlock().defaultBlockState(), 18);
        for (int y = 0; y < 3; y++) level.setBlock(base.above(y), def.getPortalBlock().defaultBlockState(), 18);
        var found = PortalTeleporter.findExistingPortal(level, base.above(2).east(12), def);
        helper.assertTrue(base.equals(found), "Expected the bottom of the nearest portal");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void portalDelayAndInterruption(GameTestHelper helper) {
        var level = helper.getLevel();
        var entry = helper.absolutePos(new BlockPos(1, 2, 2));
        var nether = (Portal) Blocks.NETHER_PORTAL;
        for (var def : PortalRegistry.getAll()) {
            var portal = (PortalBlock) def.getPortalBlock();
            var state = portal.defaultBlockState();
            helper.assertTrue(state.is(BlockTags.PORTALS), "Missing portal tag for " + portal);
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            portal.entityInside(state, level, entry, player);
            var process = player.portalProcess;
            helper.assertTrue(process != null && process.getPortalLocalTransition() == Portal.Transition.CONFUSION,
                    "Missing Nether portal effect for " + portal);
            int delay = nether.getPortalTransitionTime(level, player);
            for (int tick = 0; tick < Math.min(8, delay); tick++) {
                portal.entityInside(state, level, entry, player);
                helper.assertTrue(!process.processPortalTeleportation(level, player, true), "Early transfer");
            }
            for (int tick = 0; tick < 2; tick++) {
                helper.assertTrue(!process.processPortalTeleportation(level, player, true), "Transferred outside portal");
            }
            helper.assertTrue(process.hasExpired(), "Leaving the frame did not clear progress");
            for (int tick = 0; tick <= delay; tick++) {
                // A player can touch more than one block of the same portal in a tick.
                portal.entityInside(state, level, entry, player);
                portal.entityInside(state, level, entry.above(), player);
                helper.assertTrue(process.processPortalTeleportation(level, player, true) == (tick == delay),
                        "Survival timing differs from the Nether for " + portal);
            }
            player.getAbilities().invulnerable = true;
            helper.assertTrue(portal.getPortalTransitionTime(level, player) == nether.getPortalTransitionTime(level, player),
                    "Creative delay differs from the Nether");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "portal_travel", timeoutTicks = 300)
    public static void portalCarriesEntities(GameTestHelper helper) {
        var level = helper.getLevel();
        var target = level.getServer().getLevel(SurrealAsteroidsDimension.SURREAL_ASTEROIDS_KEY);
        var def = PortalRegistry.findByPortalBlock(ModBlocks.ASTEROID_PORTAL.get());
        var base = new BlockPos(1, 2, 2);
        for (int x = -1; x <= 2; x++) helper.setBlock(base.offset(x, -2, 0), Blocks.STONE);
        helper.assertTrue(helper.absolutePos(base).equals(PortalTeleporter.createPortal(level, helper.absolutePos(base), def)),
                "Missing entry portal");
        // GameTestServer runs without a tick delay. Generate the exit's neighbours before
        // timing transit, but leave the portal ticket responsible for making entities visible.
        var origin = new net.minecraft.world.level.ChunkPos(helper.absolutePos(base));
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) target.getChunk(origin.x + x, origin.z + z);
        }
        var cow = helper.spawn(EntityType.COW, base);
        cow.setHealth(7);
        var item = helper.spawnItem(Items.DIAMOND, Vec3.atCenterOf(base.east()));
        item.getItem().setCount(3);
        var cart = helper.spawn(EntityType.MINECART, base.above(2));
        var passenger = helper.spawn(EntityType.CHICKEN, base.above(2));
        helper.assertTrue(passenger.startRiding(cart, true), "Unable to seat passenger");
        // The portal ticket loads the destination asynchronously, even with no players in that dimension.
        helper.succeedWhen(() -> {
            var mob = target.getEntity(cow.getUUID());
            var drop = target.getEntity(item.getUUID());
            var vehicle = target.getEntity(cart.getUUID());
            var rider = target.getEntity(passenger.getUUID());
            helper.assertTrue(mob instanceof Cow, "Cow missing at destination, removed=" + cow.isRemoved());
            helper.assertTrue(((Cow) mob).getHealth() == 7, "Cow arrived with " + ((Cow) mob).getHealth() + " HP");
            helper.assertTrue(drop instanceof ItemEntity moved && moved.getItem().is(Items.DIAMOND)
                    && moved.getItem().getCount() == 3, "Dropped stack did not survive transit");
            helper.assertTrue(vehicle != null && rider != null && rider.getVehicle() == vehicle,
                    "Vehicle did not bring its passenger");
            helper.assertTrue(mob.isOnPortalCooldown() && drop.isOnPortalCooldown() && vehicle.isOnPortalCooldown(),
                    "An entity could immediately bounce back");
            for (var entity : java.util.List.of(mob, drop, vehicle, rider)) {
                helper.assertTrue(level.getEntity(entity.getUUID()) == null, "Duplicate in source world");
                entity.discard();
            }
        });
    }
}
