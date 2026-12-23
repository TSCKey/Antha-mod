package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.KalkabotEntity;
import net.tsckey.dodo.entity.custom.MirajEntity;
import net.tsckey.dodo.entity.custom.NasnasEntity;
import org.joml.Quaternionf;

import java.util.Map;
import java.util.WeakHashMap;

public abstract class EntityRenderer<T extends Entity> extends net.minecraft.client.renderer.entity.EntityRenderer<T, EntityRenderer.State<T>> {
    protected final Dispatcher entityRenderDispatcher = new Dispatcher();
    /** The game asks for the shadow before an entity is drawn, but only drawing it tells how big it is. So it gets the last one. */
    private final Map<Entity, Float> shadows = new WeakHashMap<>();
    /** Whether the renderer came to where names are drawn. */
    private boolean finished;

    protected EntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public abstract Identifier getTextureLocation(T entity);

    public void render(T entity, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light) {
        finished = true;
    }

    @Override
    public State<T> createRenderState() {
        return new State<>();
    }

    @Override
    public void extractRenderState(T entity, State<T> state, float tickDelta) {
        state.entity = entity;
        super.extractRenderState(entity, state, tickDelta);
    }

    @Override
    public void submit(State<T> state, PoseStack matrices, SubmitNodeCollector collector, CameraRenderState camera) {
        Recorder recorder = new Recorder(collector, state.outlineColor);
        finished = false;
        render(state.entity, state.entity.getYRot(state.partialTick), state.partialTick, matrices, recorder, state.lightCoords);
        shadows.put(state.entity, shadowRadius);
        recorder.submit();
        if (finished) {
            super.submit(state, matrices, collector, camera);
        }
    }

    @Override
    protected float getShadowRadius(State<T> state) {
        return shadows.getOrDefault(state.entity, shadowRadius);
    }

    @Override
    protected AABB getBoundingBoxForCulling(T entity) {
        return switch (entity) {
            case KalkabotEntity kalkabot -> kalkabot.getBoundingBoxForCulling();
            case MirajEntity miraj -> miraj.getBoundingBoxForCulling();
            case NasnasEntity nasnas -> nasnas.getBoundingBoxForCulling();
            default -> super.getBoundingBoxForCulling(entity);
        };
    }

    public static final class State<T extends Entity> extends EntityRenderState {
        T entity;
    }

    protected static final class Dispatcher {
        public final Camera camera = new Camera();

        public Quaternionf cameraOrientation() {
            return camera.get().rotation();
        }
    }

    public static final class Camera {
        private net.minecraft.client.Camera get() {
            return Minecraft.getInstance().gameRenderer.getMainCamera();
        }

        public Entity getEntity() {
            return get().entity();
        }

        public Vec3 getPosition() {
            return get().position();
        }

        public float getYRot() {
            return get().yRot();
        }
    }
}
