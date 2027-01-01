package net.fantik.lostdreams.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class NullParticle extends TextureSheetParticle {

    private final float spin;
    private final float phase;

    protected NullParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites,
                           double xSpeed, double ySpeed, double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
        xd = xSpeed;
        yd = ySpeed;
        zd = zSpeed;
        lifetime = 40 + random.nextInt(10);
        quadSize = 0.067f + random.nextFloat() * 0.024f;
        spin = 0.027f + random.nextFloat() * 0.035f;
        phase = random.nextFloat() * Mth.TWO_PI;
        roll = oRoll = phase * 0.16f;
        alpha = 0.0f;
        pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        oRoll = roll;
        roll += spin;
        alpha = Math.min(1.0f, age / 4.0f) * Mth.clamp((lifetime - age) / 12.0f, 0.0f, 1.0f);
    }

    @Override
    public float getQuadSize(float partialTick) {
        float time = age + partialTick;
        float fade = Mth.clamp((lifetime - time) / 12.0f, 0.0f, 1.0f);
        return quadSize * (0.7f + 0.3f * fade + 0.1f * Mth.sin(phase + time * 0.27f));
    }

    @Override
    protected int getLightColor(float partialTick) {
        int light = super.getLightColor(partialTick);
        int ember = (int) (176 + 32 * Mth.sin(phase + (age + partialTick) * 0.27f));
        return (light & 0xffff0000) | Math.max(light & 0xffff, ember);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double xSpeed, double ySpeed, double zSpeed) {
            return new NullParticle(level, x, y, z, sprites, xSpeed, ySpeed, zSpeed);
        }
    }
}
