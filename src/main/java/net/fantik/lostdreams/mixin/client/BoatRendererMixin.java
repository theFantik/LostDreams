package net.fantik.lostdreams.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fantik.lostdreams.client.model.DreamChestBoatModel;
import net.fantik.lostdreams.item.ModBoatTypes;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BoatRenderer.class)
public abstract class BoatRendererMixin {
    @Inject(method = "createBoatModel", at = @At("HEAD"), cancellable = true)
    private void lostdreams$splitChest(EntityRendererProvider.Context context, Boat.Type type, boolean chestBoat,
                                       CallbackInfoReturnable<ListModel<Boat>> cir) {
        if (chestBoat && (type == ModBoatTypes.NULL_WOOD.getValue() || type == ModBoatTypes.DUSKWILLOW.getValue()
                || type == ModBoatTypes.RETROWAVE_PALM.getValue())) {
            cir.setReturnValue(new DreamChestBoatModel(context.bakeLayer(ModelLayers.createChestBoatModelName(type))));
        }
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/vehicle/Boat;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void lostdreams$renderChest(Boat boat, float yaw, float partialTick, PoseStack pose,
                                         MultiBufferSource buffers, int light, CallbackInfo ci,
                                         @Local ListModel<Boat> model) {
        if (model instanceof DreamChestBoatModel dreamBoat) {
            dreamBoat.renderChest(pose, buffers, light);
        }
    }
}
