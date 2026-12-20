package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.LucidStalkerEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class LucidStalkerRenderer extends GeoEntityRenderer<LucidStalkerEntity> {
    private static final ResourceLocation GLOW =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "textures/entity/lucid_stalker_glow.png");

    public LucidStalkerRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<LucidStalkerEntity>(
                ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "lucid_stalker")));
        shadowRadius = 1.13F;
        withScale(1.6F);
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack stack, LucidStalkerEntity boss, BakedGeoModel model, RenderType type,
                               MultiBufferSource buffers, VertexConsumer vertices, float partialTick, int light, int overlay) {
                if (boss.isInvisible()) return;

                // Add the light from the core over the shaded stone and its carved details.
                RenderType glow = RenderType.eyes(GLOW);
                getRenderer().reRender(model, stack, buffers, boss, glow, buffers.getBuffer(glow), partialTick,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            }
        });
    }
}
