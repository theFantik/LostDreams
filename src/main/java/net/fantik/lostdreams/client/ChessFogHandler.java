package net.fantik.lostdreams.client;

import com.mojang.blaze3d.shaders.FogShape;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.client.renderer.ChessDimensionEffects;
import net.fantik.lostdreams.world.dimension.ChessDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID, value = Dist.CLIENT)
public class ChessFogHandler {
    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!ChessDimension.isChessDim(Minecraft.getInstance().level)
                || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        int rgb = ChessDimensionEffects.HORIZON;
        event.setRed((rgb >> 16) / 255f);
        event.setGreen((rgb >> 8 & 255) / 255f);
        event.setBlue((rgb & 255) / 255f);
    }

    @SubscribeEvent
    public static void onFogDensity(ViewportEvent.RenderFog event) {
        if (!ChessDimension.isChessDim(Minecraft.getInstance().level)
                || event.getCamera().getFluidInCamera() != FogType.NONE
                || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        float far = Math.min(event.getFarPlaneDistance(), 190f);
        event.setNearPlaneDistance(Math.min(52f, far * 0.45f));
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.CYLINDER);
        event.setCanceled(true);
    }
}
