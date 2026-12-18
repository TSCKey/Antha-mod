package net.tsckey.dodo.entity.client;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;

/** What only the Slain does. He walks, punches, kicks, rams and roars with {@link AnthaAnimations}. */
public class SlayedAnimations {
    /** On the ground with his legs in front of him, arms pulled down by the chains. */
    public static final AnimationDefinition CHAINED = AnimationDefinition.Builder.withLength(4.0F).looping()
            .addAnimation("antha", move(key(0, 0, -12, 3)))
            .addAnimation("torso", turn(key(0, -2, 0, 0), key(2, 1, 0, 0), key(4, -2, 0, 0)))
            .addAnimation("head", turn(key(0, 4, 0, 3), key(2, 8, 0, 3), key(4, 4, 0, 3)))
            .addAnimation("right_arm", turn(key(0, -8, 0, 26), key(2, -11, 0, 28), key(4, -8, 0, 26)))
            .addAnimation("left_arm", turn(key(0, -8, 0, -26), key(2, -11, 0, -28), key(4, -8, 0, -26)))
            .addAnimation("right_leg", turn(key(0, -85, 16, 0)))
            .addAnimation("left_leg", turn(key(0, -85, -22, 0)))
            .addAnimation("right_shin", turn(key(0, 7, 0, 0)))
            .addAnimation("left_shin", turn(key(0, 7, 0, 0)))
            .addAnimation("right_foot", turn(key(0, 29, 0, 0)))
            .addAnimation("left_foot", turn(key(0, 29, 0, 0)))
            .build();

    /** Strains until the chains snap after 1.7 seconds, then stands up. */
    public static final AnimationDefinition BREAK_FREE = AnimationDefinition.Builder.withLength(3.0F)
            .addAnimation("antha", move(key(0, 0, -12, 3), key(1.7, 0, -11, 3), key(2.6, 0, 0, 0)))
            .addAnimation("torso", turn(key(0, -2, 0, 0), key(0.8, 24, 0, 0), key(1.6, 20, 0, 0), key(1.8, -16, 0, 0), key(2.4, -8, 0, 0), key(3, 0, 0, 0)))
            .addAnimation("head", turn(key(0, 4, 0, 3), key(0.8, 18, 0, 0), key(1.6, 0, 0, 0), key(1.8, -28, 0, 0), key(2.4, -20, 0, 0), key(3, 0, 0, 0)))
            .addAnimation("jaw", turn(key(0, 0, 0, 0), key(1.6, 4, 0, 0), key(1.8, 32, 0, 0), key(2.5, 28, 0, 0), key(3, 0, 0, 0)))
            .addAnimation("right_arm", turn(key(0, -8, 0, 26), key(0.8, 10, 0, 26), key(1.0, 8, 0, 32), key(1.2, 12, 0, 28), key(1.6, -10, 0, 40), key(1.8, -30, 0, 105), key(2.4, -20, 0, 80), key(3, 0, 0, 0)))
            .addAnimation("left_arm", turn(key(0, -8, 0, -26), key(0.8, 10, 0, -26), key(1.0, 8, 0, -32), key(1.2, 12, 0, -28), key(1.6, -10, 0, -40), key(1.8, -30, 0, -105), key(2.4, -20, 0, -80), key(3, 0, 0, 0)))
            .addAnimation("right_leg", turn(key(0, -85, 16, 0), key(1.7, -85, 16, 0), key(2.6, 0, 0, 0)))
            .addAnimation("left_leg", turn(key(0, -85, -22, 0), key(1.7, -85, -22, 0), key(2.6, 0, 0, 0)))
            .addAnimation("right_shin", turn(key(0, 7, 0, 0), key(1.7, 7, 0, 0), key(2.2, 30, 0, 0), key(2.6, 0, 0, 0)))
            .addAnimation("left_shin", turn(key(0, 7, 0, 0), key(1.7, 7, 0, 0), key(2.2, 30, 0, 0), key(2.6, 0, 0, 0)))
            .addAnimation("right_foot", turn(key(0, 29, 0, 0), key(1.7, 29, 0, 0), key(2.6, 0, 0, 0)))
            .addAnimation("left_foot", turn(key(0, 29, 0, 0), key(1.7, 29, 0, 0), key(2.6, 0, 0, 0)))
            .build();

    /** Swings his right arm back and throws the chain. He keeps it stretched out while he reels. */
    public static final AnimationDefinition PULL = AnimationDefinition.Builder.withLength(0.75F)
            .addAnimation("torso", turn(key(0, 0, 0, 0), key(0.3, -8, 26, 0), key(0.5, 14, -22, 0), key(0.75, 10, -16, 0)))
            .addAnimation("right_arm", turn(key(0, 0, 0, 0), key(0.3, 70, 0, 30), key(0.5, -100, 0, 6), key(0.75, -88, 0, 4)))
            .addAnimation("left_arm", turn(key(0, 0, 0, 0), key(0.3, -30, 0, -25), key(0.75, 24, 0, -22)))
            .addAnimation("right_forearm", turn(key(0, 0, 0, 0), key(0.3, -40, 0, 0), key(0.5, 8, 0, 0), key(0.75, 4, 0, 0)))
            .addAnimation("right_leg", turn(key(0, 0, 0, 0), key(0.5, 18, 0, 0)))
            .addAnimation("left_leg", turn(key(0, 0, 0, 0), key(0.5, -18, 0, 0)))
            .build();

    public static final AnimationDefinition HOLD = AnimationDefinition.Builder.withLength(0.5F).looping()
            .addAnimation("torso", turn(key(0, 6, -6, 0), key(0.25, 9, -6, 0), key(0.5, 6, -6, 0)))
            .addAnimation("head", turn(key(0, 4, 0, 0), key(0.25, 8, 0, 4), key(0.5, 4, 0, 0)))
            .addAnimation("jaw", turn(key(0, 14, 0, 0), key(0.25, 22, 0, 0), key(0.5, 14, 0, 0)))
            .addAnimation("right_arm", turn(key(0, -84, 0, -14), key(0.25, -78, 0, -18), key(0.5, -84, 0, -14)))
            .addAnimation("left_arm", turn(key(0, -84, 0, 14), key(0.25, -78, 0, 18), key(0.5, -84, 0, 14)))
            .build();

    /** Leans forward, arms spread. The head turns by itself (see SlayedModel). */
    public static final AnimationDefinition AIM = AnimationDefinition.Builder.withLength(0.6F)
            .addAnimation("torso", turn(key(0, 0, 0, 0), key(0.6, 14, 0, 0)))
            .addAnimation("head", turn(key(0, 0, 0, 0), key(0.6, -14, 0, 0)))
            .addAnimation("right_arm", turn(key(0, 0, 0, 0), key(0.6, 30, 0, 34)))
            .addAnimation("left_arm", turn(key(0, 0, 0, 0), key(0.6, 30, 0, -34)))
            .addAnimation("right_forearm", turn(key(0, 0, 0, 0), key(0.6, -40, 0, 0)))
            .addAnimation("left_forearm", turn(key(0, 0, 0, 0), key(0.6, -40, 0, 0)))
            .build();

    public static final AnimationDefinition LOCK = AnimationDefinition.Builder.withLength(0.5F)
            .addAnimation("torso", turn(key(0, 14, 0, 0), key(0.5, 8, 0, 0)))
            .addAnimation("head", turn(key(0, -14, 0, 0), key(0.5, -8, 0, 0)))
            .addAnimation("right_arm", turn(key(0, 30, 0, 34), key(0.5, 44, 0, 44)))
            .addAnimation("left_arm", turn(key(0, 30, 0, -34), key(0.5, 44, 0, -44)))
            .addAnimation("right_forearm", turn(key(0, -40, 0, 0)))
            .addAnimation("left_forearm", turn(key(0, -40, 0, 0)))
            .build();

    public static final AnimationDefinition BEAM = AnimationDefinition.Builder.withLength(0.7F)
            .addAnimation("torso", turn(key(0, 8, 0, 0), key(0.1, 22, 0, 0), key(0.5, 20, 0, 0), key(0.7, 0, 0, 0)))
            .addAnimation("head", turn(key(0, -8, 0, 0), key(0.1, -22, 0, 0), key(0.5, -20, 0, 0), key(0.7, 0, 0, 0)))
            .addAnimation("jaw", turn(key(0, 10, 0, 0), key(0.1, 36, 0, 0), key(0.5, 34, 0, 0), key(0.7, 0, 0, 0)))
            .addAnimation("right_arm", turn(key(0, 44, 0, 44), key(0.1, 56, 0, 54), key(0.5, 54, 0, 52), key(0.7, 0, 0, 0)))
            .addAnimation("left_arm", turn(key(0, 44, 0, -44), key(0.1, 56, 0, -54), key(0.5, 54, 0, -52), key(0.7, 0, 0, 0)))
            .build();

    /** Beaten: drops to his knees, then on his face. He stays like this (see SlayedBodyRenderer). */
    public static final AnimationDefinition FALL = AnimationDefinition.Builder.withLength(1.6F)
            .addAnimation("antha", move(key(0, 0, 0, 0), key(0.5, 0, -11, 2), key(0.75, 0, -11, 4), key(1.2, 0, 5, 24), key(1.35, 0, 7, 24), key(1.5, 0, 5, 24)))
            .addAnimation("antha", turn(key(0, 0, 0, 0), key(0.5, 4, 0, 0), key(0.75, 12, 0, 0), key(1.2, 86, 0, 0), key(1.35, 83, 0, 0), key(1.5, 86, 0, 0)))
            .addAnimation("torso", turn(key(0, 0, 0, 0), key(0.2, -14, 0, 0), key(0.5, 12, 0, 0), key(0.75, 6, 0, 0), key(1.2, 0, 0, 0)))
            .addAnimation("head", turn(key(0, 0, 0, 0), key(0.2, -26, 0, 0), key(0.75, 24, 0, 8), key(1.2, 0, 58, 0)))
            .addAnimation("jaw", turn(key(0, 0, 0, 0), key(0.2, 30, 0, 0), key(1.2, 14, 0, 0)))
            .addAnimation("right_arm", turn(key(0, 0, 0, 0), key(0.2, -20, 0, 40), key(0.75, -6, 0, 12), key(1.2, -8, 0, 130)))
            .addAnimation("left_arm", turn(key(0, 0, 0, 0), key(0.2, -20, 0, -40), key(0.75, -6, 0, -12), key(1.2, -6, 0, -48)))
            .addAnimation("right_forearm", turn(key(0, 0, 0, 0), key(1.2, 8, 0, 24)))
            .addAnimation("left_forearm", turn(key(0, 0, 0, 0), key(1.2, 8, 0, 20)))
            .addAnimation("right_leg", turn(key(0, 0, 0, 0), key(0.5, 20, 0, 0), key(0.75, 20, 0, 0), key(1.2, 20, 0, 12)))
            .addAnimation("left_leg", turn(key(0, 0, 0, 0), key(0.5, 20, 0, 0), key(0.75, 20, 0, 0), key(1.2, 16, 0, -20)))
            .addAnimation("right_shin", turn(key(0, 0, 0, 0), key(0.5, 40, 0, 0), key(0.75, 40, 0, 0), key(1.2, -44, 0, 0)))
            .addAnimation("left_shin", turn(key(0, 0, 0, 0), key(0.5, 40, 0, 0), key(0.75, 40, 0, 0), key(1.2, -30, 0, 0)))
            .build();

    private static float[] key(double time, double x, double y, double z) {
        return new float[]{(float) time, (float) x, (float) y, (float) z};
    }

    private static AnimationChannel turn(float[]... keys) {
        Keyframe[] frames = new Keyframe[keys.length];
        for (int i = 0; i < keys.length; i++) {
            frames[i] = new Keyframe(keys[i][0], KeyframeAnimations.degreeVec(keys[i][1], keys[i][2], keys[i][3]), AnimationChannel.Interpolations.LINEAR);
        }
        return new AnimationChannel(AnimationChannel.Targets.ROTATION, frames);
    }

    private static AnimationChannel move(float[]... keys) {
        Keyframe[] frames = new Keyframe[keys.length];
        for (int i = 0; i < keys.length; i++) {
            frames[i] = new Keyframe(keys[i][0], KeyframeAnimations.posVec(keys[i][1], keys[i][2], keys[i][3]), AnimationChannel.Interpolations.LINEAR);
        }
        return new AnimationChannel(AnimationChannel.Targets.POSITION, frames);
    }
}
