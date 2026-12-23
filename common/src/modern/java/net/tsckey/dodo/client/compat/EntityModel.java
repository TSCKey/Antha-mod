package net.tsckey.dodo.client.compat;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

import java.util.function.Function;

public abstract class EntityModel<T extends Entity> extends Model {
    protected EntityModel() {
        this(RenderTypes::entityCutout);
    }

    protected EntityModel(Function<Identifier, RenderType> renderType) {
        super(renderType);
    }

    public abstract void setupAnim(T entity, float limbAngle, float limbDistance, float time, float headYaw, float headPitch);
}
