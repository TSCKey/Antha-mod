package net.tsckey.dodo.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.StaffMode;

import java.util.List;

public class AnthaStaffGameTest {
    private static Player player(GameTestHelper context, Vec3 pos, ItemStack held) {
        Player player = AnthaGameTests.player(context);
        Vec3 abs = context.absoluteVec(pos);
        player.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static ItemStack staff(StaffMode mode) {
        ItemStack stack = new ItemStack(ModItems.Antha_Staff);
        AnthaStaff.setMode(stack, mode);
        return stack;
    }

    /** Holds the use button for the given time, then releases it. */
    private static void charge(GameTestHelper context, Player player, int ticks) {
        ItemStack stack = player.getMainHandItem();
        stack.use(context.getLevel(), player, InteractionHand.MAIN_HAND);
        if (player.isUsingItem()) {
            stack.releaseUsing(context.getLevel(), player, stack.getUseDuration(/*? if >=1.21 {*/player/*?}*/) - ticks);
            player.stopUsingItem();
        }
    }

    /** A motionless mob with 100 health and no armor, so damage can be read off exactly. */
    private static Mob dummy(GameTestHelper context, double x, double y, double z) {
        return dummy(context, EntityType.HUSK, x, y, z);
    }

    private static Mob dummy(GameTestHelper context, EntityType<? extends Mob> type, double x, double y, double z) {
        Mob mob = context.spawnWithNoFreeWill(type, new Vec3(x, y, z));
        mob.setNoAi(true);
        mob.setNoGravity(true);
        mob.getAttribute(Attributes.ARMOR).setBaseValue(0);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        mob.setHealth(100);
        return mob;
    }

    private static AnthaStaffProjectileEntity fire(GameTestHelper context, LivingEntity thrower, ItemStack stack, Vec3 from, Vec3 velocity) {
        AnthaStaffProjectileEntity staff = new AnthaStaffProjectileEntity(context.getLevel(), thrower, stack);
        staff.setPos(context.absoluteVec(from));
        staff.setDeltaMovement(velocity);
        staff.pickup = AbstractArrow.Pickup.ALLOWED;
        context.getLevel().addFreshEntity(staff);
        return staff;
    }

    private static void floor(GameTestHelper context) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                context.setBlock(new BlockPos(x, 1, z), Blocks.DIRT);
            }
        }
    }

    private static void equal(GameTestHelper context, float expected, float actual, String what) {
        context.assertTrue(Math.abs(expected - actual) < 0.01F, what + ": expected " + expected + " but was " + actual);
    }

    //? if >=1.21 {
    private static Holder<Enchantment> enchantment(GameTestHelper context, ResourceKey<Enchantment> key) {
        return context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(key);
    }
    //?} else {
    /*private static Enchantment enchantment(GameTestHelper context, Enchantment enchantment) {
        return enchantment;
    }
    *///?}

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void thrownAnthaStaffOnlyHurtsWhoItHits(GameTestHelper context) {
        Mob thrower = dummy(context, 3, 2, 4);
        Mob target = dummy(context, 4, 2, 5);
        Mob near = dummy(context, 6, 2, 5);
        fire(context, thrower, staff(StaffMode.THROW), new Vec3(4, 3, 3), new Vec3(0, 0, 1.5));
        context.runAtTickTime(15, () -> {
            equal(context, 94, target.getHealth(), "target health");
            equal(context, 100, near.getHealth(), "nearby mob health");
            context.assertFalse(target.isOnFire(), "the target should not burn");
            context.succeed();
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void thrownSlayedStaffExplodes(GameTestHelper context) {
        floor(context);
        Mob thrower = dummy(context, 3, 2, 4);
        Mob target = dummy(context, 4, 2, 5);
        Mob near = dummy(context, 6, 2, 5);
        Mob far = dummy(context, 0.5, 2, 0.5);
        AnthaStaffProjectileEntity staff = fire(context, thrower, new ItemStack(ModItems.Slayed_Staff), new Vec3(4, 3, 3), new Vec3(0, 0, 1.5));
        context.runAtTickTime(15, () -> {
            equal(context, 92, target.getHealth(), "target health");
            equal(context, 92, near.getHealth(), "nearby mob health");
            context.assertTrue(target.isOnFire() && near.isOnFire() && !thrower.isOnFire(), "everyone hit should burn");
            equal(context, 100, far.getHealth(), "distant mob health");
            equal(context, 100, thrower.getHealth(), "thrower health");
            context.assertTrue(staff.isAlive(), "the staff should still exist to be picked up");
            for (int x = 0; x < 8; x++) {
                for (int z = 0; z < 8; z++) {
                    context.assertBlockPresent(Blocks.DIRT, new BlockPos(x, 1, z));
                }
            }
            context.succeed();
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void thrownKalkabotStaffSplashes(GameTestHelper context) {
        floor(context);
        Mob thrower = dummy(context, 3, 2, 4);
        Mob target = dummy(context, EntityType.PILLAGER, 4, 2, 5);
        Mob near = dummy(context, EntityType.PILLAGER, 6, 2, 5);
        Mob far = dummy(context, EntityType.PILLAGER, 0.5, 2, 0.5);
        fire(context, thrower, new ItemStack(ModItems.Kalkabot_Staff), new Vec3(4, 3, 3), new Vec3(0, 0, 1.5));
        // Before the poison itself hurts.
        boolean[] hit = {false};
        context.onEachTick(() -> {
            if (!hit[0] && target.getHealth() < 100) {
                hit[0] = true;
                equal(context, 90, target.getHealth(), "target health");
                equal(context, 90, near.getHealth(), "nearby mob health");
                for (Mob mob : List.of(target, near)) {
                    var poison = mob.getEffect(MobEffects.POISON);
                    context.assertTrue(poison != null && poison.getAmplifier() == 1 && Math.abs(poison.getDuration() - 100) <= 2, "Poison II for 5 seconds, not " + poison);
                    context.assertFalse(mob.isOnFire(), "should not burn");
                }
            }
        });
        context.runAtTickTime(15, () -> {
            context.assertTrue(hit[0] && !far.hasEffect(MobEffects.POISON), "only those close by");
            equal(context, 100, far.getHealth(), "distant mob health");
            equal(context, 100, thrower.getHealth(), "thrower health");
            context.succeed();
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void thrownStaffKeepsItemData(GameTestHelper context) {
        floor(context);
        ItemStack stack = staff(StaffMode.THROW);
        stack.enchant(enchantment(context, Enchantments.SHARPNESS), 5);
        stack.setDamageValue(40);
        AnthaItemsGameTest.name(stack, "Bob");
        Player thrower = player(context, new Vec3(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, stack, new Vec3(4, 3, 4), new Vec3(0, -1, 0));
        context.runAtTickTime(20, () -> {
            staff.playerTouch(thrower);
            context.assertTrue(ItemStack.matches(stack, thrower.getMainHandItem()),
                    "picked up staff should match the thrown one, got " + thrower.getMainHandItem());
            context.assertTrue(staff.isRemoved(), "the thrown staff should be gone after pickup");
            context.succeed();
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE, timeoutTicks = 1400)
    public void staffWaitsForDeadThrower(GameTestHelper context) {
        floor(context);
        Player thrower = player(context, new Vec3(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3(4, 3, 4), new Vec3(0, -1, 0));
        thrower.setHealth(0);
        context.runAtTickTime(1300, () -> {
            context.assertTrue(staff.isAlive() && staff.isGrounded(), "staff should wait in the ground");
            context.succeed();
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void landedSideSurvivesSave(GameTestHelper context) {
        for (int y = 1; y < 6; y++) {
            context.setBlock(new BlockPos(6, y, 4), Blocks.STONE);
        }
        Player thrower = player(context, new Vec3(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3(4, 4.5, 4.5), new Vec3(1.5, 0, 0));
        context.runAtTickTime(5, () -> {
            context.assertTrue(staff.isGrounded(), "staff should be stuck in the wall");
            context.assertTrue(staff.getLandedSide() == Direction.WEST, "landed side was " + staff.getLandedSide());
            AnthaStaffProjectileEntity loaded = new AnthaStaffProjectileEntity(ModEntities.Antha_Staff, context.getLevel());
            loaded.load(staff.saveWithoutId(new CompoundTag()));
            context.assertTrue(loaded.getLandedSide() == Direction.WEST, "landed side after reload was " + loaded.getLandedSide());
            context.succeed();
        });
    }

    private static void assertReturned(GameTestHelper context, AnthaStaffProjectileEntity staff, Player thrower) {
        context.assertTrue(staff.isNoPhysics(), "staff should be returning");
        context.assertTrue(staff.distanceTo(thrower) < 2, "staff is still " + staff.distanceTo(thrower) + " blocks away");
        staff.playerTouch(thrower);
        context.assertTrue(staff.isRemoved() && thrower.getMainHandItem().is(ModItems.Antha_Staff), "staff should be back in hand");
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffReturnsAfterHittingBlock(GameTestHelper context) {
        floor(context);
        Player thrower = player(context, new Vec3(1, 2, 1), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3(6, 4, 6), new Vec3(0, -2.5, 0));
        double[] lowest = {Double.MAX_VALUE};
        context.onEachTick(() -> lowest[0] = Math.min(lowest[0], staff.getY()));
        context.succeedWhen(() -> {
            assertReturned(context, staff, thrower);
            context.assertTrue(lowest[0] > context.absoluteVec(new Vec3(0, 1, 0)).y, "staff sank through the floor before returning");
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffReturnsAfterHittingMob(GameTestHelper context) {
        floor(context);
        Mob target = dummy(context, 4, 2, 6.5);
        Player thrower = player(context, new Vec3(4, 2, 1), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3(4, 3, 3), new Vec3(0, 0, 1.5));
        context.succeedWhen(() -> {
            equal(context, 94, target.getHealth(), "target health");
            assertReturned(context, staff, thrower);
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffReturnsFromVoid(GameTestHelper context) {
        Player thrower = player(context, new Vec3(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3(4, 2, 4), new Vec3(0, -1, 0));
        staff.setPos(staff.getX(), context.getLevel().getMinBuildHeight() - 5, staff.getZ());
        context.succeedWhen(() -> assertReturned(context, staff, thrower));
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void sneakUseSwitchesMode(GameTestHelper context) {
        Player player = player(context, new Vec3(4, 2, 4), new ItemStack(ModItems.Antha_Staff));
        ItemStack stack = player.getMainHandItem();
        context.assertTrue(AnthaStaff.getMode(stack) == StaffMode.THROW, "staff should start in throw mode");
        player.setShiftKeyDown(true);
        stack.use(context.getLevel(), player, InteractionHand.MAIN_HAND);
        context.assertTrue(AnthaStaff.getMode(stack) == StaffMode.LAUNCH, "first switch should select launch");
        context.assertFalse(player.isUsingItem(), "switching should not start a charge");
        stack.use(context.getLevel(), player, InteractionHand.MAIN_HAND);
        context.assertTrue(AnthaStaff.getMode(stack) == StaffMode.THROW, "second switch should select throw");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void throwRemovesStaffFromHand(GameTestHelper context) {
        Player player = player(context, new Vec3(4, 3, 1), staff(StaffMode.THROW));
        charge(context, player, 10);
        context.assertTrue(player.getInventory().isEmpty(), "the staff should leave the inventory");
        List<AnthaStaffProjectileEntity> thrown = context.getLevel().getEntitiesOfClass(AnthaStaffProjectileEntity.class,
                player.getBoundingBox().inflate(3), Entity::isAlive);
        context.assertTrue(thrown.size() == 1, "expected one thrown staff, found " + thrown.size());
        context.assertTrue(thrown.get(0).getPickupItemStackOrigin().getDamageValue() == 1, "a throw should cost 1 durability");
        thrown.get(0).discard();
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void shortChargeDoesNothing(GameTestHelper context) {
        for (StaffMode mode : StaffMode.values()) {
            Player player = player(context, new Vec3(4, 3, 1), staff(mode));
            charge(context, player, 9);
            context.assertTrue(player.getMainHandItem().is(ModItems.Antha_Staff), "staff should stay in hand");
            context.assertFalse(player.isAutoSpinAttack(), "player should not launch");
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void launchWorksWithoutWater(GameTestHelper context) {
        Player player = player(context, new Vec3(4, 3, 1), staff(StaffMode.LAUNCH));
        context.assertFalse(player.isInWaterOrRain(), "test must run dry");
        charge(context, player, 10);
        context.assertTrue(player.isAutoSpinAttack(), "player should be launched");
        equal(context, 2.25F, (float) player.getDeltaMovement().length(), "launch speed");
        context.assertTrue(player.getCooldowns().isOnCooldown(ModItems.Antha_Staff), "cooldown should start");
        for (int i = 0; i < 20; i++) {
            player.getCooldowns().tick();
        }
        context.assertFalse(player.getCooldowns().isOnCooldown(ModItems.Antha_Staff), "cooldown should last 1 second");
        context.assertTrue(player.getMainHandItem().getDamageValue() == 1, "a launch should cost 1 durability");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void launchCollisionDamages(GameTestHelper context) {
        Mob target = dummy(context, 4, 3, 4);
        Player player = player(context, new Vec3(4, 3, 1), staff(StaffMode.LAUNCH));
        for (int i = 0; i < 30; i++) {
            player.tick(); // applies the held item's attributes and fills the attack meter
        }
        player.moveTo(target.getX(), target.getY(), target.getZ() - 0.5, 0.0F, 0.0F);
        player.setDeltaMovement(Vec3.ZERO); // falling would make it a critical hit
        player.fallDistance = 0;
        charge(context, player, 10);
        player.aiStep();
        equal(context, 92, target.getHealth(), "target health");
        context.assertFalse(player.isAutoSpinAttack(), "hitting a mob should end the launch");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffsBurnOrPoison(GameTestHelper context) {
        for (Item item : ModItems.STAFFS) {
            Mob target = dummy(context, EntityType.PILLAGER, 4, 3, 4);
            Player player = player(context, new Vec3(4, 3, 3), new ItemStack(item));
            for (int i = 0; i < 30; i++) {
                player.tick();
            }
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0;
            player.attack(target);
            equal(context, 100 - meleeDamage(item), target.getHealth(), "health after a hit with " + item);
            equal(context, item == ModItems.Slayed_Staff ? 80 : 0, Math.max(0, target.getRemainingFireTicks()), "burning after a hit with " + item);
            var poison = target.getEffect(MobEffects.POISON);
            context.assertTrue(item == ModItems.Kalkabot_Staff ? poison != null && poison.getAmplifier() == 1 && poison.getDuration() == 100 : poison == null, item + " poison: " + poison);
            target.discard();
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void nearlyBrokenStaffCannotBeUsed(GameTestHelper context) {
        for (StaffMode mode : StaffMode.values()) {
            ItemStack stack = staff(mode);
            stack.setDamageValue(stack.getMaxDamage() - 1);
            Player player = player(context, new Vec3(4, 3, 1), stack);
            charge(context, player, 20);
            context.assertTrue(player.getMainHandItem() == stack && !stack.isEmpty(), "staff should stay in hand");
            context.assertFalse(player.isAutoSpinAttack(), "player should not launch");
        }
        context.succeed();
    }

    private static float meleeDamage(Item staff) {
        return staff == ModItems.Slayed_Staff ? 13 : staff == ModItems.Kalkabot_Staff ? 15 : 11;
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffHasConfiguredStats(GameTestHelper context) {
        for (Item item : ModItems.STAFFS) {
            Player player = player(context, new Vec3(4, 3, 1), new ItemStack(item));
            player.tick();
            equal(context, meleeDamage(item), (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE), item + " attack damage");
            equal(context, 1, (float) player.getAttributeValue(Attributes.ATTACK_SPEED), item + " attack speed");
            ItemStack stack = player.getMainHandItem();
            equal(context, 367, stack.getMaxDamage(), item + " durability");
            equal(context, 1, stack.getMaxStackSize(), item + " stack size");
            context.assertTrue(item.isValidRepairItem(stack, new ItemStack(ModItems.Antha_Head)), "heads should repair " + item);
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void acceptsSwordEnchantmentsOnly(GameTestHelper context) {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        for (Item item : ModItems.STAFFS) {
            ItemStack staff = new ItemStack(item);
            context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).holders().forEach(entry ->
                    context.assertTrue(entry.value().canEnchant(sword) == entry.value().canEnchant(staff),
                            entry.key().location() + " should treat " + item + " like a sword"));
            context.assertTrue(enchantment(context, Enchantments.SWEEPING_EDGE)/*? if >=1.21 {*/.value()/*?}*/.canEnchant(staff), "sweeping edge");
            context.assertFalse(enchantment(context, Enchantments.RIPTIDE)/*? if >=1.21 {*/.value()/*?}*/.canEnchant(staff), "riptide");
        }
        context.succeed();
    }

    /** A thrown variant has to look like itself on every client, and come back as itself. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void thrownVariantsStayThemselves(GameTestHelper context) {
        for (Item item : ModItems.STAFFS) {
            Player thrower = player(context, new Vec3(4, 3, 4), ItemStack.EMPTY);
            AnthaStaffProjectileEntity staff = fire(context, thrower, new ItemStack(item), new Vec3(4, 4, 4), Vec3.ZERO);
            AnthaStaffProjectileEntity loaded = new AnthaStaffProjectileEntity(ModEntities.Antha_Staff, context.getLevel());
            loaded.load(staff.saveWithoutId(new CompoundTag()));
            staff.discard();
            for (AnthaStaffProjectileEntity thrown : List.of(staff, loaded)) {
                context.assertTrue(thrown.getDisplayedStack().is(item), "a thrown " + item + " looks like " + thrown.getDisplayedStack());
                context.assertTrue(thrown.getPickupItemStackOrigin().is(item), "a thrown " + item + " comes back as " + thrown.getPickupItemStackOrigin());
            }
        }
        context.succeed();
    }
}
