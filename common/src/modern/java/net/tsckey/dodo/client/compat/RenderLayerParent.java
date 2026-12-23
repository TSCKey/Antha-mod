package net.tsckey.dodo.client.compat;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public interface RenderLayerParent<T extends Entity, M extends EntityModel<T>> {
    M getModel();

    Identifier getTextureLocation(T entity);
}
