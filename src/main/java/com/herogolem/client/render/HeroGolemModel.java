package com.herogolem.client.render;

import com.herogolem.entity.HeroGolemEntity;
import com.herogolem.registry.ModRegistry;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Fully self-registered golem model (128x128 UV atlas): head + crown, torso,
 * two arms, two legs AND real 3D swords parented to the arms, so they are always
 * visible, swing with the arms and vanish the moment the knight throws his blade.
 */
public class HeroGolemModel extends HierarchicalModel<HeroGolemEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ModRegistry.loc("hero_golem"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart crown;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart bladeRight;
    private final ModelPart bladeLeft;

    public HeroGolemModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.crown = this.head.getChild("crown");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
        this.bladeRight = this.rightArm.getChild("blade_right");
        this.bladeLeft = this.leftArm.getChild("blade_left");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4.0F, -12.0F, -5.5F, 8.0F, 10.0F, 8.0F)
                .texOffs(24, 0).addBox(-1.0F, -5.0F, -7.5F, 2.0F, 4.0F, 2.0F),
                PartPose.offset(0.0F, -7.0F, -2.0F));
        // Crown only becomes visible in the ascended form.
        head.addOrReplaceChild("crown", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-5.0F, -16.0F, -4.0F, 10.0F, 4.0F, 8.0F)
                .texOffs(0, 22).addBox(-5.0F, -18.0F, -4.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(8, 22).addBox(3.0F, -18.0F, -4.0F, 2.0F, 2.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 40).addBox(-9.0F, -2.0F, -6.0F, 18.0F, 12.0F, 11.0F)
                .texOffs(0, 70).addBox(-4.5F, 10.0F, -3.0F, 9.0F, 5.0F, 6.0F),
                PartPose.offset(0.0F, -7.0F, 0.0F));

        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
                .texOffs(60, 21).addBox(-13.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F),
                PartPose.offset(0.0F, -7.0F, 0.0F));
        rightArm.addOrReplaceChild("blade_right", bladeBuilder(-13.0F), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
                .texOffs(60, 21).mirror().addBox(9.0F, -2.5F, -3.0F, 4.0F, 30.0F, 6.0F),
                PartPose.offset(0.0F, -7.0F, 0.0F));
        leftArm.addOrReplaceChild("blade_left", bladeBuilder(9.0F), PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("right_leg", CubeListBuilder.create()
                .texOffs(37, 0).addBox(-5.5F, 9.0F, -3.0F, 5.0F, 15.0F, 5.0F),
                PartPose.offset(0.0F, -7.0F, 0.0F));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create()
                .texOffs(37, 0).mirror().addBox(0.5F, 9.0F, -3.0F, 5.0F, 15.0F, 5.0F),
                PartPose.offset(0.0F, -7.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Grip, crossguard, long blade and tip, all in the dedicated 80..96 UV band. */
    private static CubeListBuilder bladeBuilder(float armX) {
        float gripX = armX + 0.5F;
        float guardX = armX - 1.5F;
        return CubeListBuilder.create()
                .texOffs(80, 30).addBox(gripX, 18.0F, -1.0F, 1.0F, 5.0F, 2.0F)
                .texOffs(80, 24).addBox(guardX, 22.0F, -1.5F, 6.0F, 2.0F, 3.0F)
                .texOffs(80, 0).addBox(armX, 24.0F, -0.8F, 2.0F, 20.0F, 1.6F)
                .texOffs(80, 40).addBox(armX + 0.25F, 44.0F, -0.6F, 1.5F, 2.0F, 1.2F);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(HeroGolemEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.head.xRot = headPitch * Mth.DEG_TO_RAD;
        this.crown.visible = entity.isAscended();
        ItemStack main = entity.getMainHandItem();
        ItemStack off = entity.getOffhandItem();
        this.bladeRight.visible = !main.isEmpty();
        this.bladeLeft.visible = !off.isEmpty();

        float walk = Mth.triangleWave(limbSwing, 13.0F) * limbSwingAmount;
        this.rightLeg.xRot = -1.5F * walk;
        this.leftLeg.xRot = 1.5F * walk;
        this.rightLeg.yRot = 0.0F;
        this.leftLeg.yRot = 0.0F;
        boolean fighting = entity.getTarget() != null || entity.isLastStand() || entity.isAscended();
        if (fighting) {
            float swing = Mth.cos(ageInTicks * 0.22F) * 0.35F;
            this.rightArm.xRot = -1.1F + swing;
            this.leftArm.xRot = -1.1F - swing;
            this.rightArm.zRot = -0.18F;
            this.leftArm.zRot = 0.18F;
        } else {
            this.rightArm.xRot = 1.2F * walk;
            this.leftArm.xRot = -1.2F * walk;
            this.rightArm.zRot = 0.0F;
            this.leftArm.zRot = 0.0F;
        }
        if (entity.isEmergency()) {
            this.head.xRot -= 0.12F;
        }
    }
}
