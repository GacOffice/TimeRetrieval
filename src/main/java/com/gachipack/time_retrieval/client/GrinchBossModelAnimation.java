package com.gachipack.time_retrieval.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/**
 * Made with Blockbench 5.2.4.
 * Exported for Minecraft version 1.19 or later with Mojang mappings.
 */
public class GrinchBossModelAnimation {
    public static final AnimationDefinition idle = AnimationDefinition.Builder.withLength(2.0F)
            .looping()
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.POSITION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_tip",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "top",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.02F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "bomb",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition walk = AnimationDefinition.Builder.withLength(1.0F)
            .looping()
            .addAnimation(
                    "right_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(-30.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "sack",
                    new AnimationChannel(
                            AnimationChannel.Targets.POSITION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.posVec(0.0F, 0.1F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.posVec(0.0F, 0.1F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "right_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(-7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.POSITION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "top",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.25F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.02F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.02F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "bomb",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition simple_attack = AnimationDefinition.Builder.withLength(2.0F)
            .addAnimation(
                    "right_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.1667F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.1667F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "right_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-240.0F, -20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.1667F,
                                    KeyframeAnimations.degreeVec(0.0F, -20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-240.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.1667F,
                                    KeyframeAnimations.degreeVec(0.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.1667F,
                                    KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.POSITION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.1667F,
                                    KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "top",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.75F,
                                    KeyframeAnimations.degreeVec(-17.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.1667F,
                                    KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "bomb",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition slam = AnimationDefinition.Builder.withLength(3.0F)
            .addAnimation(
                    "right_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "right_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(-240.0F, -20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(-100.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(-100.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(-240.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(-100.0F, -20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(-100.0F, -20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.POSITION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "top",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(-17.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.0F,
                                    KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(62.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "bomb",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition roar = AnimationDefinition.Builder.withLength(3.0F)
            .addAnimation(
                    "right_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "right_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(100.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "hat_mid",
                    new AnimationChannel(
                            AnimationChannel.Targets.POSITION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "top",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-20.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(7.5F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "jaw1",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(-6.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "jaw2",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.0F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.875F,
                                    KeyframeAnimations.degreeVec(6.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.5F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    3.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "bomb",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .build();

    public static final AnimationDefinition throw_bomb = AnimationDefinition.Builder.withLength(2.25F)
            .addAnimation(
                    "right_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.9167F,
                                    KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.5F,
                                    KeyframeAnimations.degreeVec(-5.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "left_leg",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.9167F,
                                    KeyframeAnimations.degreeVec(-45.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "right_arm",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.5F,
                                    KeyframeAnimations.degreeVec(-180.0F, 0.0F, -20.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.9167F,
                                    KeyframeAnimations.degreeVec(-270.0F, -45.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(-180.0F, 0.0F, -20.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.5F,
                                    KeyframeAnimations.degreeVec(-90.0F, 20.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.75F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "top",
                    new AnimationChannel(
                            AnimationChannel.Targets.ROTATION,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.9167F,
                                    KeyframeAnimations.degreeVec(-15.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.degreeVec(15.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    2.25F,
                                    KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .addAnimation(
                    "bomb",
                    new AnimationChannel(
                            AnimationChannel.Targets.SCALE,
                            new Keyframe(
                                    0.0F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.9157F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    0.9167F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.249F,
                                    KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F),
                                    AnimationChannel.Interpolations.LINEAR),
                            new Keyframe(
                                    1.25F,
                                    KeyframeAnimations.scaleVec(0.0F, 0.0F, 0.0F),
                                    AnimationChannel.Interpolations.LINEAR)))
            .build();
}
