package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = LostDreams.MOD_ID, value = Dist.CLIENT)
public final class RetrowaveNodeGlow {
    private static final int RADIUS = 48;
    private static final int CHUNK_RADIUS = (RADIUS + 15) / 16;
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(
            LostDreams.MOD_ID, "textures/misc/retrowave_glow.png");
    private static final Long2ObjectOpenHashMap<Section[]> CACHE = new Long2ObjectOpenHashMap<>();
    private static VertexBuffer buffer;

    private record Section(AABB bounds, List<BlockPos> nodes) {
        static Section collect(LevelChunkSection section, int sx, int sy, int sz) {
            var block = ModBlocks.RETROWAVE_NODE.get();
            int x0 = sx << 4, y0 = sy << 4, z0 = sz << 4;
            var nodes = new ArrayList<BlockPos>();
            if (section.maybeHas(state -> state.is(block))) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                            if (section.getBlockState(x, y, z).is(block)) nodes.add(new BlockPos(x0 + x, y0 + y, z0 + z));
                        }
                    }
                }
            }
            return new Section(new AABB(x0 - 1, y0 - 1, z0 - 1, x0 + 17, y0 + 17, z0 + 17), nodes);
        }
    }

    @SubscribeEvent
    public static void loaded(ChunkEvent.Load event) {
        if (event.getLevel().isClientSide()) CACHE.remove(event.getChunk().getPos().toLong());
    }

    @SubscribeEvent
    public static void unloaded(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide()) CACHE.remove(event.getChunk().getPos().toLong());
    }

    @SubscribeEvent
    public static void clear(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) return;
        CACHE.clear();
        if (buffer != null) {
            buffer.close();
            buffer = null;
        }
    }

    public static void blockChanged(BlockPos pos, BlockState before, BlockState after) {
        var block = ModBlocks.RETROWAVE_NODE.get();
        if (before.is(block) != after.is(block)) CACHE.remove(ChunkPos.asLong(pos));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        // Draw on the terrain target before item pickup particles can change the depth state.
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) return;
        var level = Minecraft.getInstance().level;
        if (!RetrowaveDimension.isRetrowave(level)) return;
        var shader = GameRenderer.getPositionTexColorShader();
        if (shader == null) return;
        var eye = event.getCamera().getPosition();
        var point = new Vector3f();
        float time = (level.getGameTime() % 24000 + event.getPartialTick().getGameTimeDeltaPartialTick(false)) * 0.182f;
        BufferBuilder out = null;
        int minY = Math.max(level.getMinSection(), SectionPos.blockToSectionCoord(eye.y - RADIUS));
        int maxY = Math.min(level.getMaxSection() - 1, SectionPos.blockToSectionCoord(eye.y + RADIUS));
        int cx = SectionPos.blockToSectionCoord(eye.x), cz = SectionPos.blockToSectionCoord(eye.z);
        // Index only nearby vertical sections. Never scan distant cave floors during chunk loading.
        for (int x = cx - CHUNK_RADIUS; x <= cx + CHUNK_RADIUS; x++) {
            for (int z = cz - CHUNK_RADIUS; z <= cz + CHUNK_RADIUS; z++) {
                var chunk = level.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
                if (chunk == null) continue;
                long key = chunk.getPos().toLong();
                var sections = CACHE.get(key);
                if (sections == null) {
                    sections = new Section[level.getSectionsCount()];
                    CACHE.put(key, sections);
                }
                for (int y = minY; y <= maxY; y++) {
                    int index = level.getSectionIndexFromSectionY(y);
                    Section section = sections[index];
                    if (section == null) {
                        section = Section.collect(chunk.getSection(index), x, y, z);
                        sections[index] = section;
                    }
                    if (section.nodes.isEmpty() || section.bounds.distanceToSqr(eye) > RADIUS * RADIUS
                            || !event.getFrustum().isVisible(section.bounds)) continue;
                    for (var pos : section.nodes) {
                        double distance = pos.distToCenterSqr(eye);
                        if (distance > RADIUS * RADIUS) continue;
                        point.set((float) (pos.getX() + 0.5 - eye.x), (float) (pos.getY() + 0.17 - eye.y),
                                (float) (pos.getZ() + 0.5 - eye.z));
                        event.getModelViewMatrix().transformDirection(point);
                        if (point.z > -1) continue;
                        float size = 0.66f + 0.07f * (float) Math.sin(time + pos.getX() * 0.24 + pos.getZ() * 0.13);
                        int color = ((int)(255 * Math.min(1, (RADIUS * RADIUS - distance) / 800)) << 24) | 0xFFFFFF;
                        if (out == null) {
                            out = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
                        }
                        out.addVertex(point.x - size, point.y - size, point.z).setUv(0, 1).setColor(color);
                        out.addVertex(point.x + size, point.y - size, point.z).setUv(1, 1).setColor(color);
                        out.addVertex(point.x + size, point.y + size, point.z).setUv(1, 0).setColor(color);
                        out.addVertex(point.x - size, point.y + size, point.z).setUv(0, 0).setColor(color);
                    }
                }
            }
        }
        if (out == null) return;
        if (buffer == null) buffer = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
        int previous = RenderSystem.getShaderTexture(0);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(org.lwjgl.opengl.GL11.GL_LEQUAL);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        try {
            RenderSystem.setShaderTexture(0, GLOW);
            buffer.bind();
            buffer.upload(out.buildOrThrow());
            buffer.drawWithShader(new Matrix4f(), event.getProjectionMatrix(), shader);
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture(0, previous);
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}
