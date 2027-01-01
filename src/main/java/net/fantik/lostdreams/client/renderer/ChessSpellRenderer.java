package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fantik.lostdreams.entity.ChessFireball;
import net.fantik.lostdreams.entity.ChessSpike;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class ChessSpellRenderer {
    private static final ResourceLocation STONE = ResourceLocation.withDefaultNamespace("textures/block/stone.png");
    private static final int LIGHT = 0xFFFFFAEE, DARK = 0xFF231E31;

    private ChessSpellRenderer() {}

    private static void face(VertexConsumer out, Matrix4f pose, float x, float y, float z, float size, int color) {
        out.addVertex(pose, x, y, z).setColor(color);
        out.addVertex(pose, x + size, y, z).setColor(color);
        out.addVertex(pose, x + size, y + size, z).setColor(color);
        out.addVertex(pose, x, y + size, z).setColor(color);
    }

    public static final class Fireball extends EntityRenderer<ChessFireball> {
        public Fireball(EntityRendererProvider.Context context) { super(context); }
        @Override public ResourceLocation getTextureLocation(ChessFireball shot) { return STONE; }

        @Override
        public void render(ChessFireball shot, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
            var out = buffers.getBuffer(RenderType.debugQuads());
            stack.pushPose();
            float time = shot.tickCount + partial;
            stack.mulPose(Axis.YP.rotation(time * .21F));
            stack.mulPose(Axis.XP.rotation(time * .13F));
            for (int side = 0; side < 6; side++) {
                stack.pushPose();
                if (side < 4) stack.mulPose(Axis.YP.rotationDegrees(side * 90));
                else stack.mulPose(Axis.XP.rotationDegrees(side == 4 ? 90 : -90));
                var pose = stack.last().pose();
                face(out, pose, -.275F, -.275F, .267F, .55F, 0xFFFF831F);
                for (int i = 0; i < 4; i++) {
                    for (int j = 0; j < 4; j++) {
                        face(out, pose, -.269F + i * .137F, -.269F + j * .137F, .275F, .127F,
                                ((i + j) & 1) == 0 ? LIGHT : DARK);
                    }
                }
                stack.popPose();
            }
            stack.popPose();
        }
    }

    public static final class Spike extends EntityRenderer<ChessSpike> {
        public Spike(EntityRendererProvider.Context context) { super(context); }
        @Override public ResourceLocation getTextureLocation(ChessSpike spike) { return STONE; }

        @Override
        public void render(ChessSpike spike, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
            var out = buffers.getBuffer(RenderType.debugQuads());
            float t = spike.time(partial);
            stack.pushPose();
            stack.translate(0, .024, 0);
            stack.pushPose();
            stack.mulPose(Axis.XP.rotationDegrees(-90));
            float radius = t < 0 ? .3F + .05F * Mth.sin(t * .66F) : .24F;
            face(out, stack.last().pose(), -.47F, -.47F, 0, .94F, 0xDEFF341A);
            face(out, stack.last().pose(), -.403F, -.403F, .005F, .806F, 0xFF251627);
            face(out, stack.last().pose(), -radius, -radius, .01F, radius * 2, 0xEEFF7956);
            stack.popPose();
            if (t >= 0) {
                float height = Mth.clamp(Math.min(.21F + t * .37F, (12 - t) * .20F), 0, 1) * 2.32F;
                for (int side = 0; side < 4; side++) {
                    var pose = stack.last().pose();
                    int color = side % 2 == 0 ? LIGHT : DARK;
                    out.addVertex(pose, -.39F, 0, .39F).setColor(color);
                    out.addVertex(pose, .39F, 0, .39F).setColor(color);
                    out.addVertex(pose, .005F, height, .005F).setColor(0xFFFA4521);
                    out.addVertex(pose, -.005F, height, .005F).setColor(0xFFFA4521);
                    stack.mulPose(Axis.YP.rotationDegrees(90));
                }
            }
            stack.popPose();
        }
    }
}
