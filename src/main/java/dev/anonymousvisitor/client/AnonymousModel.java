package dev.anonymousvisitor.client;

import dev.anonymousvisitor.entity.AnonymousEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** Custom humanoid model with worried and hostile facial poses plus stalking animation. */
public class AnonymousModel extends EntityModel<AnonymousEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;
    private final ModelPart leftBrow;
    private final ModelPart rightBrow;
    private final ModelPart openMouth;
    private final ModelPart closedMouth;

    public AnonymousModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.body = root.getChild("body");
        this.leftArm = root.getChild("left_arm");
        this.rightArm = root.getChild("right_arm");
        this.leftLeg = root.getChild("left_leg");
        this.rightLeg = root.getChild("right_leg");
        this.leftBrow = head.getChild("left_brow");
        this.rightBrow = head.getChild("right_brow");
        this.openMouth = head.getChild("open_mouth");
        this.closedMouth = head.getChild("closed_mouth");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();

        ModelPartData head = root.addChild("head",
            ModelPartBuilder.create()
                .uv(0, 0).cuboid(-4.5F, -8.5F, -4.5F, 9.0F, 9.0F, 9.0F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        head.addChild("left_brow",
            ModelPartBuilder.create().uv(38, 0).cuboid(-3.8F, -5.7F, -4.9F, 3.2F, 0.8F, 0.7F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        head.addChild("right_brow",
            ModelPartBuilder.create().uv(38, 0).cuboid(0.6F, -5.7F, -4.9F, 3.2F, 0.8F, 0.7F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        head.addChild("open_mouth",
            ModelPartBuilder.create().uv(48, 0).cuboid(-1.6F, -2.0F, -4.95F, 3.2F, 2.2F, 0.6F),
            ModelTransform.pivot(0.0F, 0.0F, 0.0F));
        head.addChild("closed_mouth",
            ModelPartBuilder.create().uv(48, 5).cuboid(-1.5F, -1.6F, -4.95F, 3.0F, 0.55F, 0.5F),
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
        boolean pursuing = entity.getTarget() != null;
        head.yaw = headYaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = headPitch * MathHelper.RADIANS_PER_DEGREE;

        // Worried face while watching; mouth opens and brows tense during pursuit.
        openMouth.visible = pursuing;
        closedMouth.visible = !pursuing;
        leftBrow.roll = pursuing ? -0.16F : -0.08F;
        rightBrow.roll = pursuing ? 0.16F : 0.08F;

        float walk = MathHelper.cos(limbAngle * 0.6662F) * 1.35F * limbDistance;
        leftLeg.pitch = walk;
        rightLeg.pitch = -walk;
        leftArm.pitch = -walk * 0.7F - (pursuing ? 0.48F : 0.10F);
        rightArm.pitch = walk * 0.7F - (pursuing ? 0.48F : 0.10F);

        float stalkSway = MathHelper.sin(animationProgress * (pursuing ? 0.16F : 0.055F));
        body.yaw = stalkSway * (pursuing ? 0.055F : 0.025F);
        body.pitch = pursuing ? -0.06F : 0.015F;
        head.yaw += MathHelper.sin(animationProgress * 0.045F) * 0.035F;
        head.roll = pursuing ? MathHelper.sin(animationProgress * 0.22F) * 0.035F : 0.025F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
