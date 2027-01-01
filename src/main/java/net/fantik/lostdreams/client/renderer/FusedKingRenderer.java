package net.fantik.lostdreams.client.renderer;

import net.fantik.lostdreams.entity.FusedKingEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public final class FusedKingRenderer extends GeoEntityRenderer<FusedKingEntity> {
    public FusedKingRenderer(EntityRendererProvider.Context context) {
        super(context, new DefaultedEntityGeoModel<>(ChessPieceRenderer.asset("chess/fused_chess_king")));
        shadowRadius = 1.18F;
        var eyes = RenderType.eyes(ChessPieceRenderer.asset("textures/entity/chess/fused_chess_king_eyes.png"));
        addRenderLayer(ChessPieceRenderer.eyeLayer(this, mob -> eyes));
    }
}
