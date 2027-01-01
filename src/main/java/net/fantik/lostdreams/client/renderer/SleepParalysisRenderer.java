package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.SleepParalysisEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class SleepParalysisRenderer extends GeoEntityRenderer<SleepParalysisEntity> {
    public SleepParalysisRenderer(EntityRendererProvider.Context context) {
        this(context, "sleep_paralysis");
    }

    public SleepParalysisRenderer(EntityRendererProvider.Context context, String variant) {
        super(context, new DefaultedEntityGeoModel<SleepParalysisEntity>(
                ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, variant)));
        var glow = ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "textures/entity/" + variant + "_glow.png");
        boolean strange = variant.equals("strange_sleep_paralysis");
        shadowRadius = 0.38F;
        withScale(0.49F);
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void renderForBone(PoseStack stack, SleepParalysisEntity mob, GeoBone bone, RenderType type,
                                      MultiBufferSource buffers, VertexConsumer vertices, float partialTick, int light, int overlay) {
                if (mob.isInvisible()) return;
                String name = bone.getName();
                if (!name.equals("head") && !(strange && (name.equals("chest") || name.endsWith("_hand")))) return;

                // Only render bones with luminous texels, using the current animation transforms.
                getRenderer().renderCubesOfBone(stack, bone, buffers.getBuffer(RenderType.eyes(glow)),
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            }
        });
    }
}
