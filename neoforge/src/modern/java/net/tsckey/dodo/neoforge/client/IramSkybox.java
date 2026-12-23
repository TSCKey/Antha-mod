package net.tsckey.dodo.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.tsckey.dodo.iram.client.IramSky;
import net.tsckey.dodo.item.client.StaffTwirl;
import org.joml.Matrix4fc;

final class IramSkybox implements CustomSkyboxRenderer {
    @Override
    public boolean renderSky(LevelRenderState level, SkyRenderState sky, Matrix4fc view, Runnable setupFog) {
        float tickDelta = StaffTwirl.getTickDelta();
        // The game has already turned everything the way the camera looks.
        IramSky.render(new PoseStack(), Minecraft.getInstance().level.getGameTime() % 24000 + tickDelta, tickDelta);
        return true;
    }
}
