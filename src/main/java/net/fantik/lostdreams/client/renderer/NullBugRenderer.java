package net.fantik.lostdreams.client.renderer;

import net.fantik.lostdreams.client.model.NullBugModel;
import net.fantik.lostdreams.entity.NullBugEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.texture.AutoGlowingTexture;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class NullBugRenderer extends GeoEntityRenderer<NullBugEntity> {
    public NullBugRenderer(EntityRendererProvider.Context context) {
        super(context, new NullBugModel());
        shadowRadius = 0.4F;
        withScale(0.8F);
        addRenderLayer(new AutoGlowingGeoLayer<>(this) {
            @Override
            protected RenderType getRenderType(NullBugEntity bug, MultiBufferSource buffers) {
                if (bug.isInvisible() || Minecraft.getInstance().shouldEntityAppearGlowing(bug)) {
                    return super.getRenderType(bug, buffers);
                }
                // Keep the amber eyes and antenna tips bright from every viewing angle.
                return RenderType.eyes(AutoGlowingTexture.getEmissiveResource(getTextureResource(bug)));
            }
        });
    }
}
