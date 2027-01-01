package net.fantik.lostdreams.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.client.RetrowaveFogHandler;
import net.fantik.lostdreams.client.renderer.ApartmentEffects;
import net.fantik.lostdreams.client.renderer.RetrowaveNodeGlow;
import net.fantik.lostdreams.world.dimension.ApartmentsDimension;
import net.fantik.lostdreams.world.dimension.RetrowaveDimension;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {

    @Shadow @Final private ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;
    @Shadow private void applyFrustum(Frustum frustum) { throw new AssertionError(); }

    @Unique private boolean lostdreams$culledTerrain;
    @Unique private Vec3 lostdreams$lastFogOrigin;

    @ModifyExpressionValue(method = "renderClouds", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;getCloudColor(F)Lnet/minecraft/world/phys/Vec3;"), require = 0)
    private Vec3 lostdreams$retrowaveClouds(Vec3 color) {
        return RetrowaveDimension.isRetrowave(Minecraft.getInstance().level) ? color.multiply(0.51, 0.28, 0.87) : color;
    }

    @Inject(method = "blockChanged", at = @At("HEAD"))
    private void lostdreams$refreshNode(BlockGetter level, BlockPos pos, BlockState before, BlockState after,
                                          int flags, CallbackInfo ci) {
        if (RetrowaveDimension.isRetrowave(Minecraft.getInstance().level)) {
            RetrowaveNodeGlow.blockChanged(pos, before, after);
        }
    }

    // Vanilla has set terrain fog and updated the visibility graph, but hasn't scheduled
    // mesh builds yet. Keep the graph intact and trim only the render list, in order.
    @Inject(method = "setupRender", at = @At("RETURN"), require = 0)
    private void lostdreams$cullFoggedTerrain(Camera camera, Frustum frustum, boolean captured,
                                           boolean spectator, CallbackInfo ci) {
        if (captured) return;
        var level = Minecraft.getInstance().level;
        boolean retro = RetrowaveDimension.isRetrowave(level);
        if (!retro && !ApartmentsDimension.isApartments(level)) {
            lostdreams$culledTerrain = false;
            lostdreams$lastFogOrigin = null;
            return;
        }
        float end = retro ? RetrowaveFogHandler.TERRAIN_FOG_END : ApartmentEffects.TERRAIN_FOG_END;
        FogShape shape = retro ? FogShape.CYLINDER : FogShape.SPHERE;
        if (RenderSystem.getShaderFogShape() != shape || RenderSystem.getShaderFogEnd() > end) {
            // Restore the full list if another fog mode takes over without a camera turn.
            if (lostdreams$culledTerrain) applyFrustum(LevelRenderer.offsetFrustum(frustum));
            lostdreams$culledTerrain = false;
            lostdreams$lastFogOrigin = null;
            return;
        }

        // One section of lead time for the next visibility update as the player moves.
        double radius = end + 16;
        Vec3 eye = camera.getPosition();
        // A straight flight can leave the camera angles unchanged. Restore trimmed sections
        // before the player crosses the 16-block margin, even if vanilla reuses its frustum.
        if (lostdreams$lastFogOrigin == null || lostdreams$lastFogOrigin.distanceToSqr(eye) >= 12 * 12) {
            if (lostdreams$culledTerrain) applyFrustum(LevelRenderer.offsetFrustum(frustum));
            lostdreams$lastFogOrigin = eye;
        }
        int keep = 0;
        int size = visibleSections.size();
        for (int i = 0; i < size; i++) {
            var section = visibleSections.get(i);
            var bounds = section.getBoundingBox();
            if (retro) {
                // The cylindrical fog shader uses max(horizontal distance, vertical distance).
                double dx = Math.max(0, Math.max(bounds.minX - eye.x, eye.x - bounds.maxX));
                double dz = Math.max(0, Math.max(bounds.minZ - eye.z, eye.z - bounds.maxZ));
                if (dx * dx + dz * dz > radius * radius || bounds.minY > eye.y + radius
                        || bounds.maxY < eye.y - radius) continue;
            } else if (bounds.distanceToSqr(eye) > radius * radius) continue;
            if (keep != i) visibleSections.set(keep, section);
            keep++;
        }
        if (keep < size) {
            visibleSections.removeElements(keep, size);
            lostdreams$culledTerrain = true;
        }
    }

    private static final ResourceLocation CHESS_DIMENSION =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "chess_dimension");

    private static boolean isChessDimension() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null
                && mc.level.dimension().location().equals(CHESS_DIMENSION);
    }

    // -----------------------------------------------------------------------
    // Убираем чёрный нижний диск неба
    // -----------------------------------------------------------------------

    @Redirect(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V",
                    ordinal = 2
            )
    )
    private void lostdreams$removeChessDarkSky(VertexBuffer buffer,
                                               Matrix4f modelView,
                                               Matrix4f projection,
                                               ShaderInstance shader) {
        if (!isChessDimension()) {
            buffer.drawWithShader(modelView, projection, shader);
        }
    }

    // -----------------------------------------------------------------------
    // Размер солнца / луны
    // -----------------------------------------------------------------------

    @ModifyConstant(method = "renderSky", constant = @Constant(floatValue = 30.0F))
    private float lostdreams$chessSunSize(float value) {
        return isChessDimension() ? 10.0F : value;
    }

    @ModifyConstant(method = "renderSky", constant = @Constant(floatValue = 20.0F))
    private float lostdreams$chessMoonSize(float value) {
        return isChessDimension() ? 40.0F : value;
    }


}