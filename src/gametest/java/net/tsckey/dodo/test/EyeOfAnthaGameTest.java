package net.tsckey.dodo.test;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.EyeOfAnthaItem;

public class EyeOfAnthaGameTest implements FabricGameTest {
    private static EyeOfAnthaEntity launch(TestContext context, Vec3d from, BlockPos offset, boolean breaks) {
        // The eye would freeze when it flies into an unloaded chunk.
        ChunkPos.stream(new ChunkPos(BlockPos.ofFloored(from)), 2).forEach(chunk -> context.getWorld().setChunkForced(chunk.x, chunk.z, true));
        EyeOfAnthaEntity eye = EyeOfAnthaEntity.launch(context.getWorld(), from.x, from.y, from.z,
                new ItemStack(ModItems.Antha_Eye, 3), BlockPos.ofFloored(from).add(offset));
        eye.setBreaks(breaks);
        return eye;
    }

    private static int dropped(TestContext context, Vec3d around) {
        return context.getWorld().getEntitiesByClass(ItemEntity.class, Box.of(around, 40, 120, 40), item -> item.getStack().isOf(ModItems.Antha_Eye))
                .stream().mapToInt(item -> item.getStack().getCount()).sum();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void eyeLooksForArks(TestContext context) {
        var structures = context.getWorld().getRegistryManager().get(RegistryKeys.STRUCTURE);
        var located = structures.getEntryList(EyeOfAnthaItem.LOCATED).orElseThrow();
        context.assertTrue(located.size() == 1 && located.get(0).matchesId(Identifier.of(Antha.MOD_ID, "ark")), "should look for the ark only");
        context.complete();
    }

    /** The test world is flat and has no arks. */
    @GameTest(templateName = EMPTY_STRUCTURE)
    public void eyeIsKeptWithoutAnArk(TestContext context) {
        PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
        player.setPosition(context.getAbsolute(new Vec3d(4, 3, 4)));
        player.setStackInHand(Hand.MAIN_HAND, new ItemStack(ModItems.Antha_Eye, 2));
        ModItems.Antha_Eye.use(context.getWorld(), player, Hand.MAIN_HAND);
        context.assertTrue(player.getMainHandStack().getCount() == 2, "the eye should not be used up");
        context.complete();
    }

    /** Counts the eye's own ticks, because the area can start ticking later than the test. */
    private static void watch(TestContext context, EyeOfAnthaEntity eye, int checkAge, Runnable inFlight, Runnable afterFlight) {
        boolean[] checked = new boolean[1];
        context.forEachRemainingTick(() -> {
            if (eye.isRemoved()) {
                context.assertTrue(checked[0], "the flight ended too early, at age " + eye.age);
                afterFlight.run();
                context.complete();
            } else if (eye.age >= checkAge && !checked[0]) {
                inFlight.run();
                checked[0] = true;
            }
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400, batchId = "eyeFarAway")
    public void eyeFliesTowardsArkAndDrops(TestContext context) {
        Vec3d from = context.getAbsolute(new Vec3d(4, 3, 4));
        EyeOfAnthaEntity eye = launch(context, from, new BlockPos(3000, 100, 0), false);
        watch(context, eye, 60, () -> {
            Vec3d moved = eye.getPos().subtract(from);
            context.assertTrue(moved.x > 4 && Math.abs(moved.z) < 1 && moved.y > 4, "should fly up and towards the ark, moved " + moved);
        }, () -> context.assertTrue(dropped(context, from) == 1, "should drop one eye, got " + dropped(context, from)));
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 400, batchId = "eyeBelow")
    public void eyeRisesBelowArkAndCanShatter(TestContext context) {
        Vec3d from = context.getAbsolute(new Vec3d(4, 3, 4));
        EyeOfAnthaEntity eye = launch(context, from, new BlockPos(0, 70, 0), true);
        watch(context, eye, 75, () -> {
            Vec3d moved = eye.getPos().subtract(from);
            context.assertTrue(moved.y > 20 && moved.horizontalLength() < 2, "should fly straight up, moved " + moved);
        }, () -> context.assertTrue(dropped(context, from) == 0, "should shatter without a drop"));
    }
}
