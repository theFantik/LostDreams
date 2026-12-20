package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.client.model.LucidWispModel;
import net.fantik.lostdreams.entity.LucidWasteEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class LucidWispRenderer extends GeoEntityRenderer<LucidWasteEntity> {
    private static final ResourceLocation GLOW =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "textures/entity/lucid_wisp_glow.png");

    public LucidWispRenderer(EntityRendererProvider.Context context) {
        super(context, new LucidWispModel());
        shadowRadius = 0.3F;
        withScale(0.72F);
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack stack, LucidWasteEntity wisp, BakedGeoModel model, RenderType type,
                               MultiBufferSource buffers, VertexConsumer vertices, float partialTick, int light, int overlay) {
                if (wisp.isInvisible()) return;

                // Add the light from the core over the shaded stone and its carved details.
                RenderType glow = RenderType.eyes(GLOW);
                getRenderer().reRender(model, stack, buffers, wisp, glow, buffers.getBuffer(glow), partialTick,
                        LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
            }
        });
    }
}
