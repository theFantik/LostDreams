package net.fantik.lostdreams.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fantik.lostdreams.LostDreams;
import net.fantik.lostdreams.client.model.MeteorModel;
import net.fantik.lostdreams.entity.MeteorMountEntity;
import net.minecraft.client.renderer.MultiBufferSource;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

// Наследуемся от обычного EntityRenderer, теперь никаких ограничений на Mob нет!
public class MeteorMountRenderer extends EntityRenderer<MeteorMountEntity> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(LostDreams.MOD_ID, "textures/entity/meteor.png");

    // Создаем поле для модели внутри рендерера
    private final MeteorModel model;

    public MeteorMountRenderer(EntityRendererProvider.Context context) {
        super(context);
        // Запекаем модель прямо здесь
        this.model = new MeteorModel(context.bakeLayer(MeteorModel.LAYER_LOCATION));
    }

    @Override
    public ResourceLocation getTextureLocation(MeteorMountEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(MeteorMountEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();

        float yaw = Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot());
        float pitch = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
        poseStack.translate(0, 0.5, 0);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
        poseStack.scale(-1, -1, 1);
        poseStack.translate(0, -1, 0);

        // Получаем буфер для отрисовки текстуры
        VertexConsumer vertexConsumer = bufferSource.getBuffer(this.model.renderType(this.getTextureLocation(entity)));

        // Отрисовываем модель вручную
        this.model.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }
}
