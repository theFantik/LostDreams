package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = LostDreams.MOD_ID, value = Dist.CLIENT)
public final class ChessTorchGlow {
    private static final Map<Long, List<BlockPos>> LAMPS = new HashMap<>();
    private static VertexBuffer buffer;

    @SubscribeEvent
    public static void load(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof Level level) || !level.isClientSide) return;
        if (!ChessDimension.isChessDim(level)) return;
        var light = ModBlocks.STURDY_TORCH.get();
        var chunk = event.getChunk();
        // findBlocks пропускает секции, в палитре которых нет факелов.
        var positions = new ArrayList<BlockPos>();
        chunk.findBlocks(state -> state.is(light), (pos, state) -> positions.add(pos.immutable()));
        if (positions.isEmpty()) LAMPS.remove(chunk.getPos().toLong());
        else LAMPS.put(chunk.getPos().toLong(), positions);
    }

    @SubscribeEvent
    public static void unload(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide()) LAMPS.remove(event.getChunk().getPos().toLong());
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) return;
        LAMPS.clear();
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }
    }

    private static void halo(BufferBuilder out, Vector3f p, float w, float h, int color) {
        for (int i = 0; i < 4; i++) {
            float x = (i == 0 || i == 3) ? -w : w;
            float y = i < 2 ? -h : h;
            out.addVertex(p.x, p.y, p.z).setColor(color);
            out.addVertex(p.x + x, p.y, p.z).setColor(color & 0x00FFFFFF);
            out.addVertex(p.x, p.y + y, p.z).setColor(color & 0x00FFFFFF);
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LAMPS.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        if (!ChessDimension.isChessDim(level)) return;
        var light = ModBlocks.STURDY_TORCH.get();
        int radius = 88;
        var shader = GameRenderer.getPositionColorShader();
        if (shader == null) return;
        var eye = event.getCamera().getPosition();
        var point = new Vector3f();
        BufferBuilder out = null;
        float time = (level.getGameTime() % 24000 + event.getPartialTick().getGameTimeDeltaPartialTick(false)) * 0.35f;
        for (var lights : LAMPS.values()) {
            // Skip chunks beyond the torch glow radius.
            var first = lights.getFirst();
            if (Math.abs(first.getX() - eye.x) > radius + 16 || Math.abs(first.getZ() - eye.z) > radius + 16) continue;
            for (var pos : lights) {
                double distance = pos.distToCenterSqr(eye);
                if (distance > radius * radius || !level.hasChunkAt(pos)
                        || !level.getBlockState(pos).is(light)) continue;
                point.set((float) (pos.getX() + 0.5 - eye.x), (float) (pos.getY() + 0.76 - eye.y),
                        (float) (pos.getZ() + 0.5 - eye.z));
                event.getModelViewMatrix().transformDirection(point);
                if (point.z > -1f) continue;
                if (out == null) out = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
                float size = Math.min(1f, (float) Math.sqrt(distance) / 16f);
                float pulse = size * (1f + 0.12f * (float) Math.sin(time + pos.getX()));
                halo(out, point, 0.95f * pulse, 1.1f * pulse, 0x68FF821B);
                halo(out, point, 0.23f * size, 0.5f * pulse, 0xFFFFD857);
                halo(out, point, 0.15f * size, 0.23f * size, 0xFFFFFFDC);
            }
        }
        if (out == null) return;
        if (buffer == null) buffer = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(org.lwjgl.opengl.GL11.GL_LEQUAL);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        buffer.bind();
        buffer.upload(out.buildOrThrow());
        buffer.drawWithShader(new Matrix4f(), event.getProjectionMatrix(), shader);
        VertexBuffer.unbind();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }
}
