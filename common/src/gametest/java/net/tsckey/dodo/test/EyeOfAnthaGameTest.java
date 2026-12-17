package net.tsckey.dodo.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.entity.custom.EyeOfAnthaEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.EyeOfAnthaItem;

public class EyeOfAnthaGameTest {
    private static EyeOfAnthaEntity launch(GameTestHelper context, Vec3 from, BlockPos offset, boolean breaks) {
        // The eye would freeze when it flies into an unloaded chunk.
        ChunkPos.rangeClosed(new ChunkPos(BlockPos.containing(from)), 2).forEach(chunk -> context.getLevel().setChunkForced(chunk.x, chunk.z, true));
        EyeOfAnthaEntity eye = EyeOfAnthaEntity.launch(context.getLevel(), from.x, from.y, from.z,
                new ItemStack(ModItems.Antha_Eye, 3), BlockPos.containing(from).offset(offset));
        eye.setBreaks(breaks);
        return eye;
    }

    private static int dropped(GameTestHelper context, Vec3 around) {
        return context.getLevel().getEntitiesOfClass(ItemEntity.class, AABB.ofSize(around, 40, 120, 40), item -> item.getItem().is(ModItems.Antha_Eye))
                .stream().mapToInt(item -> item.getItem().getCount()).sum();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void eyeLooksForArks(GameTestHelper context) {
        var structures = context.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
        var located = structures.getTag(EyeOfAnthaItem.LOCATED).orElseThrow();
        context.assertTrue(located.size() == 1 && located.get(0).is(ResourceLocation.fromNamespaceAndPath(Antha.MOD_ID, "ark")), "should look for the ark only");
        context.succeed();
    }

    /** The test world is flat and has no arks. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void eyeIsKeptWithoutAnArk(GameTestHelper context) {
        Player player = context.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(context.absoluteVec(new Vec3(4, 3, 4)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.Antha_Eye, 2));
        ModItems.Antha_Eye.use(context.getLevel(), player, InteractionHand.MAIN_HAND);
        context.assertTrue(player.getMainHandItem().getCount() == 2, "the eye should not be used up");
        context.succeed();
    }

    /** Counts the eye's own ticks, because the area can start ticking later than the test. */
    private static void watch(GameTestHelper context, EyeOfAnthaEntity eye, int checkAge, Runnable inFlight, Runnable afterFlight) {
        boolean[] checked = new boolean[1];
        context.onEachTick(() -> {
            if (eye.isRemoved()) {
                context.assertTrue(checked[0], "the flight ended too early, at age " + eye.tickCount);
                afterFlight.run();
                context.succeed();
            } else if (eye.tickCount >= checkAge && !checked[0]) {
                inFlight.run();
                checked[0] = true;
            }
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, timeoutTicks = 400, batch = "eyeFarAway")
    public void eyeFliesTowardsArkAndDrops(GameTestHelper context) {
        Vec3 from = context.absoluteVec(new Vec3(4, 3, 4));
        EyeOfAnthaEntity eye = launch(context, from, new BlockPos(3000, 100, 0), false);
        watch(context, eye, 60, () -> {
            Vec3 moved = eye.position().subtract(from);
            context.assertTrue(moved.x > 4 && Math.abs(moved.z) < 1 && moved.y > 4, "should fly up and towards the ark, moved " + moved);
        }, () -> context.assertTrue(dropped(context, from) == 1, "should drop one eye, got " + dropped(context, from)));
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, timeoutTicks = 400, batch = "eyeBelow")
    public void eyeRisesBelowArkAndCanShatter(GameTestHelper context) {
        Vec3 from = context.absoluteVec(new Vec3(4, 3, 4));
        EyeOfAnthaEntity eye = launch(context, from, new BlockPos(0, 70, 0), true);
        watch(context, eye, 75, () -> {
            Vec3 moved = eye.position().subtract(from);
            context.assertTrue(moved.y > 20 && moved.horizontalDistance() < 2, "should fly straight up, moved " + moved);
        }, () -> context.assertTrue(dropped(context, from) == 0, "should shatter without a drop"));
    }
}
