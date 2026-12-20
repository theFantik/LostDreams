package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.Random;

public class ChessDimensionEffects extends DimensionSpecialEffects {
    public static final int HORIZON = 0x23182F;
    private VertexBuffer sky;

    public ChessDimensionEffects() {
        super(Float.NaN, false, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
        return Vec3.fromRGB24(HORIZON);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partialTicks, float skyDarken, float flicker,
                                     float skyLight, int block, int sky, Vector3f colors) {
        // Холодные тени, тёплый свет у факелов. Гамма и ночное зрение применяются игрой позже.
        float daylight = sky / 15f;
        float torch = block / 15f;
        torch *= (float) Math.sqrt(torch);
        colors.set(0.055f + 0.47f * daylight + 1.04f * torch,
                   0.042f + 0.43f * daylight + 0.79f * torch,
                   0.09f + 0.37f * daylight + 0.50f * torch);
    }

    private static void vertex(BufferBuilder buf, double angle, double latitude, int color) {
        float r = (float) (48 * Math.cos(latitude));
        buf.addVertex(r * (float) Math.cos(angle), (float) (48 * Math.sin(latitude)),
                r * (float) Math.sin(angle)).setColor(0xFF000000 | color);
    }

    private static VertexBuffer buildSky() {
        BufferBuilder buf = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        double[] heights = {-Math.PI / 2, -0.10, 0.0, 0.13, 0.42, Math.PI / 2};
        int[] colors = {0x100C16, HORIZON, HORIZON, 0x150F21, 0x0C0911, 0x08060C};
        for (int i = 0; i < 48; i++) {
            double a = i * Math.TAU / 48;
            double b = (i + 1) * Math.TAU / 48;
            for (int j = 1; j < heights.length; j++) {
                vertex(buf, a, heights[j - 1], colors[j - 1]);
                vertex(buf, b, heights[j - 1], colors[j - 1]);
                vertex(buf, b, heights[j], colors[j]);
                vertex(buf, a, heights[j], colors[j]);
            }
        }
        Random random = new Random(4649);
        for (int i = 0; i < 230; i++) {
            double a = random.nextDouble() * Math.TAU;
            double h = Math.asin(0.06 + 0.93 * random.nextDouble());
            double r = 0.0009 + random.nextDouble() * 0.0018;
            double w = r / Math.cos(h);
            int color = random.nextBoolean() ? 0x44265D : 0x2B193D;
            vertex(buf, a - w, h, color);
            vertex(buf, a, h - r, color);
            vertex(buf, a + w, h, color);
            vertex(buf, a, h + r, color);
        }
        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(buf.buildOrThrow());
        VertexBuffer.unbind();
        return buffer;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f view, Camera camera,
                             Matrix4f projection, boolean foggy, Runnable setupFog) {
        setupFog.run();
        if (foggy || camera.getFluidInCamera() != FogType.NONE) return true;
        var shader = GameRenderer.getPositionColorShader();
        if (shader == null) return true;
        if (sky == null) sky = buildSky();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        FogRenderer.setupNoFog();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        sky.bind();
        sky.drawWithShader(view, projection, shader);
        VertexBuffer.unbind();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        setupFog.run();
        return true;
    }
}
