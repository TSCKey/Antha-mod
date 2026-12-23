package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Without what none of our mobs do, like riding and sleeping. */
public abstract class MobRenderer<T extends Mob, M extends EntityModel<T>> extends EntityRenderer<T> implements RenderLayerParent<T, M> {
    /** White, but mostly see-through. */
    private static final int HIDDEN_COLOR = 0x26FFFFFF;
    protected M model;
    private final List<RenderLayer<T, M>> layers = new ArrayList<>();

    protected MobRenderer(EntityRendererProvider.Context context, M model, float shadow) {
        super(context);
        this.model = model;
        shadowRadius = shadow;
    }

    protected final void addLayer(RenderLayer<T, M> layer) {
        layers.add(layer);
    }

    @Override
    public M getModel() {
        return model;
    }

    protected void scale(T entity, PoseStack matrices, float tickDelta) {
    }

    protected float getFlipDegrees(T entity) {
        return 90.0F;
    }

    protected void setupRotations(T entity, PoseStack matrices, float age, float yaw, float tickDelta, float scale) {
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        if (entity.deathTime > 0) {
            float fallen = Mth.sqrt((entity.deathTime + tickDelta - 1.0F) / 20.0F * 1.6F);
            matrices.mulPose(Axis.ZP.rotationDegrees(Math.min(fallen, 1.0F) * getFlipDegrees(entity)));
        }
    }

    @Override
    protected float getShadowRadius(State<T> state) {
        return super.getShadowRadius(state) * state.entity.getScale();
    }

    @Override
    public void render(T entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        matrices.pushPose();
        float bodyYaw = Mth.rotLerp(tickDelta, entity.yBodyRotO, entity.yBodyRot);
        float headYaw = Mth.wrapDegrees(Mth.rotLerp(tickDelta, entity.yHeadRotO, entity.yHeadRot) - bodyYaw);
        float headPitch = Mth.lerp(tickDelta, entity.xRotO, entity.getXRot());
        float size = entity.getScale();
        float time = entity.tickCount + tickDelta;
        matrices.scale(size, size, size);
        setupRotations(entity, matrices, time, bodyYaw, tickDelta, size);
        matrices.scale(-1.0F, -1.0F, 1.0F);
        scale(entity, matrices, tickDelta);
        matrices.translate(0.0F, -1.501F, 0.0F);
        float limbDistance = entity.isAlive() ? Math.min(1.0F, entity.walkAnimation.speed(tickDelta)) : 0.0F;
        float limbAngle = entity.isAlive() ? entity.walkAnimation.position(tickDelta) : 0.0F;
        model.setupAnim(entity, limbAngle, limbDistance, time, headYaw, headPitch);

        boolean hidden = entity.isInvisible();
        RenderType type = getRenderType(entity, hidden);
        if (type != null) {
            int overlay = OverlayTexture.pack(OverlayTexture.u(0.0F), OverlayTexture.v(entity.hurtTime > 0 || entity.deathTime > 0));
            model.renderToBuffer(matrices, buffers.getBuffer(type), light, overlay, hidden ? HIDDEN_COLOR : -1);
        }
        for (RenderLayer<T, M> layer : layers) {
            layer.render(matrices, buffers, light, entity, limbAngle, limbDistance, tickDelta, time, headYaw, headPitch);
        }
        matrices.popPose();
        super.render(entity, yaw, tickDelta, matrices, buffers, light);
    }

    @Nullable
    private RenderType getRenderType(T entity, boolean hidden) {
        if (!hidden) {
            return model.renderType(getTextureLocation(entity));
        }
        return entity.isInvisibleTo(Minecraft.getInstance().player) ? null : RenderTypes.entityTranslucentCullItemTarget(getTextureLocation(entity));
    }
}
