package net.tsckey.dodo.client.compat;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import org.joml.Vector3f;

/** The game's own version doesn't allow bones that a model doesn't have, but the Slayed also moves with Antha's animations. */
public final class KeyframeAnimations {
    private KeyframeAnimations() {
    }

    public static Vector3f posVec(float x, float y, float z) {
        return net.minecraft.client.animation.KeyframeAnimations.posVec(x, y, z);
    }

    public static Vector3f degreeVec(float x, float y, float z) {
        return net.minecraft.client.animation.KeyframeAnimations.degreeVec(x, y, z);
    }

    public static Vector3f scaleVec(double x, double y, double z) {
        return net.minecraft.client.animation.KeyframeAnimations.scaleVec(x, y, z);
    }

    /** How long an animation has been playing, or 0 if it isn't. */
    public static long getMillis(AnimationState state, float time) {
        return state.isStarted() ? state.getTimeInMillis(time) : 0;
    }

    public static void animate(HierarchicalModel<?> model, AnimationDefinition animation, long millis, float scale, Vector3f cache) {
        float seconds = millis / 1000.0F;
        float time = animation.looping() ? seconds % animation.lengthInSeconds() : seconds;
        animation.boneAnimations().forEach((bone, channels) -> {
            ModelPart part = model.findPart(bone);
            if (part != null) {
                for (AnimationChannel channel : channels) {
                    animate(part, channel, time, scale, cache);
                }
            }
        });
    }

    private static void animate(ModelPart part, AnimationChannel channel, float time, float scale, Vector3f cache) {
        Keyframe[] frames = channel.keyframes();
        int last = Math.max(0, Mth.binarySearch(0, frames.length, i -> time <= frames[i].timestamp()) - 1);
        int next = Math.min(frames.length - 1, last + 1);
        float progress = last == next ? 0.0F
                : Mth.clamp((time - frames[last].timestamp()) / (frames[next].timestamp() - frames[last].timestamp()), 0.0F, 1.0F);
        frames[next].interpolation().apply(cache, progress, frames, last, next, scale);
        channel.target().apply(part, cache);
    }
}
