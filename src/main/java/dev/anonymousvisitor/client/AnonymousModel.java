package dev.anonymousvisitor.client;

import dev.anonymousvisitor.entity.AnonymousEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** Custom stylized humanoid model with an angry face and simple stalking motion. */
public class AnonymousModel extends EntityModel<AnonymousEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public AnonymousModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData head = root.addChild("head",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-4.5F, -8.5F, -4.5F, 9.0F, 9.0F, 9.0F)
                // heavy angry brows, eyes and open mouth are raised face details
                .uv(38, 0).cuboid(-3.7F, -5.8F, -4.9F, 3.1F, 0.8F, 0.7F)
                .uv(38, 0).cuboid(0.6F, -5.8F, -4.9F, 3.1F, 0.8F, 0.7F)
                .uv(38, 5).cuboid(-2.8F, -4.6F, -4.95F, 1.8F, 1.2F, 0.45F)
                .uv(38, 5).cuboid(1.0F, -4.6F, -4.95F, 1.8F, 1.2F, 0.45F)
                .uv(48, 0).cuboid(-1.5F, -2.2F, -4.95F, 3.0F, 2.2F, 0.6F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        root.addChild("body",
            ModelPartBuilder.create().uv(0, 19).cuboid(-4.0F, 0.0F, -2.2F, 8.0F, 12.0F, 4.4F),
            ModelTransform.pivot(0.0F, -1.0F, 0.0F));
        root.addChild("left_arm",
            ModelPartBuilder.create().uv(25, 19).cuboid(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
            ModelTransform.pivot(5.0F, 1.0F, 0.0F));
        root.addChild("right_arm",
            ModelPartBuilder.create().uv(25, 19).cuboid(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
            ModelTransform.pivot(-5.0F, 1.0F, 0.0F));
        root.addChild("left_leg",
            ModelPartBuilder.create().uv(42, 19).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
            ModelTransform.pivot(2.0F, 11.0F, 0.0F));
        root.addChild("right_leg",
            ModelPartBuilder.create().uv(42, 19).cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F),
            ModelTransform.pivot(-2.0F, 11.0F, 0.0F));
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(AnonymousEntity entity, float limbAngle, float limbDistance,
                          float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;
        float swing = MathHelper.cos(limbAngle * 0.6662F) * 1.4F * limbDistance;
        leftLeg.pitch = swing;
        rightLeg.pitch = -swing;
        leftArm.pitch = -swing * 0.65F - 0.12F;
        rightArm.pitch = swing * 0.65F - 0.12F;
        body.yaw = MathHelper.sin(animationProgress * 0.08F) * 0.035F;
        head.yaw += MathHelper.sin(animationProgress * 0.045F) * 0.035F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
