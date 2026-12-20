package net.fantik.lostdreams.client.renderer;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class NullZoneDimensionEffects extends DimensionSpecialEffects {

    public NullZoneDimensionEffects() {
        super(
                Float.NaN,      // cloudHeight - нет облаков
                false,          // hasGround
                SkyType.NONE,   // skyType - небо рисуем сами
                false,          // forceBrightness
                false           // constantAmbientLight
        );
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
        // Если хочешь, чтобы туман вообще не окрашивал мир,
        // возвращай fogColor без изменений или слегка приглушённым.
        // Сейчас мы сделаем его нейтральным, чтобы он не "давил" на зрение.
        return fogColor.multiply(1.0, 1.0, 1.0);
    }

    @Override
    public void adjustLightmapColors(ClientLevel level, float partialTicks, float skyDarken, float flicker,
                                     float skyLight, int block, int sky, Vector3f colors) {
        float warmth = NullZoneSkyRenderer.sanctumLight();
        if (warmth <= 0) return;
        float light = block / 15f;
        colors.x += warmth * (0.22f + 1.1f * light - colors.x);
        colors.y += warmth * (0.105f + 0.64f * light - colors.y);
        colors.z += warmth * (0.10f + 0.29f * light - colors.z);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        // ГЛАВНОЕ ИЗМЕНЕНИЕ:
        // Ставим false. Если здесь true, Minecraft включает "густой" режим тумана
        // (как в Незере или во время ливня), который обрезает видимость.
        return false;
    }
}
