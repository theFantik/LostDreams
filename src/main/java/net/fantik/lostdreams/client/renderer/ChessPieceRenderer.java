package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.ChessPieceEntity;
import net.fantik.lostdreams.entity.ModEntities;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import java.util.function.Function;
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

import java.util.Locale;

public final class ChessPieceRenderer extends GeoEntityRenderer<ChessPieceEntity> {
    public ChessPieceRenderer(EntityRendererProvider.Context context, ModEntities.Figure figure) {
        super(context, new DefaultedEntityGeoModel<ChessPieceEntity>(asset("chess/" + figure.rank().name().toLowerCase(Locale.ROOT))) {
            private final ResourceLocation texture = asset("textures/entity/chess/" + figure.id() + ".png");

            private final ResourceLocation dual = asset("textures/entity/chess/fused_" + figure.rank().name().toLowerCase(Locale.ROOT) + ".png");

            @Override public ResourceLocation getTextureResource(ChessPieceEntity mob) { return mob.fused() ? dual : texture; }
        });
        shadowRadius = figure.type().get().getWidth() * 0.55F;
        var eyes = RenderType.eyes(asset("textures/entity/chess/" + figure.id() + "_eyes.png"));
        var dual = RenderType.eyes(asset("textures/entity/chess/fused_" + figure.rank().name().toLowerCase(Locale.ROOT) + "_eyes.png"));
        addRenderLayer(eyeLayer(this, mob -> mob.fused() ? dual : eyes));
    }

    static <T extends Mob & GeoEntity> GeoRenderLayer<T> eyeLayer(GeoEntityRenderer<T> renderer, Function<T, RenderType> mask) {
        return new GeoRenderLayer<>(renderer) {
            @Override
            public void renderForBone(PoseStack stack, T mob, GeoBone bone, RenderType type,
                                      MultiBufferSource buffers, VertexConsumer vertices, float partialTick, int light, int overlay) {
                if (!mob.isInvisible() && bone.getName().equals("head")) {
                    getRenderer().renderCubesOfBone(stack, bone, buffers.getBuffer(mask.apply(mob)),
                            LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
                }
            }
        };
    }

    static ResourceLocation asset(String path) {
        return ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, path);
    }
}
