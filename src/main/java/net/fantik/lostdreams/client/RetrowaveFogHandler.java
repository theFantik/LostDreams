package net.fantik.lostdreams.client;

import com.mojang.blaze3d.shaders.FogShape;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.client.renderer.RetrowaveEffects;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = LostDreams.MOD_ID, value = Dist.CLIENT)
public class RetrowaveFogHandler {
    public static final float TERRAIN_FOG_END = 145f;

    @SubscribeEvent
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        if (!RetrowaveDimension.isRetrowave(Minecraft.getInstance().level)
                || event.getCamera().getFluidInCamera() != FogType.NONE) return;
        var level = Minecraft.getInstance().level;
        var color = level.effects().getBrightnessDependentFogColor(net.minecraft.world.phys.Vec3.ZERO,
                RetrowaveEffects.daylight(level, (float) event.getPartialTick()));
        event.setRed((float) color.x);
        event.setGreen((float) color.y);
        event.setBlue((float) color.z);
    }

    @SubscribeEvent
    public static void onFogDensity(ViewportEvent.RenderFog event) {
        if (!RetrowaveDimension.isRetrowave(Minecraft.getInstance().level)
                || event.getCamera().getFluidInCamera() != FogType.NONE
                || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        float far = Math.min(event.getFarPlaneDistance(), TERRAIN_FOG_END);
        event.setNearPlaneDistance(Math.min(27f, far * 0.32f));
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.CYLINDER);
        event.setCanceled(true);
    }
}
