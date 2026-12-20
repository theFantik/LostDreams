package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fantik.lostdreams.entity.StalkerSpellEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import static net.fantik.lostdreams.entity.StalkerSpellEntity.*;

public class StalkerSpellRenderer extends EntityRenderer<StalkerSpellEntity> {
    private static final ResourceLocation FIRE = ResourceLocation.withDefaultNamespace("textures/block/fire_0.png");

    public StalkerSpellRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(StalkerSpellEntity spell) {
        return FIRE;
    }

    @Override
    public void render(StalkerSpellEntity spell, float yaw, float partialTick, PoseStack stack,
                       MultiBufferSource buffers, int light) {
        float t = spell.age(partialTick);
        Matrix4f pose = stack.last().pose();
        VertexConsumer out = buffers.getBuffer(RenderType.debugQuads());
        if (spell.isWave()) {
            if (t < CHARGE) {
                ring(out, pose, 1.55F, 0.13F, 0.08F, 0xEBFF4512, 0);
                ring(out, pose, 1.55F + (CHARGE - t) * 0.1F, 0.055F, 0.05F, 0xEFFFBC28, 0.015F);
            } else {
                float r = radius(t);
                ring(out, pose, r, WAVE_WIDTH, 0, 0x90FF3305, 0);
                ring(out, pose, r, 0.12F, 0.43F, 0xDBFF5409, 0.015F);
                ring(out, pose, r, 0.07F, 0, 0xFFFFDA47, 0.03F);
            }
        } else {
            float charge = Mth.clamp(t / CHARGE, 0, 1);
            float fall = Mth.clamp((t - CHARGE) / (IMPACT - CHARGE), 0, 1);
            float size = Math.min(2.65F, spell.height() * 0.55F)
                    * Math.min(1, charge * 2) * Mth.clamp((IMPACT + 9 - t) / 8, 0, 1);
            if (t < IMPACT) {
                ring(out, pose, SPIKE_RADIUS, 0.055F, 0.045F, 0xEFFF4A09, 0);
                ring(out, pose, SPIKE_RADIUS * (1 - t / IMPACT), 0.075F, 0.055F, 0xFFFFC439, 0.015F);
            }
            float tip = (spell.height() - size) * (1 - fall * fall);
            spike(out, pose, tip, size, t * 0.095F);
        }
    }

    private static void ring(VertexConsumer out, Matrix4f pose, float r, float width, float h, int color, float y) {
        float inside = Math.max(0, r - width);
        float outside = r + width;
        int segments = r > 4 ? 80 : 36;
        for (int i = 0; i < segments; i++) {
            float a = Mth.TWO_PI * i / segments;
            float b = Mth.TWO_PI * (i + 1) / segments;
            vertex(out, pose, a, inside, y, color);
            vertex(out, pose, b, inside, y, color);
            vertex(out, pose, b, outside, y, color);
            vertex(out, pose, a, outside, y, color);
            if (h == 0) continue;
            vertex(out, pose, a, r, y, color);
            vertex(out, pose, b, r, y, color);
            vertex(out, pose, b, r, h, 0x40FF3805);
            vertex(out, pose, a, r, h, 0x40FF3805);
        }
    }

    private static void spike(VertexConsumer out, Matrix4f pose, float y, float size, float rotation) {
        for (int i = 0; i < 5; i++) {
            float a = rotation + Mth.TWO_PI * i / 5;
            float b = rotation + Mth.TWO_PI * (i + 1) / 5;
            int ember = i % 2 == 0 ? 0xECFF550A : 0xEDAD2006;
            vertex(out, pose, a, 0, y, 0xFFFFFF99);
            vertex(out, pose, b, 0, y, 0xFFFFFF99);
            vertex(out, pose, b, size * 0.17F, y + size * 0.7F, ember);
            vertex(out, pose, a, size * 0.17F, y + size * 0.7F, ember);
            vertex(out, pose, a, size * 0.17F, y + size * 0.7F, ember);
            vertex(out, pose, b, size * 0.17F, y + size * 0.7F, ember);
            vertex(out, pose, b, 0, y + size, 0xBCFF3803);
            vertex(out, pose, a, 0, y + size, 0xBCFF3803);
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f pose, float angle, float r, float y, int color) {
        out.addVertex(pose, Mth.cos(angle) * r, y, Mth.sin(angle) * r).setColor(color);
    }
}
