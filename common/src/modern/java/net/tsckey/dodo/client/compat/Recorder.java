package net.tsckey.dodo.client.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/** Remembers everything a renderer draws for one entity, and hands it over when it is done. */
final class Recorder implements MultiBufferSource {
    final SubmitNodeCollector collector;
    /** The color of the outline of a glowing entity, or 0. */
    final int outline;
    private final Map<RenderType, Vertices> buffers = new LinkedHashMap<>();

    Recorder(SubmitNodeCollector collector, int outline) {
        this.collector = collector;
        this.outline = outline;
    }

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        return buffers.computeIfAbsent(type, key -> new Vertices());
    }

    void submit() {
        int order = 0;
        for (Map.Entry<RenderType, Vertices> entry : buffers.entrySet()) {
            RenderType type = entry.getKey();
            Vertices vertices = entry.getValue();
            if (vertices.count == 0) {
                continue;
            }
            // What was drawn first stays behind what shines through it.
            var ordered = collector.order(order++);
            ordered.submitCustomGeometry(new PoseStack(), type, (pose, buffer) -> vertices.copyTo(buffer, 0));
            if (outline != 0) {
                type.outline().ifPresent(around -> ordered.submitCustomGeometry(new PoseStack(), around, (pose, buffer) -> vertices.copyTo(buffer, outline)));
            }
        }
    }

    /** Corners that are already where they belong. */
    private static final class Vertices implements VertexConsumer {
        private static final int FLOATS = 8;
        private static final int INTS = 3;
        private int count;
        private float[] floats = new float[FLOATS * 128];
        private int[] ints = new int[INTS * 128];

        void copyTo(VertexConsumer buffer, int color) {
            for (int i = 0; i < count; i++) {
                int f = i * FLOATS;
                int n = i * INTS;
                buffer.addVertex(floats[f], floats[f + 1], floats[f + 2], color == 0 ? ints[n] : color, floats[f + 3], floats[f + 4],
                        ints[n + 1], ints[n + 2], floats[f + 5], floats[f + 6], floats[f + 7]);
            }
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            if ((count + 1) * FLOATS > floats.length) {
                floats = Arrays.copyOf(floats, floats.length * 2);
                ints = Arrays.copyOf(ints, ints.length * 2);
            }
            int f = count++ * FLOATS;
            floats[f] = x;
            floats[f + 1] = y;
            floats[f + 2] = z;
            ints[(count - 1) * INTS] = -1;
            return this;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
            addVertex(x, y, z);
            setColor(color);
            setUv(u, v);
            ints[(count - 1) * INTS + 1] = overlay;
            ints[(count - 1) * INTS + 2] = light;
            setNormal(normalX, normalY, normalZ);
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return setColor(alpha << 24 | red << 16 | green << 8 | blue);
        }

        @Override
        public VertexConsumer setColor(int color) {
            ints[(count - 1) * INTS] = color;
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            int f = (count - 1) * FLOATS;
            floats[f + 3] = u;
            floats[f + 4] = v;
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            ints[(count - 1) * INTS + 1] = u & 0xFFFF | v << 16;
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            ints[(count - 1) * INTS + 2] = u & 0xFFFF | v << 16;
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            int f = (count - 1) * FLOATS;
            floats[f + 5] = x;
            floats[f + 6] = y;
            floats[f + 7] = z;
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }
    }
}
