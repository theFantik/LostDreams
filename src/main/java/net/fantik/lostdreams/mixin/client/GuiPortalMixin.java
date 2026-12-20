package net.fantik.lostdreams.mixin.client;

import net.fantik.lostdreams.client.renderer.PortalOverlay;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiPortalMixin {
    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void lostdreams$renderPortal(GuiGraphics graphics, float progress, CallbackInfo ci) {
        if (PortalOverlay.render(graphics, progress)) ci.cancel();
    }

    @Inject(method = "renderCameraOverlays", at = @At("TAIL"))
    private void lostdreams$renderArrival(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        PortalOverlay.renderArrival(graphics, delta.getGameTimeDeltaPartialTick(false));
    }
}
