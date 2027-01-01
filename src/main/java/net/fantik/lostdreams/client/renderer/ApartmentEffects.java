package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.shaders.FogShape;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.joml.Vector3f;

@EventBusSubscriber(modid = LostDreams.MOD_ID, value = Dist.CLIENT)
public final class ApartmentEffects extends DimensionSpecialEffects {
    // Keep the same outer radius across the shaft. Otherwise one frame can expose
    // thousands of upper-floor meshes while the camera is still below the street.
    public static final float TERRAIN_FOG_END = 116f;
    private static final Vec3 HAZE = Vec3.fromRGB24(0x353646);

    public ApartmentEffects() {
        super(Float.NaN, false, SkyType.NONE, false, false);
    }

    @Override public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) { return HAZE; }
    @Override public boolean isFoggyAt(int x, int z) { return false; }

    private static float city(double y) {
        return Mth.clamp((float) ((y - 6) / 10), 0f, 1f);
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partialTicks, float skyDarken, float flicker,
                                     float skyLight, int block, int sky, Vector3f colors) {
        float weight = city(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y);
        if (weight == 0) return;
        float light = sky / 15f;
        float lamp = block / 15f;
        lamp *= (float) Math.sqrt(lamp);
        colors.set(Mth.lerp(weight, colors.x, 0.044f + 0.22f * light + 0.94f * lamp),
                   Mth.lerp(weight, colors.y, 0.048f + 0.245f * light + 0.73f * lamp),
                   Mth.lerp(weight, colors.z, 0.075f + 0.34f * light + 0.46f * lamp));
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog event) {
        if (!ApartmentsDimension.isApartments(Minecraft.getInstance().level)
                || event.getCamera().getFluidInCamera() != FogType.NONE
                || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) return;
        float weight = city(event.getCamera().getPosition().y);
        float far = Math.min(event.getFarPlaneDistance(), TERRAIN_FOG_END);
        if (far <= 0) return;
        // The fields stay bright and clear up close. Only the haze density changes on ascent.
        float clear = Math.min(event.getNearPlaneDistance(), TERRAIN_FOG_END * 0.78f);
        event.setNearPlaneDistance(Mth.lerp(weight, clear, Math.min(clear, Math.min(12f, far * 0.2f))));
        event.setFarPlaneDistance(far);
        event.setFogShape(FogShape.SPHERE);
        event.setCanceled(true);
    }
}
