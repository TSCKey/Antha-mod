package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.function.Function;

public abstract class HierarchicalModel<T extends Entity> extends EntityModel<T> {
    private static final Vector3f CACHE = new Vector3f();
    @Nullable
    private Function<String, ModelPart> parts;

    protected HierarchicalModel() {
    }

    protected HierarchicalModel(Function<Identifier, RenderType> renderType) {
        super(renderType);
    }

    public abstract ModelPart root();

    @Override
    public void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root().render(matrices, vertices, light, overlay, color);
    }

    @Nullable
    final ModelPart findPart(String name) {
        if (parts == null) {
            parts = root().createPartLookup();
        }
        return parts.apply(name);
    }

    protected void animate(AnimationState state, AnimationDefinition animation, float time) {
        if (state.isStarted()) {
            KeyframeAnimations.animate(this, animation, KeyframeAnimations.getMillis(state, time), 1.0F, CACHE);
        }
    }

    protected void animateWalk(AnimationDefinition animation, float limbAngle, float limbDistance, float speed, float scale) {
        KeyframeAnimations.animate(this, animation, (long) (limbAngle * 50.0F * speed), Math.min(limbDistance * scale, 1.0F), CACHE);
    }
}
