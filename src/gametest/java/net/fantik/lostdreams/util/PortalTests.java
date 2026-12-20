package net.fantik.lostdreams.util;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(LostDreams.MOD_ID)
@PrefixGameTestTemplate(false)
public class PortalTests {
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
}
