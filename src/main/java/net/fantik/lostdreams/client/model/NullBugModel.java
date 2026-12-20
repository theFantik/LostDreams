package net.fantik.lostdreams.client.model;

import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.entity.NullBugEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class NullBugModel extends DefaultedEntityGeoModel<NullBugEntity> {
    public NullBugModel() {
        super(ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "null_bug"));
    }

    @Override
    public void setCustomAnimations(NullBugEntity entity, long instanceId, AnimationState<NullBugEntity> state) {
        var look = state.getData(DataTickets.ENTITY_MODEL_DATA);
        var neck = getAnimationProcessor().getBone("neck");
        if (neck != null && look != null) {
            // Keep the broad head attached to the shell even when looking straight up.
            neck.setRotX(Mth.clamp(look.headPitch() * 0.2F, -6F, 6F) * Mth.DEG_TO_RAD);
            neck.setRotY(Mth.clamp(look.netHeadYaw() * 0.35F, -12F, 12F) * Mth.DEG_TO_RAD);
        }
    }
}
