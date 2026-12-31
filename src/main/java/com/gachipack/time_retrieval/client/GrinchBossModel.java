package com.gachipack.time_retrieval.client;

import com.gachipack.time_retrieval.TimeRetrieval;
import com.gachipack.time_retrieval.entity.GrinchBossEntity;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Vector3f;

/**
 * Made with Blockbench 5.2.4.
 * Converted to vanilla NeoForge 1.21.1 HierarchicalModel.
 */
public class GrinchBossModel extends HierarchicalModel<GrinchBossEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(TimeRetrieval.MODID, "grinch_boss"), "main");

    private static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();

    private final ModelPart root;
    private final ModelPart bottom;
    private final ModelPart left_leg;
    private final ModelPart right_leg;
    private final ModelPart top;
    private final ModelPart head;
    private final ModelPart main_head;
    private final ModelPart jaw;
    private final ModelPart jaw1;
    private final ModelPart jaw2;
    private final ModelPart jaw_side;
    private final ModelPart hat_base;
    private final ModelPart main_hat;
    private final ModelPart on_head_hat;
    private final ModelPart hat_mid;
    private final ModelPart hat_tip;
    private final ModelPart body;
    private final ModelPart main_body;
    private final ModelPart torso;
    private final ModelPart coat;
    private final ModelPart front;
    private final ModelPart front_right;
    private final ModelPart front_left;
    private final ModelPart front_right_strip;
    private final ModelPart front_left_strip;
    private final ModelPart coat_side;
    private final ModelPart side_left;
    private final ModelPart side_right;
    private final ModelPart back;
    private final ModelPart up;
    private final ModelPart sack;
    private final ModelPart wraper;
    private final ModelPart belt;
    private final ModelPart right_arm;
    private final ModelPart bomb;
    private final ModelPart left_arm;

    public GrinchBossModel(ModelPart root) {
        this.root = root.getChild("root");
        this.bottom = this.root.getChild("bottom");
        this.left_leg = this.bottom.getChild("left_leg");
        this.right_leg = this.bottom.getChild("right_leg");
        this.top = this.root.getChild("top");
        this.head = this.top.getChild("head");
        this.main_head = this.head.getChild("main_head");
        this.jaw = this.main_head.getChild("jaw");
        this.jaw1 = this.jaw.getChild("jaw1");
        this.jaw2 = this.jaw.getChild("jaw2");
        this.jaw_side = this.jaw.getChild("jaw_side");
        this.hat_base = this.head.getChild("hat_base");
        this.main_hat = this.hat_base.getChild("main_hat");
        this.on_head_hat = this.main_hat.getChild("on_head_hat");
        this.hat_mid = this.hat_base.getChild("hat_mid");
        this.hat_tip = this.hat_mid.getChild("hat_tip");
        this.body = this.top.getChild("body");
        this.main_body = this.body.getChild("main_body");
        this.torso = this.main_body.getChild("torso");
        this.coat = this.body.getChild("coat");
        this.front = this.coat.getChild("front");
        this.front_right = this.front.getChild("front_right");
        this.front_left = this.front.getChild("front_left");
        this.front_right_strip = this.front.getChild("front_right_strip");
        this.front_left_strip = this.front.getChild("front_left_strip");
        this.coat_side = this.coat.getChild("coat_side");
        this.side_left = this.coat_side.getChild("side_left");
        this.side_right = this.coat_side.getChild("side_right");
        this.back = this.coat.getChild("back");
        this.up = this.coat.getChild("up");
        this.sack = this.coat.getChild("sack");
        this.wraper = this.sack.getChild("wraper");
        this.belt = this.body.getChild("belt");
        this.right_arm = this.top.getChild("right_arm");
        this.bomb = this.right_arm.getChild("bomb");
        this.left_arm = this.top.getChild("left_arm");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root =
                partdefinition.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        PartDefinition bottom =
                root.addOrReplaceChild("bottom", CubeListBuilder.create(), PartPose.offset(1.0F, -10.0F, 0.0F));

        PartDefinition left_leg = bottom.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create()
                        .texOffs(87, 74)
                        .addBox(0.0F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition right_leg = bottom.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create()
                        .texOffs(107, 74)
                        .addBox(-5.0F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-2.0F, 0.0F, 0.0F));

        PartDefinition top =
                root.addOrReplaceChild("top", CubeListBuilder.create(), PartPose.offset(0.0F, -10.0F, 0.0F));

        PartDefinition head =
                top.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, -16.0F, -4.0F));

        PartDefinition main_head = head.addOrReplaceChild(
                "main_head",
                CubeListBuilder.create()
                        .texOffs(2, 76)
                        .addBox(-5.0F, -3.5F, -5.0F, 10.0F, 7.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(2, 52)
                        .addBox(-5.0F, 5.5F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -7.5F, 1.0F));

        PartDefinition jaw = main_head.addOrReplaceChild(
                "jaw",
                CubeListBuilder.create()
                        .texOffs(10, 60)
                        .addBox(-5.0F, -3.0F, -2.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 6.5F, 5.0F));

        PartDefinition jaw1 = jaw.addOrReplaceChild(
                "jaw1",
                CubeListBuilder.create()
                        .texOffs(6, 65)
                        .addBox(-4.0F, -2.0F, -9.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -1.0F, -1.0F));

        PartDefinition jaw2 = jaw.addOrReplaceChild(
                "jaw2",
                CubeListBuilder.create()
                        .texOffs(6, 66)
                        .addBox(-4.0F, -1.0F, -9.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -1.0F, -1.0F));

        PartDefinition jaw_side = jaw.addOrReplaceChild(
                "jaw_side",
                CubeListBuilder.create()
                        .texOffs(13, 54)
                        .addBox(4.0F, -12.0F, -8.0F, 1.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(13, 54)
                        .addBox(-5.0F, -12.0F, -8.0F, 1.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 9.0F, -2.0F));

        PartDefinition hat_base =
                head.addOrReplaceChild("hat_base", CubeListBuilder.create(), PartPose.offset(0.0F, -11.0F, 1.0F));

        PartDefinition main_hat = hat_base.addOrReplaceChild(
                "main_hat",
                CubeListBuilder.create()
                        .texOffs(2, 36)
                        .addBox(-21.0F, -6.0F, 11.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offset(16.0F, 3.0F, -16.0F));

        PartDefinition on_head_hat = main_hat.addOrReplaceChild(
                "on_head_hat",
                CubeListBuilder.create()
                        .texOffs(46, 36)
                        .addBox(-11.0F, -3.0F, 11.0F, 1.0F, 3.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(43, 45)
                        .addBox(-22.0F, -3.0F, 10.0F, 12.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(43, 45)
                        .addBox(-22.0F, -3.0F, 21.0F, 12.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(46, 36)
                        .addBox(-22.0F, -3.0F, 11.0F, 1.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition hat_mid = hat_base.addOrReplaceChild(
                "hat_mid",
                CubeListBuilder.create()
                        .texOffs(5, 37)
                        .addBox(-4.0F, -2.0F, -3.0F, 8.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(6, 39)
                        .addBox(-4.0F, -4.0F, -2.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(12, 43)
                        .addBox(-3.0F, -4.0F, 6.0F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.0F))
                        .texOffs(13, 45)
                        .addBox(-3.0F, -3.0F, 6.0F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F))
                        .texOffs(16, 46)
                        .addBox(-2.0F, -2.0F, 6.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(19, 47)
                        .addBox(-1.0F, -1.0F, 6.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(6, 37)
                        .addBox(-3.0F, -6.0F, 0.0F, 6.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
                        .texOffs(8, 40)
                        .addBox(-3.0F, -7.0F, 3.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(15, 47)
                        .addBox(-3.0F, -6.0F, 10.0F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -4.0F, -1.0F));

        PartDefinition hat_tip = hat_mid.addOrReplaceChild(
                "hat_tip",
                CubeListBuilder.create()
                        .texOffs(14, 27)
                        .addBox(-2.0F, -1.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -7.0F, 11.0F));

        PartDefinition body =
                top.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, 0.0F));

        PartDefinition main_body = body.addOrReplaceChild(
                "main_body",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-7.0F, 0.0F, -3.5F, 14.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition torso = main_body.addOrReplaceChild(
                "torso",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-7.0F, 2.5F, -2.875F, 14.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0)
                        .addBox(-7.0F, -0.5F, -3.375F, 14.0F, 3.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0)
                        .addBox(-7.0F, -2.5F, -4.375F, 14.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(0, 0)
                        .addBox(-7.0F, -4.5F, -4.875F, 14.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -5.5F, -0.625F));

        PartDefinition coat =
                body.addOrReplaceChild("coat", CubeListBuilder.create(), PartPose.offset(0.0F, -1.0F, -5.5F));

        PartDefinition front =
                coat.addOrReplaceChild("front", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition front_right = front.addOrReplaceChild(
                "front_right",
                CubeListBuilder.create()
                        .texOffs(111, 9)
                        .addBox(2.0F, 12.0F, 2.0F, 7.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(111, 9)
                        .addBox(2.0F, 9.0F, 1.5F, 7.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(111, 9)
                        .addBox(2.0F, 7.0F, 0.5F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(111, 9)
                        .addBox(2.0F, 5.0F, 0.0F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -14.0F, -2.0F));

        PartDefinition front_left = front.addOrReplaceChild(
                "front_left",
                CubeListBuilder.create()
                        .texOffs(111, 9)
                        .addBox(-9.0F, -2.0F, 0.0F, 7.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(111, 9)
                        .addBox(-9.0F, -5.0F, -0.5F, 7.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(111, 9)
                        .addBox(-9.0F, -7.0F, -1.5F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(111, 9)
                        .addBox(-9.0F, -9.0F, -2.0F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition front_right_strip = front.addOrReplaceChild(
                "front_right_strip",
                CubeListBuilder.create()
                        .texOffs(33, 34)
                        .addBox(2.0F, 12.0F, 2.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 34)
                        .addBox(2.0F, 9.0F, 1.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 34)
                        .addBox(2.0F, 7.0F, 0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 34)
                        .addBox(2.0F, 5.0F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -14.0F, -3.0F));

        PartDefinition front_left_strip = front.addOrReplaceChild(
                "front_left_strip",
                CubeListBuilder.create()
                        .texOffs(33, 34)
                        .addBox(-3.0F, -2.0F, 0.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 34)
                        .addBox(-3.0F, -5.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 34)
                        .addBox(-3.0F, -7.0F, -1.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(33, 34)
                        .addBox(-3.0F, -9.0F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, -1.0F));

        PartDefinition coat_side =
                coat.addOrReplaceChild("coat_side", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 10.0F));

        PartDefinition side_left = coat_side.addOrReplaceChild(
                "side_left",
                CubeListBuilder.create()
                        .texOffs(83, 1)
                        .addBox(8.0F, -2.0F, -9.0F, 1.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(83, 1)
                        .addBox(8.0F, -5.0F, -9.5F, 1.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(83, 1)
                        .addBox(8.0F, -7.0F, -10.5F, 1.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(83, 1)
                        .addBox(8.0F, -9.0F, -11.0F, 1.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offset(-17.0F, 0.0F, 0.0F));

        PartDefinition side_right = coat_side.addOrReplaceChild(
                "side_right",
                CubeListBuilder.create()
                        .texOffs(83, 1)
                        .addBox(8.0F, -2.0F, -11.0F, 1.0F, 10.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(83, 1)
                        .addBox(8.0F, -5.0F, -11.5F, 1.0F, 3.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(83, 1)
                        .addBox(8.0F, -7.0F, -12.5F, 1.0F, 2.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(83, 1)
                        .addBox(8.0F, -9.0F, -13.0F, 1.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 2.0F));

        PartDefinition back = coat.addOrReplaceChild(
                "back",
                CubeListBuilder.create()
                        .texOffs(87, 25)
                        .addBox(-9.0F, -2.0F, 0.0F, 18.0F, 10.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(87, 25)
                        .addBox(-9.0F, -5.0F, -0.5F, 18.0F, 3.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(87, 25)
                        .addBox(-9.0F, -7.0F, -1.5F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(87, 25)
                        .addBox(-9.0F, -9.0F, -2.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 10.0F));

        PartDefinition up = coat.addOrReplaceChild(
                "up",
                CubeListBuilder.create()
                        .texOffs(89, 21)
                        .addBox(-8.0F, -8.0F, 8.0F, 16.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(95, 14)
                        .addBox(-8.0F, -8.0F, -1.0F, 3.0F, 1.0F, 9.0F, new CubeDeformation(0.0F))
                        .texOffs(95, 14)
                        .addBox(5.0F, -8.0F, -1.0F, 3.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, -2.0F, -0.5F));

        PartDefinition sack = coat.addOrReplaceChild(
                "sack",
                CubeListBuilder.create()
                        .texOffs(95, 53)
                        .addBox(-3.0F, -7.5F, -1.5F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.0F, 12.0F));

        PartDefinition wraper = sack.addOrReplaceChild(
                "wraper",
                CubeListBuilder.create()
                        .texOffs(89, 38)
                        .addBox(-6.0F, -3.0F, 0.0F, 12.0F, 8.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(91, 43)
                        .addBox(-5.0F, -6.0F, -0.5F, 10.0F, 3.0F, 6.0F, new CubeDeformation(0.0F))
                        .texOffs(92, 44)
                        .addBox(-4.0F, -7.0F, -2.0F, 8.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition belt = body.addOrReplaceChild(
                "belt",
                CubeListBuilder.create()
                        .texOffs(98, 63)
                        .addBox(-8.0F, -1.0F, -2.9F, 1.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                        .texOffs(90, 70)
                        .addBox(-8.0F, -1.0F, -3.9F, 16.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(105, 61)
                        .addBox(-0.5F, -0.5F, -4.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(90, 70)
                        .addBox(-8.0F, -1.0F, 5.1F, 16.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
                        .texOffs(98, 63)
                        .addBox(7.0F, -1.0F, -2.9F, 1.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
                PartPose.offset(0.0F, 1.0F, -0.6F));

        PartDefinition right_arm =
                top.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(7.0F, -14.0F, -0.5F));

        PartDefinition arm_r1 = right_arm.addOrReplaceChild(
                "arm_r1",
                CubeListBuilder.create()
                        .texOffs(107, 90)
                        .addBox(0.0F, 0.0F, -2.5F, 5.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3491F));

        PartDefinition bomb = right_arm.addOrReplaceChild(
                "bomb",
                CubeListBuilder.create()
                        .texOffs(82, 62)
                        .addBox(-1.3333F, -0.6667F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F))
                        .texOffs(83, 66)
                        .addBox(-0.8333F, -3.6667F, 0.0F, 3.0F, 3.0F, 0.0F, new CubeDeformation(0.0F))
                        .texOffs(78, 53)
                        .addBox(-2.3333F, 0.3333F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(9.1333F, 17.6667F, -0.3F, 0.0F, 1.5708F, 2.7925F));

        PartDefinition left_arm =
                top.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(-7.0F, -14.0F, -0.5F));

        PartDefinition arm_r2 = left_arm.addOrReplaceChild(
                "arm_r2",
                CubeListBuilder.create()
                        .texOffs(87, 90)
                        .addBox(-5.0F, 0.0F, -2.5F, 5.0F, 16.0F, 5.0F, new CubeDeformation(0.0F)),
                PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3491F));

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(
            GrinchBossEntity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        this.root().getAllParts().forEach(ModelPart::resetPose);
        this.applyHeadRotation(netHeadYaw, headPitch);

        // Keep the bomb hidden unless throw_bomb is actively playing.
        this.bomb.visible = false;

        if (entity.roarAnimationState.isStarted()) {
            this.animate(entity.roarAnimationState, GrinchBossModelAnimation.roar, ageInTicks);
        } else if (entity.slamAnimationState.isStarted()) {
            this.animate(entity.slamAnimationState, GrinchBossModelAnimation.slam, ageInTicks);
        } else if (entity.throwBombAnimationState.isStarted()) {
            this.bomb.visible = true;
            this.animate(entity.throwBombAnimationState, GrinchBossModelAnimation.throw_bomb, ageInTicks);
        } else if (entity.simpleAttackAnimationState.isStarted()) {
            this.animate(entity.simpleAttackAnimationState, GrinchBossModelAnimation.simple_attack, ageInTicks);
        } else if (limbSwingAmount > 0.01F) {
            this.animateWalk(GrinchBossModelAnimation.walk, limbSwing, limbSwingAmount, 2.0F, 2.5F);
        } else {
            KeyframeAnimations.animate(
                    this, GrinchBossModelAnimation.idle, (long) (ageInTicks * 50.0F), 1.0F, ANIMATION_VECTOR_CACHE);
        }
    }

    private void applyHeadRotation(float netHeadYaw, float headPitch) {
        float yaw = Mth.clamp(netHeadYaw, -30.0F, 30.0F);
        float pitch = Mth.clamp(headPitch, -25.0F, 45.0F);
        this.head.yRot = yaw * Mth.DEG_TO_RAD;
        this.head.xRot = pitch * Mth.DEG_TO_RAD;
    }
}
