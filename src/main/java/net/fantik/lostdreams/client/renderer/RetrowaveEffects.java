package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Random;

public class RetrowaveEffects extends DimensionSpecialEffects {
    private static final int NIGHT = 0x421270;
    private static final int DAY = 0xB354D2;
    private VertexBuffer nightSky, daySky, stars, sun, moon;

    public RetrowaveEffects() {
        super(154f, false, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
        return Vec3.fromRGB24(NIGHT).lerp(Vec3.fromRGB24(DAY), brightness);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    public static float daylight(ClientLevel level, float partialTick) {
        return Mth.clamp(0.17f + 0.96f * Mth.cos(level.getSunAngle(partialTick)), 0, 1);
    }

    private static void vertex(BufferBuilder b, double x, double y, double z, int color) {
        b.addVertex((float) x, (float) y, (float) z).setColor(color);
    }

    private static void sphere(BufferBuilder b, double a, double h, int color) {
        double radius = 54 * Math.cos(h);
        vertex(b, radius * Math.sin(a), 54 * Math.sin(h), radius * Math.cos(a), color);
    }

    private static void discPixel(BufferBuilder b, double x, double y, double r, int color) {
        vertex(b, x-r, y-r, 34, color);
        vertex(b, x+r, y-r, 34, color);
        vertex(b, x+r, y+r, 34, color);
        vertex(b, x-r, y+r, 34, color);
    }

    private static void sunset(BufferBuilder b, Random random) {
        // Soft halo with a pixel-stepped disc and three open bands of sky.
        double[] rings = {0, 11, 14, 18, 22, 26};
        int[] tints = {0x108805CE, 0x248805CE, 0x61AB08FF, 0x308905F2, 0x118800BB, 0x008800BB};
        for (int i = 1; i < rings.length; i++) {
            double inner = rings[i - 1], outer = rings[i];
            int start = tints[i - 1], end = tints[i];
            for (int j = 0; j < 80; j++) {
                double u = j * Math.TAU / 80, v = (j+1) * Math.TAU / 80;
                vertex(b, inner*Math.cos(u), 11 + inner*Math.sin(u), 34, start);
                vertex(b, outer*Math.cos(u), 11 + outer*Math.sin(u), 34, end);
                vertex(b, outer*Math.cos(v), 11 + outer*Math.sin(v), 34, end);
                vertex(b, inner*Math.cos(v), 11 + inner*Math.sin(v), 34, start);
            }
        }
        for (int row = -14; row <= 14; row++) {
            int half = (int)Math.sqrt(14.55 * 14.55 - row * row);
            double offset = row <= -5 ? -0.74 : row <= -1 ? -0.34 : row <= 3 ? -0.16 : 0;
            if (row == 3 || row == -1 || row == -5) continue;
            for (int col = -half; col <= half; col++) {
                int r = 226 + random.nextInt(26);
                int g = 4 + random.nextInt(18) + (14-row)/3;
                int color = 0xFF0000FF | (r << 16) | (g << 8);
                discPixel(b, col, 11 + row + offset, 0.502, color);
            }
        }
    }

    private static BufferBuilder begin() {
        return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }

    private static VertexBuffer sky(boolean day) {
        BufferBuilder buf = begin();
        double[] heights = {-Math.PI/2, -0.12, 0, 0.065, 0.17, 0.36, 0.7, Math.PI/2};
        int[] colors = day
                ? new int[]{0x371556, 0x8631A8, DAY, 0x913BBB, 0x592690, 0x321967, 0x211256, 0x170D48}
                : new int[]{0x09061C, 0x210938, NIGHT, 0x2A0C58, 0x160837, 0x0A052A, 0x09031A, 0x050414};
        for (int i = 0; i < 64; i++) {
            double a = i * Math.TAU / 64, b = (i + 1) * Math.TAU / 64;
            for (int j = 1; j < heights.length; j++) {
                sphere(buf,a,heights[j-1],0xFF000000 | colors[j-1]);
                sphere(buf,b,heights[j-1],0xFF000000 | colors[j-1]);
                sphere(buf,b,heights[j],0xFF000000 | colors[j]);
                sphere(buf,a,heights[j],0xFF000000 | colors[j]);
            }
        }
        return upload(buf);
    }

    private static VertexBuffer stars() {
        BufferBuilder buf = begin();
        Random random = new Random(7913);
        for (int i = 0; i < 1020; i++) {
            double a = random.nextDouble()*Math.TAU;
            double h = Math.asin(random.nextDouble()*1.98 - 0.99);
            double r = 0.0018 + Math.pow(random.nextDouble(), 3) * 0.0052;
            double w = r / Math.cos(h);
            for (int layer = 4; layer >= 1; layer--) {
                int tint = switch(layer) {
                    case 1 -> r > 0.005 ? 0xFFF6AAFF : 0xFFBF57EF;
                    case 2 -> 0x248A0CCE;
                    case 3 -> 0x118300E6;
                    default -> 0x0D8416E0;
                };
                sphere(buf,a-w*layer,h-r*layer,tint);
                sphere(buf,a+w*layer,h-r*layer,tint);
                sphere(buf,a+w*layer,h+r*layer,tint);
                sphere(buf,a-w*layer,h+r*layer,tint);
            }
        }
        return upload(buf);
    }

    private static VertexBuffer moon() {
        BufferBuilder buf = begin();
        for (int y = -10; y <= 10; y++) {
            for (int x = -10; x <= 10; x++) {
                if (x*x + y*y <= 106 && (x - 4)*(x - 4) + (y - 3)*(y - 3) > 80) {
                    discPixel(buf, x * 0.65, 11 + y * 0.65, 0.326, y > 0 ? 0xFFE0FDFF : 0xFF92D0FF);
                }
            }
        }
        return upload(buf);
    }

    private static VertexBuffer upload(BufferBuilder buf) {
        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(buf.buildOrThrow());
        VertexBuffer.unbind();
        return buffer;
    }

    private static void draw(VertexBuffer layer, Matrix4f view, Matrix4f projection, float alpha) {
        if (alpha <= 0) return;
        RenderSystem.setShaderColor(1, 1, 1, alpha);
        layer.bind();
        layer.drawWithShader(view, projection, GameRenderer.getPositionColorShader());
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f view, Camera camera,
                             Matrix4f projection, boolean foggy, Runnable setupFog) {
        setupFog.run();
        if (foggy || camera.getFluidInCamera() != FogType.NONE) return true;
        if (GameRenderer.getPositionColorShader() == null) return true;
        if (sun == null) {
            nightSky = sky(false);
            daySky = sky(true);
            stars = stars();
            moon = moon();
            BufferBuilder buf = begin();
            sunset(buf, new Random(7913));
            sun = upload(buf);
        }
        float day = daylight(level, partialTick);
        float angle = level.getSunAngle(partialTick);
        // The disc's local centre is (0, 11, 34). At noon it should be directly overhead.
        float orbit = angle - (float) Math.atan2(34, 11);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        FogRenderer.setupNoFog();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            if (day < 1) draw(nightSky, view, projection, 1);
            draw(daySky, view, projection, day);
            draw(stars, new Matrix4f(view).rotateZ(0.38f).rotateX(angle), projection, 1 - day * 0.81f);
            draw(sun, new Matrix4f(view).rotateX(orbit), projection, 1);
            draw(moon, new Matrix4f(view).rotateX(orbit + Mth.PI), projection, 1);
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            setupFog.run();
        }
        return true;
    }
}
