package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.block.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = LostDreams.MOD_ID, value = Dist.CLIENT)
public class NullZoneSkyRenderer {

    private static final ResourceLocation SKY_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "textures/environment/null_zone_sky.png");

    private static final ResourceLocation NULL_ZONE_ID =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "null_zone_dim");

    private static VertexBuffer skyBuffer = null;

    private static VertexBuffer sunset;
    private static BlockPos altar;
    private static float warmth;

    static float sanctumLight() {
        return warmth;
    }

    @SubscribeEvent
    public static void updateSanctum(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || !level.dimension().location().equals(NULL_ZONE_ID)) {
            altar = null;
            warmth = 0;
            return;
        }
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        // The named jigsaw anchor aligns the altar with the start chunk's NW corner.
        // Probe only loaded chunk corners at the template's altar height, twice a second.
        if (level.getGameTime() % 10 == 0) {
            altar = null;
            if (Math.abs(eye.y - 178) < 85) {
                int x = Mth.floor(eye.x) >> 4;
                int z = Mth.floor(eye.z) >> 4;
                var pos = new BlockPos.MutableBlockPos();
                double best = 85 * 85;
                for (int i = x - 5; i <= x + 5; i++) {
                    for (int j = z - 5; j <= z + 5; j++) {
                        pos.set(i << 4, 178, j << 4);
                        double d = pos.distToCenterSqr(eye);
                        if (d < best && level.hasChunk(i, j) && level.getBlockState(pos).is(ModBlocks.LUCID_ALTAR.get())) {
                            altar = pos.immutable();
                            best = d;
                        }
                    }
                }
            }
        }
        float target = altar == null ? 0 : Mth.clamp((85 - (float) Math.sqrt(altar.distToCenterSqr(eye))) / 34, 0, 1);
        warmth = Mth.approach(warmth, target, 0.05F);
    }

    private static void skyPoint(BufferBuilder buffer, double angle, double latitude, int rgb) {
        double r = 40 * Math.cos(latitude);
        buffer.addVertex((float) (r * Math.cos(angle)), (float) (40 * Math.sin(latitude)),
                (float) (r * Math.sin(angle))).setColor(0xFF000000 | rgb);
    }

    private static VertexBuffer buildSunset() {
        var buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        double[] bands = {-Math.PI / 2, -0.35, -0.06, 0.04, 0.22, 0.51, 0.95, Math.PI / 2};
        int[] tones = {0x25131F, 0x893F35, 0xF08245, 0xC65D36, 0x793B32, 0x44222A, 0x281722, 0x170F1C};
        for (int i = 0; i < 48; i++) {
            double a = Math.TAU * i / 48;
            double b = Math.TAU * (i + 1) / 48;
            for (int j = 1; j < bands.length; j++) {
                skyPoint(buffer, a, bands[j - 1], tones[j - 1]);
                skyPoint(buffer, b, bands[j - 1], tones[j - 1]);
                skyPoint(buffer, b, bands[j], tones[j]);
                skyPoint(buffer, a, bands[j], tones[j]);
            }
        }
        var mesh = new VertexBuffer(VertexBuffer.Usage.STATIC);
        mesh.bind();
        mesh.upload(buffer.buildOrThrow());
        VertexBuffer.unbind();
        return mesh;
    }

    private static void buildSky() {
        if (skyBuffer != null) return;

        skyBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

        float s = 100.0F;
        float t = 64.0F; // Тайлинг (как в Энде)

        // Рисуем куб. UV координаты от 0 до t заставляют текстуру повторяться
        // ВЕРХ
        bufferBuilder.addVertex(-s,  s, -s).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex(-s,  s,  s).setUv(0.0F, t);
        bufferBuilder.addVertex( s,  s,  s).setUv(t, t);
        bufferBuilder.addVertex( s,  s, -s).setUv(t, 0.0F);
        // НИЗ
        bufferBuilder.addVertex(-s, -s,  s).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex(-s, -s, -s).setUv(0.0F, t);
        bufferBuilder.addVertex( s, -s, -s).setUv(t, t);
        bufferBuilder.addVertex( s, -s,  s).setUv(t, 0.0F);
        // СЕВЕР
        bufferBuilder.addVertex(-s,  s, -s).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex( s,  s, -s).setUv(t, 0.0F);
        bufferBuilder.addVertex( s, -s, -s).setUv(t, t);
        bufferBuilder.addVertex(-s, -s, -s).setUv(0.0F, t);
        // ЮГ
        bufferBuilder.addVertex( s,  s,  s).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex(-s,  s,  s).setUv(t, 0.0F);
        bufferBuilder.addVertex(-s, -s,  s).setUv(t, t);
        bufferBuilder.addVertex( s, -s,  s).setUv(0.0F, t);
        // ЗАПАД
        bufferBuilder.addVertex(-s,  s,  s).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex(-s,  s, -s).setUv(t, 0.0F);
        bufferBuilder.addVertex(-s, -s, -s).setUv(t, t);
        bufferBuilder.addVertex(-s, -s,  s).setUv(0.0F, t);
        // ВОСТОК
        bufferBuilder.addVertex( s,  s, -s).setUv(0.0F, 0.0F);
        bufferBuilder.addVertex( s,  s,  s).setUv(t, 0.0F);
        bufferBuilder.addVertex( s, -s,  s).setUv(t, t);
        bufferBuilder.addVertex( s, -s, -s).setUv(0.0F, t);

        skyBuffer.bind();
        skyBuffer.upload(bufferBuilder.buildOrThrow());
        VertexBuffer.unbind();
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;

        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;

        if (level == null || !level.dimension().location().equals(NULL_ZONE_ID)) return;

        buildSky();

        // 1. Подготовка стейта (как в примере с астероидами)
        RenderSystem.enableBlend();
        RenderSystem.disableCull();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        FogRenderer.setupNoFog();

        // Устанавливаем текстурный шейдер
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, SKY_TEXTURE);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

        // Настройка повторения текстуры
        RenderSystem.texParameter(3553, 10242, 10497); // GL_REPEAT
        RenderSystem.texParameter(3553, 10243, 10497); // GL_REPEAT

        PoseStack ps = event.getPoseStack();
        var cam = mc.gameRenderer.getMainCamera();

        ps.pushPose();

        // 2. МАГИЯ СТАТИЧНОСТИ (Инверсия вращения камеры)
        // Это заставляет куб вращаться вместе с камерой так, что текстура кажется неподвижной в мире
        ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(cam.getXRot()));
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(cam.getYRot() + 180));

        // Если хочешь медленное вращение самого неба (как время суток), добавь это:
        // float skyAngle = level.getTimeOfDay(event.getPartialTick().getGameTimeDeltaPartialTick(false));
        // ps.mulPose(com.mojang.math.Axis.XP.rotationDegrees(skyAngle * 360));

        Matrix4f projection = event.getProjectionMatrix();
        skyBuffer.bind();
        skyBuffer.drawWithShader(ps.last().pose(), projection, RenderSystem.getShader());
        VertexBuffer.unbind();

        if (warmth > 0 && GameRenderer.getPositionColorShader() != null) {
            if (sunset == null) sunset = buildSunset();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1, 1, 1, warmth * 0.98F);
            sunset.bind();
            sunset.drawWithShader(ps.last().pose(), projection, GameRenderer.getPositionColorShader());
            VertexBuffer.unbind();
        }
        ps.popPose();

        // 3. Возвращаем стейты назад
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }
}
