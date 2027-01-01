package net.fantik.lostdreams.client;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.item.DreamKnowledge;
import net.fantik.lostdreams.item.ModItems;
import net.fantik.lostdreams.world.dimension.NullZoneDimension;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DreamKnowledgeTests {
    private static boolean lists(DreamGuide guide, ItemLike item) {
        return guide.chapters().getLast().pages().stream().anyMatch(p -> p.icon().is(item.asItem()));
    }

    @GameTest(template = "empty", batch = "knowledge", timeoutTicks = 300)
    public static void personalDiscoveries(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockServerPlayerInLevel();
        try {
            var start = new DreamGuide(level, DreamKnowledge.read(player));
            helper.assertTrue(start.chapters().size() == 4 && lists(start, ModItems.PILLOW)
                    && !lists(start, ModItems.NULL_PILLOW) && !lists(start, ModBlocks.RETROWAVE_PORTAL),
                    "Unvisited worlds revealed in the starter guide");
            var zone = level.getServer().getLevel(NullZoneDimension.NULL_ZONE_KEY);
            player.teleportTo(zone, 10.5, 115, 10.5, 0, 0);
            var first = new DreamGuide(zone, DreamKnowledge.read(player));
            helper.assertTrue(first.knowledge().count() == 1 && lists(first, ModItems.NULL_PILLOW)
                    && lists(first, ModBlocks.NULL_ZONE_PORTAL) && !lists(first, ModBlocks.CHESS_PORTAL)
                    && !lists(first, ModItems.STRANGE_PILLOW), "Null discovery did not unlock only its own content");
            var retro = level.getServer().getLevel(RetrowaveDimension.KEY);
            player.teleportTo(retro, 10.5, 115, 10.5, 0, 0);
            player.teleportTo(level, 10.5, 115, 10.5, 0, 0);
            var home = new DreamGuide(level, DreamKnowledge.read(player));
            helper.assertTrue(home.knowledge().count() == 2 && lists(home, ModBlocks.RETROWAVE_PORTAL)
                    && lists(home, ModBlocks.NULL_ZONE_PORTAL) && !lists(home, ModBlocks.CHESS_PORTAL),
                    "A return lost or shared a chapter");
        } finally {
            level.getServer().getPlayerList().remove(player);
        }
        var other = helper.makeMockServerPlayerInLevel();
        try {
            helper.assertTrue(DreamKnowledge.read(other).count() == 0, "Leaked world discoveries");
        } finally {
            level.getServer().getPlayerList().remove(other);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", batch = "knowledge")
    public static void bookProgression(GameTestHelper helper) {
        for (int mask = 0; mask < 64; mask++) {
            var guide = new DreamGuide(helper.getLevel(), new DreamKnowledge(mask));
            var chapters = guide.chapters();
            helper.assertTrue(chapters.size() <= 13 && chapters.stream().noneMatch(c -> c.pages().isEmpty()),
                    "Invalid index at " + mask);
            helper.assertTrue(lists(guide, ModBlocks.RETROWAVE_PORTAL) == guide.knowledge().knows(DreamKnowledge.RETROWAVE)
                    && lists(guide, ModBlocks.CHESS_PORTAL) == guide.knowledge().knows(DreamKnowledge.CHESS),
                    "Leaked a tier two ritual at " + mask);
            helper.assertTrue(lists(guide, ModBlocks.RETROWAVE_STONE_FAMILY.brickSlab().get())
                    == guide.knowledge().knows(DreamKnowledge.RETROWAVE)
                    && lists(guide, ModBlocks.SURREAL_BLUE_ROCK_FAMILY.stairs().get())
                    == guide.knowledge().knows(DreamKnowledge.ASTEROIDS), "Incorrect stone unlock at " + mask);
            boolean strange = guide.knowledge().knows(DreamKnowledge.TIER_ONE);
            helper.assertTrue(lists(guide, ModItems.STRANGE_BOUND_THREAD) == strange
                    && lists(guide, ModItems.BLUE_CLAW_SWORD) == strange, "Wrong Strange Pillow recipes at " + mask);
            if (mask == 63) helper.assertTrue(chapters.size() == 13, "Missing chapters");
        }
        helper.succeed();
    }
}
