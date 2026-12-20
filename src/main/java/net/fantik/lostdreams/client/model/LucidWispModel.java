package net.fantik.lostdreams.client.model;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.LucidWasteEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class LucidWispModel extends DefaultedEntityGeoModel<LucidWasteEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "textures/entity/lucid_wisp.png");

    public LucidWispModel() {
        super(ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "lucid_waste"));
    }

    @Override
    public ResourceLocation getTextureResource(LucidWasteEntity entity) {
        return TEXTURE;
    }

    @Override
    public void setCustomAnimations(LucidWasteEntity entity, long instanceId, AnimationState<LucidWasteEntity> state) {
        float partialTick = state.getPartialTick();
        float bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        var rig = getAnimationProcessor();
        var glide = rig.getBone("glide");
        if (glide != null) {
            float forward = state.getLimbSwingAmount();
            float rise = entity.getRise(partialTick);
            float turn = Mth.wrapDegrees(bodyYaw - entity.getFlightYaw(partialTick));
            glide.setRotY(turn * Mth.DEG_TO_RAD);
            glide.setRotZ(Mth.clamp(turn * 0.09F, -6F, 6F) * Mth.DEG_TO_RAD);
            glide.setRotX((rise * 8.0F - forward * 10.0F) * Mth.DEG_TO_RAD);
        }

        // Cancel the renderer's body yaw so the stones don't jump when the wisp turns.
        var orbit = rig.getBone("orbit_origin");
        if (orbit != null) {
            orbit.setRotY(bodyYaw * Mth.DEG_TO_RAD);
        }
    }
}
