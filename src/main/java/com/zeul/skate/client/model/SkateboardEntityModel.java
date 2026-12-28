package com.zeul.skate.client.model;

import com.zeul.skate.entity.SkateboardEntity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;

public class SkateboardEntityModel extends EntityModel<SkateboardEntity> {
    private final ModelPart root;
    private final ModelPart wheelFL;
    private final ModelPart wheelFR;
    private final ModelPart wheelBL;
    private final ModelPart wheelBR;
    private final ModelPart motorPack;

    public SkateboardEntityModel(ModelPart root) {
        this.root = root.getChild("root");
        this.wheelFL = this.root.getChild("wheel_fl");
        this.wheelFR = this.root.getChild("wheel_fr");
        this.wheelBL = this.root.getChild("wheel_bl");
        this.wheelBR = this.root.getChild("wheel_br");
        this.motorPack = this.root.getChild("motor_pack");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData data = modelData.getRoot();

        ModelPartData root = data.addChild("root",
                ModelPartBuilder.create()
                        // Main deck
                        .uv(0, 0).cuboid(-4.0F, -2.5F, -11.0F, 8.0F, 1.0F, 22.0F, Dilation.NONE),
                ModelTransform.pivot(0.0F, 24.0F, 0.0F));

        // Angled nose & tail
        root.addChild("nose",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -0.5F, -3.5F, 8.0F, 1.0F, 4.0F, Dilation.NONE),
                ModelTransform.of(0.0F, -2.35F, -10.5F, -0.32F, 0.0F, 0.0F));
        root.addChild("tail",
                ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -0.5F, -0.5F, 8.0F, 1.0F, 4.0F, Dilation.NONE),
                ModelTransform.of(0.0F, -2.35F, 10.5F, 0.32F, 0.0F, 0.0F));

        // Trucks (metal)
        root.addChild("truck_front",
                ModelPartBuilder.create().uv(0, 26).cuboid(-4.5F, -1.5F, -7.5F, 9.0F, 1.0F, 2.0F, Dilation.NONE),
                ModelTransform.NONE);
        root.addChild("truck_back",
                ModelPartBuilder.create().uv(0, 26).cuboid(-4.5F, -1.5F, 5.5F, 9.0F, 1.0F, 2.0F, Dilation.NONE),
                ModelTransform.NONE);

        // 4 Wheels
        root.addChild("wheel_fl",
                ModelPartBuilder.create().uv(24, 26).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, Dilation.NONE),
                ModelTransform.pivot(-4.6F, -1.0F, -6.5F));
        root.addChild("wheel_fr",
                ModelPartBuilder.create().uv(24, 26).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, Dilation.NONE),
                ModelTransform.pivot(4.6F, -1.0F, -6.5F));
        root.addChild("wheel_bl",
                ModelPartBuilder.create().uv(24, 26).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, Dilation.NONE),
                ModelTransform.pivot(-4.6F, -1.0F, 6.5F));
        root.addChild("wheel_br",
                ModelPartBuilder.create().uv(24, 26).cuboid(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, Dilation.NONE),
                ModelTransform.pivot(4.6F, -1.0F, 6.5F));

        // Motorized battery/hub pack (only visible on MOTORIZED variant)
        root.addChild("motor_pack",
                ModelPartBuilder.create().uv(0, 40).cuboid(-3.0F, -1.8F, -4.5F, 6.0F, 1.4F, 9.0F, Dilation.NONE),
                ModelTransform.NONE);

        return TexturedModelData.of(modelData, 64, 64);
    }

    @Override
    public void setAngles(SkateboardEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        this.motorPack.visible = entity.getVariant().isMotorized();
        float spin = entity.wheelSpin;
        this.wheelFL.pitch = spin;
        this.wheelFR.pitch = spin;
        this.wheelBL.pitch = spin;
        this.wheelBR.pitch = spin;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.root.render(matrices, vertices, light, overlay, color);
    }
}
