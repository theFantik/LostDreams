package net.fantik.lostdreams.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

// BoatModel renders just the hull and paddles, using the chest boat layer's UV scale.
public final class DreamChestBoatModel extends BoatModel {
    private static final ResourceLocation CHEST_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/entity/chest_boat/oak.png");

    private final ModelPart bottom;
    private final ModelPart lid;
    private final ModelPart lock;

    public DreamChestBoatModel(ModelPart root) {
        super(root);
        bottom = root.getChild("chest_bottom");
        lid = root.getChild("chest_lid");
        lock = root.getChild("chest_lock");
    }

    public void renderChest(PoseStack pose, MultiBufferSource buffers, int light) {
        var vertices = buffers.getBuffer(renderType(CHEST_TEXTURE));
        bottom.render(pose, vertices, light, OverlayTexture.NO_OVERLAY);
        lid.render(pose, vertices, light, OverlayTexture.NO_OVERLAY);
        lock.render(pose, vertices, light, OverlayTexture.NO_OVERLAY);
    }
}
