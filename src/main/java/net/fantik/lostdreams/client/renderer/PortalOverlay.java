package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.PortalProcessor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.io.IOException;

@EventBusSubscriber(modid = LostDreams.MOD_ID, value = Dist.CLIENT)
public final class PortalOverlay {
    private static ShaderInstance shader;
    private static int style = -1;
    private static int startTick;
    private static int arrivalTicks;

    private PortalOverlay() {}

    public static void registerShader(RegisterShadersEvent event) {
        try {
            var id = ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "portal_overlay");
            event.registerShader(new ShaderInstance(event.getResourceProvider(), id, DefaultVertexFormat.POSITION_TEX),
                    loaded -> shader = loaded);
        } catch (IOException | RuntimeException e) {
            shader = null;
            LostDreams.LOGGER.error("Cannot load portal overlay, using the vanilla effect", e);
        }
    }

    // Match the actual portal on both trips, including mixed frames and adjacent portals.
    private static int styleOf(PortalProcessor portal) {
        if (portal.isSamePortal(ModBlocks.NULL_ZONE_PORTAL.get())) return 0;
        if (portal.isSamePortal(ModBlocks.ASTEROID_PORTAL.get())) return 1;
        if (portal.isSamePortal(ModBlocks.SKYBLOCK_PORTAL.get())) return 2;
        if (portal.isSamePortal(ModBlocks.GIGA_APARTMENTS_PORTAL.get())) return 3;
        if (portal.isSamePortal(ModBlocks.CHESS_PORTAL.get())) return 4;
        if (portal.isSamePortal(ModBlocks.RETROWAVE_PORTAL.get())) return 5;
        return -1;
    }

    @SubscribeEvent
    public static void onRespawn(ClientPlayerNetworkEvent.Clone event) {
        var old = event.getOldPlayer();
        arrivalTicks = 0;
        if (old.level() == event.getNewPlayer().level() || old.portalProcess == null) return;
        if (!old.portalProcess.isInsidePortalThisTick() && old.spinningEffectIntensity == 0) return;

        // A creative-mode trip can finish before the first visible frame. Give it a short
        // fade on arrival without changing the player's camera or the server timer.
        style = styleOf(old.portalProcess);
        if (style >= 0 && old.spinningEffectIntensity < 0.7F) {
            startTick = Minecraft.getInstance().gui.getGuiTicks();
            arrivalTicks = 14;
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        var player = mc.player;
        if (player != null && player.portalProcess == null && arrivalTicks > 0) {
            if (!mc.isPaused() && !(mc.screen instanceof ReceivingLevelScreen)) --arrivalTicks;
            return;
        }
        arrivalTicks = 0;
        if (player == null || (player.spinningEffectIntensity == 0 && player.oSpinningEffectIntensity == 0)) {
            style = -1;
            return;
        }
        // On dimension change the new local player inherits the fading intensity, but no portal processor.
        if (player.portalProcess != null) {
            int next = styleOf(player.portalProcess);
            if (style != next) startTick = mc.gui.getGuiTicks();
            style = next;
        }
    }

    public static boolean render(GuiGraphics graphics, float progress) {
        if (style < 0 || shader == null) return false;
        if (arrivalTicks == 0) draw(graphics, progress);
        return true;
    }

    public static void renderArrival(GuiGraphics graphics, float partialTick) {
        if (arrivalTicks > 0 && shader != null) draw(graphics, (arrivalTicks - partialTick) * 0.05F);
    }

    private static void draw(GuiGraphics graphics, float progress) {
        var mc = Minecraft.getInstance();
        float ticks = mc.gui.getGuiTicks() - startTick + mc.getTimer().getGameTimeDeltaPartialTick(false);
        float motion = mc.options.screenEffectScale().get().floatValue();
        shader.safeGetUniform("Transition").set((float) style, progress, ticks * 0.05F * motion, motion);

        int w = graphics.guiWidth();
        int h = graphics.guiHeight();
        var pose = graphics.pose().last().pose();
        graphics.flush();
        var previous = RenderSystem.getShader();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            RenderSystem.setShader(() -> shader);
            var quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            quad.addVertex(pose, 0, 0, -90).setUv(0, 0);
            quad.addVertex(pose, 0, h, -90).setUv(0, 1);
            quad.addVertex(pose, w, h, -90).setUv(1, 1);
            quad.addVertex(pose, w, 0, -90).setUv(1, 0);
            BufferUploader.drawWithShader(quad.buildOrThrow());
        } finally {
            RenderSystem.setShader(() -> previous);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }
    }
}
