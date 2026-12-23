package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import java.util.function.Function;

public abstract class Model {
    private final Function<Identifier, RenderType> renderType;

    protected Model(Function<Identifier, RenderType> renderType) {
        this.renderType = renderType;
    }

    public final RenderType renderType(Identifier texture) {
        return renderType.apply(texture);
    }

    public abstract void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay, int color);

    public final void renderToBuffer(PoseStack matrices, VertexConsumer vertices, int light, int overlay) {
        renderToBuffer(matrices, vertices, light, overlay, -1);
    }
}
