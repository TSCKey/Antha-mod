package net.tsckey.dodo.entity.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.custom.BossBodyEntity;
import net.tsckey.dodo.entity.custom.MirajBodyEntity;
import net.tsckey.dodo.entity.custom.MirajBodyEntity.Part;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.client.StaffPieces;

/** Draws Al-Mi'raj bursting, his parts around the horn, and how they become a new staff. */
public class MirajBodyRenderer extends EntityRenderer<MirajBodyEntity> {
    /** As big as the thrown staff, and a little more while it is in pieces. */
    private static final float STAFF_SCALE = AnthaStaffProjectileRenderer.SCALE * 1.7F;
    private static final double FLY_HEIGHT = 3.5;
    private static final float SPREAD = 0.55F;

    private final MirajModel model;
    private final ItemRenderer items;
    private final ItemStack reward = new ItemStack(ModItems.Miraj_Staff);

    public MirajBodyRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new MirajModel(context.bakeLayer(MirajModel.LAYER));
        items = context.getItemRenderer();
    }

    @Override
    public ResourceLocation getTextureLocation(MirajBodyEntity body) {
        return MirajRenderer.TEXTURE;
    }

    /** The parts lie far out of its box, and he may have died on top of a rib. */
    @Override
    public boolean shouldRender(MirajBodyEntity body, Frustum frustum, double x, double y, double z) {
        return body.shouldRender(x, y, z) && frustum.isVisible(body.getBoundingBox().inflate(6.0).expandTowards(body.getOrigin()));
    }

    @Override
    public void render(MirajBodyEntity body, float yaw, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        float fall = body.getFallTime(tickDelta);
        if (fall < MirajBodyEntity.BURST_TICK) {
            drawBeast(body, fall, matrices, vertexConsumers, light);
        } else {
            for (Part part : Part.values()) {
                drawPart(body, part, fall, body.getAbsorbTime(tickDelta), matrices, vertexConsumers, light);
            }
        }
        if (body.isAbsorbed()) {
            drawStaff(body, body.getAbsorbTime(tickDelta), matrices, vertexConsumers);
        }
        super.render(body, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    /** As in LivingEntityRenderer. */
    private static void standUp(PoseStack matrices, float yaw, float scale) {
        matrices.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        matrices.scale(-scale, -scale, scale);
        matrices.translate(0.0F, -1.501F, 0.0F);
    }

    private void drawBeast(MirajBodyEntity body, float ticks, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        Vec3 origin = body.getOrigin();
        matrices.pushPose();
        matrices.translate(origin.x, origin.y, origin.z);
        float swollen = MirajRenderer.SCALE * (1.0F + 0.12F * Mth.square(ticks / MirajBodyEntity.BURST_TICK));
        standUp(matrices, body.getYRot(), swollen);
        model.showDeath(ticks);
        model.renderToBuffer(matrices, vertexConsumers.getBuffer(model.renderType(MirajRenderer.TEXTURE)), light, OverlayTexture.NO_OVERLAY
                /*? if <1.21 {*//*, 1.0F, 1.0F, 1.0F, 1.0F*//*?}*/);
        MirajRenderer.drawEyes(model, matrices, vertexConsumers, light);
        MirajRenderer.drawCracks(model, ticks / 25.0F, matrices, vertexConsumers, light);
        matrices.popPose();
    }

    /** Flies out of him, lies there, and later flies to the staff. */
    private void drawPart(MirajBodyEntity body, Part part, float fall, float time, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        float joined = body.isAbsorbed() ? (time - part.joinTick) / MirajBodyEntity.JOIN_TICKS : 0.0F;
        if (joined >= 1.0F) {
            return;
        }
        joined = Math.max(0.0F, joined);
        float flown = Mth.clamp((fall - MirajBodyEntity.BURST_TICK) / (MirajBodyEntity.LAND_TICK - MirajBodyEntity.BURST_TICK), 0.0F, 1.0F);
        Vec3 ground = part.getOffset(body.getYRot());
        Vec3 place = body.getOrigin().add(0, 1.8, 0).lerp(ground, flown).add(0, Math.sin(flown * Math.PI) * FLY_HEIGHT * (1.0 - flown * 0.4), 0);
        float eased = joined * joined;
        place = place.lerp(new Vec3(0, body.getStaffHeight() + (part == Part.HORN ? 0.6 : 0), 0), eased).add(0, Math.sin(joined * Math.PI) * 0.8, 0);

        matrices.pushPose();
        matrices.translate(place.x, place.y, place.z);
        // Turning over and over in the air, and lying the right way in the end.
        float tumble = (1.0F - flown) * 540.0F;
        boolean horn = part == Part.HORN;
        matrices.mulPose(Axis.YP.rotationDegrees(tumble * 0.7F + eased * 360.0F + part.ordinal() * 73.0F));
        matrices.mulPose(Axis.XP.rotationDegrees(horn ? tumble * 2.0F / 3.0F : tumble));
        if (part == Part.RIGHT_EAR || part == Part.LEFT_EAR) {
            matrices.translate(0, 0.06, 0);
            matrices.mulPose(Axis.XP.rotationDegrees(90.0F));
        }
        if (horn) {
            // Its ring is in the ground.
            matrices.translate(0, -0.12, 0);
        }
        // The ribs bend together, and the hide wraps itself around the shaft.
        float scale = MirajRenderer.SCALE * (1.0F - 0.75F * eased);
        float narrow = part == Part.RIBS || part == Part.HIDE ? 1.0F - 0.6F * joined : 1.0F;
        matrices.scale(narrow, 1.0F + (1.0F - narrow), narrow);
        standUp(matrices, 0.0F, scale);
        model.drawPart(part, matrices, vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(MirajRenderer.TEXTURE)), part == Part.EYE ? LightTexture.FULL_BRIGHT : light);
        matrices.popPose();
    }

    private void drawStaff(MirajBodyEntity body, float time, PoseStack matrices, MultiBufferSource vertexConsumers) {
        float risen = Mth.sin(Math.min(1.0F, time / BossBodyEntity.RISE_TICKS) * Mth.HALF_PI);
        matrices.pushPose();
        matrices.translate(0, Mth.lerp(risen, 1.0F, (float) body.getStaffHeight()), 0);
        matrices.mulPose(Axis.YP.rotationDegrees(time * 7.0F));
        matrices.scale(STAFF_SCALE, STAFF_SCALE, STAFF_SCALE);
        ItemStack staff = body.getStaff();
        if (staff.is(ModItems.Miraj_Staff) || time < BossBodyEntity.RISE_TICKS) {
            items.renderStatic(staff, ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, matrices, vertexConsumers, body.level(), body.getId());
        } else {
            // Every old piece goes when the new one that takes its place arrives.
            float apart = Mth.clamp((time - BossBodyEntity.RISE_TICKS) / (MirajBodyEntity.APART_TICK - BossBodyEntity.RISE_TICKS), 0.0F, 1.0F);
            apart = apart * (2.0F - apart) * SPREAD;
            drawOld(staff, StaffPieces.SHAFT, arrival(time, Part.HIDE), 0, 0, matrices, vertexConsumers, body);
            drawOld(staff, StaffPieces.BODY, arrival(time, Part.EYE), apart, time * 5.0F, matrices, vertexConsumers, body);
            drawOld(staff, StaffPieces.LEGS, arrival(time, Part.RIBS), apart * 1.5F, 120.0F + time * 5.0F, matrices, vertexConsumers, body);
            drawOld(staff, StaffPieces.CROWN, arrival(time, Part.LEFT_LEG), apart * 1.2F, 240.0F + time * 5.0F, matrices, vertexConsumers, body);
            drawNew(StaffPieces.HIDE, arrival(time, Part.HIDE), matrices, vertexConsumers, body);
            drawNew(StaffPieces.STONE, arrival(time, Part.EYE), matrices, vertexConsumers, body);
            drawNew(StaffPieces.HORNS, arrival(time, Part.RIBS), matrices, vertexConsumers, body);
        }
        matrices.popPose();
    }

    /** From 0 to 1 while a part joins the staff. */
    private static float arrival(float time, Part part) {
        return Mth.clamp((time - part.joinTick - MirajBodyEntity.JOIN_TICKS + 4) / 6.0F, 0.0F, 1.0F);
    }

    private void drawOld(ItemStack staff, int piece, float gone, float distance, float angle, PoseStack matrices, MultiBufferSource vertexConsumers, MirajBodyEntity body) {
        if (gone >= 1.0F) {
            return;
        }
        matrices.pushPose();
        matrices.translate(Mth.cos(angle * Mth.DEG_TO_RAD) * distance, 0, Mth.sin(angle * Mth.DEG_TO_RAD) * distance);
        matrices.scale(1.0F - gone, 1.0F - gone, 1.0F - gone);
        StaffPieces.draw(items, staff, piece, matrices, vertexConsumers, body.level());
        matrices.popPose();
    }

    private void drawNew(int piece, float there, PoseStack matrices, MultiBufferSource vertexConsumers, MirajBodyEntity body) {
        if (there <= 0.0F) {
            return;
        }
        matrices.pushPose();
        // Wide at first, then it closes around the staff.
        float width = there * (1.0F + Mth.sin(there * Mth.PI) * 0.8F);
        matrices.scale(width, there, width);
        StaffPieces.draw(items, reward, piece, matrices, vertexConsumers, body.level());
        matrices.popPose();
    }
}
