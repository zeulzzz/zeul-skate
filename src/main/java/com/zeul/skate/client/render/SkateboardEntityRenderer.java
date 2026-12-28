package com.zeul.skate.client.render;

import com.zeul.skate.client.ZeulSkateClient;
import com.zeul.skate.client.model.SkateboardEntityModel;
import com.zeul.skate.entity.SkateboardEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class SkateboardEntityRenderer extends EntityRenderer<SkateboardEntity> {
    private final SkateboardEntityModel model;

    public SkateboardEntityRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.45F;
        this.model = new SkateboardEntityModel(context.getPart(ZeulSkateClient.SKATEBOARD_LAYER));
    }

    @Override
    public void render(SkateboardEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();

        // Orient board to match entity yaw
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - yaw));

        // Ollie pop animation (nose up then level out)
        int ollieTicks = entity.getOllieTicks();
        if (ollieTicks > 0) {
            float progress = 1.0F - (ollieTicks - tickDelta) / 16.0F;
            float olliePitch = MathHelper.sin(MathHelper.clamp(progress, 0.0F, 1.0F) * (float) Math.PI) * 28.0F;
            matrices.translate(0.0, MathHelper.sin(MathHelper.clamp(progress, 0.0F, 1.0F) * (float) Math.PI) * 0.08, 0.0);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-olliePitch));
        }

        // Real-life push bounce/tilt animation
        int pushTicks = entity.getPushTicks();
        if (pushTicks > 0) {
            float p = (pushTicks - tickDelta) / 10.0F;
            float wobble = MathHelper.sin(p * (float) Math.PI) * 6.5F;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(wobble));
        }

        // Carving lean on turns
        float steer = entity.getSteerAngle();
        if (Math.abs(steer) > 0.05F) {
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-steer));
        }

        // Flip model coordinates to Minecraft entity convention
        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.translate(0.0, -1.501, 0.0);

        this.model.setAngles(entity, 0.0F, 0.0F, entity.age + tickDelta, 0.0F, 0.0F);
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(this.model.getLayer(getTexture(entity)));
        this.model.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(SkateboardEntity entity) {
        return entity.getVariant().getTexture();
    }
}
