package net.fantik.lostdreams.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.List;

@EventBusSubscriber(
        modid = LostDreams.MOD_ID,
        bus = EventBusSubscriber.Bus.GAME,
        value = Dist.CLIENT)
public class BlockGlowRenderer {

    private static List<AABB> boxes = List.of();
    private static long expiresAt;

    public static void updateGlowingBlocks(List<BlockPos> positions) {
        var level = Minecraft.getInstance().level;
        if (level == null || positions.isEmpty()) {
            boxes = List.of();
            return;
        }
        boxes = positions.stream().map(pos -> new AABB(pos).inflate(0.01)).toList();
        // The server refreshes unchanged lists every 40 ticks.
        expiresAt = level.getGameTime() + 60;
    }

    @SubscribeEvent
    public static void onUnload(LevelEvent.Unload event) {
        if (event.getLevel().isClientSide()) boxes = List.of();
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES)
            return;

        if (boxes.isEmpty()) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.level.getGameTime() >= expiresAt) {
            boxes = List.of();
            return;
        }
        if (!mc.player.isHolding(ModItems.LUCID_CATCHER.get())) return;

        PoseStack poseStack = event.getPoseStack();
        var bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(XRayRenderType.XRAY_LINES);

        var camPos = mc.gameRenderer.getMainCamera().getPosition();

        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);

        // СТАБИЛЬНЫЙ цвет XRAY
        float r = 0.2f;
        float g = 0.8f;
        float b = 1.0f;
        float a = 1.0f;

        for (AABB box : boxes) {
            if (!event.getFrustum().isVisible(box)) continue;
            LevelRenderer.renderLineBox(
                    poseStack, consumer,
                    box.minX, box.minY, box.minZ,
                    box.maxX, box.maxY, box.maxZ,
                    r, g, b, a
            );
        }

        poseStack.popPose();
        bufferSource.endBatch(XRayRenderType.XRAY_LINES);
    }
}
