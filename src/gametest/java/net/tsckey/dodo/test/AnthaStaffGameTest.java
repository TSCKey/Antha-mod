package net.tsckey.dodo.test;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.item.ModComponents;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.StaffMode;

import java.util.List;

public class AnthaStaffGameTest implements FabricGameTest {
    private static PlayerEntity player(TestContext context, Vec3d pos, ItemStack held) {
        PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
        Vec3d abs = context.getAbsolute(pos);
        player.refreshPositionAndAngles(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        player.setStackInHand(Hand.MAIN_HAND, held);
        return player;
    }

    private static ItemStack staff(StaffMode mode) {
        ItemStack stack = new ItemStack(ModItems.Antha_Staff);
        stack.set(ModComponents.STAFF_MODE, mode);
        return stack;
    }

    /** Holds the use button for the given time, then releases it. */
    private static void charge(TestContext context, PlayerEntity player, int ticks) {
        ItemStack stack = player.getMainHandStack();
        stack.use(context.getWorld(), player, Hand.MAIN_HAND);
        if (player.isUsingItem()) {
            stack.onStoppedUsing(context.getWorld(), player, stack.getMaxUseTime(player) - ticks);
            player.clearActiveItem();
        }
    }

    /** A motionless mob with 100 health and no armor, so damage can be read off exactly. */
    private static MobEntity dummy(TestContext context, double x, double y, double z) {
        MobEntity mob = context.spawnMob(EntityType.HUSK, new Vec3d(x, y, z));
        mob.setAiDisabled(true);
        mob.setNoGravity(true);
        mob.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0);
        mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(100);
        mob.setHealth(100);
        return mob;
    }

    private static AnthaStaffProjectileEntity fire(TestContext context, LivingEntity thrower, ItemStack stack, Vec3d from, Vec3d velocity) {
        AnthaStaffProjectileEntity staff = new AnthaStaffProjectileEntity(context.getWorld(), thrower, stack);
        staff.setPosition(context.getAbsolute(from));
        staff.setVelocity(velocity);
        staff.pickupType = PersistentProjectileEntity.PickupPermission.ALLOWED;
        context.getWorld().spawnEntity(staff);
        return staff;
    }

    private static void floor(TestContext context) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                context.setBlockState(new BlockPos(x, 1, z), Blocks.DIRT);
            }
        }
    }

    private static void equal(TestContext context, float expected, float actual, String what) {
        context.assertTrue(Math.abs(expected - actual) < 0.01F, what + ": expected " + expected + " but was " + actual);
    }

    private static RegistryEntry<Enchantment> enchantment(TestContext context, RegistryKey<Enchantment> key) {
        return context.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).entryOf(key);
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void thrownStaffExplodes(TestContext context) {
        floor(context);
        MobEntity thrower = dummy(context, 3, 2, 4);
        MobEntity target = dummy(context, 4, 2, 5);
        MobEntity near = dummy(context, 6, 2, 5);
        MobEntity far = dummy(context, 0.5, 2, 0.5);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3d(4, 3, 3), new Vec3d(0, 0, 1.5));
        context.runAtTick(15, () -> {
            equal(context, 88, target.getHealth(), "target health");
            equal(context, 88, near.getHealth(), "nearby mob health");
            equal(context, 100, far.getHealth(), "distant mob health");
            equal(context, 100, thrower.getHealth(), "thrower health");
            context.assertTrue(staff.isAlive(), "the staff should still exist to be picked up");
            for (int x = 0; x < 8; x++) {
                for (int z = 0; z < 8; z++) {
                    context.expectBlock(Blocks.DIRT, new BlockPos(x, 1, z));
                }
            }
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void thrownStaffKeepsItemData(TestContext context) {
        floor(context);
        ItemStack stack = staff(StaffMode.THROW);
        stack.addEnchantment(enchantment(context, Enchantments.SHARPNESS), 5);
        stack.setDamage(40);
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal("Bob"));
        PlayerEntity thrower = player(context, new Vec3d(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, stack, new Vec3d(4, 3, 4), new Vec3d(0, -1, 0));
        context.runAtTick(20, () -> {
            staff.onPlayerCollision(thrower);
            context.assertTrue(ItemStack.areEqual(stack, thrower.getMainHandStack()),
                    "picked up staff should match the thrown one, got " + thrower.getMainHandStack().getComponents());
            context.assertTrue(staff.isRemoved(), "the thrown staff should be gone after pickup");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE, tickLimit = 1400)
    public void staffWaitsForDeadThrower(TestContext context) {
        floor(context);
        PlayerEntity thrower = player(context, new Vec3d(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3d(4, 3, 4), new Vec3d(0, -1, 0));
        thrower.setHealth(0);
        context.runAtTick(1300, () -> {
            context.assertTrue(staff.isAlive() && staff.isGrounded(), "staff should wait in the ground");
            context.complete();
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void landedSideSurvivesSave(TestContext context) {
        for (int y = 1; y < 6; y++) {
            context.setBlockState(new BlockPos(6, y, 4), Blocks.STONE);
        }
        PlayerEntity thrower = player(context, new Vec3d(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3d(4, 4.5, 4.5), new Vec3d(1.5, 0, 0));
        context.runAtTick(5, () -> {
            context.assertTrue(staff.isGrounded(), "staff should be stuck in the wall");
            context.assertTrue(staff.getLandedSide() == Direction.WEST, "landed side was " + staff.getLandedSide());
            AnthaStaffProjectileEntity loaded = new AnthaStaffProjectileEntity(ModEntities.Antha_Staff, context.getWorld());
            loaded.readNbt(staff.writeNbt(new NbtCompound()));
            context.assertTrue(loaded.getLandedSide() == Direction.WEST, "landed side after reload was " + loaded.getLandedSide());
            context.complete();
        });
    }

    private static void assertReturned(TestContext context, AnthaStaffProjectileEntity staff, PlayerEntity thrower) {
        context.assertTrue(staff.isNoClip(), "staff should be returning");
        context.assertTrue(staff.distanceTo(thrower) < 2, "staff is still " + staff.distanceTo(thrower) + " blocks away");
        staff.onPlayerCollision(thrower);
        context.assertTrue(staff.isRemoved() && thrower.getMainHandStack().isOf(ModItems.Antha_Staff), "staff should be back in hand");
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void staffReturnsAfterHittingBlock(TestContext context) {
        floor(context);
        PlayerEntity thrower = player(context, new Vec3d(1, 2, 1), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3d(6, 4, 6), new Vec3d(0, -2.5, 0));
        double[] lowest = {Double.MAX_VALUE};
        context.forEachRemainingTick(() -> lowest[0] = Math.min(lowest[0], staff.getY()));
        context.addInstantFinalTask(() -> {
            assertReturned(context, staff, thrower);
            context.assertTrue(lowest[0] > context.getAbsolute(new Vec3d(0, 1, 0)).y, "staff sank through the floor before returning");
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void staffReturnsAfterHittingMob(TestContext context) {
        floor(context);
        MobEntity target = dummy(context, 4, 2, 6.5);
        PlayerEntity thrower = player(context, new Vec3d(4, 2, 1), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3d(4, 3, 3), new Vec3d(0, 0, 1.5));
        context.addInstantFinalTask(() -> {
            equal(context, 88, target.getHealth(), "target health");
            assertReturned(context, staff, thrower);
        });
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void staffReturnsFromVoid(TestContext context) {
        PlayerEntity thrower = player(context, new Vec3d(4, 2, 4), ItemStack.EMPTY);
        AnthaStaffProjectileEntity staff = fire(context, thrower, staff(StaffMode.THROW), new Vec3d(4, 2, 4), new Vec3d(0, -1, 0));
        staff.setPosition(staff.getX(), context.getWorld().getBottomY() - 5, staff.getZ());
        context.addInstantFinalTask(() -> assertReturned(context, staff, thrower));
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void sneakUseSwitchesMode(TestContext context) {
        PlayerEntity player = player(context, new Vec3d(4, 2, 4), new ItemStack(ModItems.Antha_Staff));
        ItemStack stack = player.getMainHandStack();
        context.assertTrue(AnthaStaff.getMode(stack) == StaffMode.THROW, "staff should start in throw mode");
        player.setSneaking(true);
        stack.use(context.getWorld(), player, Hand.MAIN_HAND);
        context.assertTrue(AnthaStaff.getMode(stack) == StaffMode.RIPTIDE, "first switch should select riptide");
        context.assertFalse(player.isUsingItem(), "switching should not start a charge");
        stack.use(context.getWorld(), player, Hand.MAIN_HAND);
        context.assertTrue(AnthaStaff.getMode(stack) == StaffMode.THROW, "second switch should select throw");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void throwRemovesStaffFromHand(TestContext context) {
        PlayerEntity player = player(context, new Vec3d(4, 3, 1), staff(StaffMode.THROW));
        charge(context, player, 10);
        context.assertTrue(player.getInventory().isEmpty(), "the staff should leave the inventory");
        List<AnthaStaffProjectileEntity> thrown = context.getWorld().getEntitiesByClass(AnthaStaffProjectileEntity.class,
                player.getBoundingBox().expand(3), Entity::isAlive);
        context.assertTrue(thrown.size() == 1, "expected one thrown staff, found " + thrown.size());
        context.assertTrue(thrown.getFirst().getItemStack().getDamage() == 1, "a throw should cost 1 durability");
        thrown.getFirst().discard();
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void shortChargeDoesNothing(TestContext context) {
        for (StaffMode mode : StaffMode.values()) {
            PlayerEntity player = player(context, new Vec3d(4, 3, 1), staff(mode));
            charge(context, player, 9);
            context.assertTrue(player.getMainHandStack().isOf(ModItems.Antha_Staff), "staff should stay in hand");
            context.assertFalse(player.isUsingRiptide(), "player should not launch");
        }
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void launchWorksWithoutWater(TestContext context) {
        PlayerEntity player = player(context, new Vec3d(4, 3, 1), staff(StaffMode.RIPTIDE));
        context.assertFalse(player.isTouchingWaterOrRain(), "test must run dry");
        charge(context, player, 10);
        context.assertTrue(player.isUsingRiptide(), "player should be launched");
        equal(context, 2.25F, (float) player.getVelocity().length(), "launch speed");
        context.assertTrue(player.getItemCooldownManager().isCoolingDown(ModItems.Antha_Staff), "cooldown should start");
        for (int i = 0; i < 20; i++) {
            player.getItemCooldownManager().update();
        }
        context.assertFalse(player.getItemCooldownManager().isCoolingDown(ModItems.Antha_Staff), "cooldown should last 1 second");
        context.assertTrue(player.getMainHandStack().getDamage() == 1, "a launch should cost 1 durability");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void launchCollisionDamages(TestContext context) {
        MobEntity target = dummy(context, 4, 3, 4);
        PlayerEntity player = player(context, new Vec3d(4, 3, 1), staff(StaffMode.RIPTIDE));
        for (int i = 0; i < 30; i++) {
            player.tick(); // applies the held item's attributes and fills the attack meter
        }
        player.refreshPositionAndAngles(target.getX(), target.getY(), target.getZ() - 0.5, 0.0F, 0.0F);
        player.setVelocity(Vec3d.ZERO); // falling would make it a critical hit
        player.fallDistance = 0;
        charge(context, player, 10);
        player.tickMovement();
        equal(context, 92, target.getHealth(), "target health");
        context.assertFalse(player.isUsingRiptide(), "hitting a mob should end the launch");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void nearlyBrokenStaffCannotBeUsed(TestContext context) {
        for (StaffMode mode : StaffMode.values()) {
            ItemStack stack = staff(mode);
            stack.setDamage(stack.getMaxDamage() - 1);
            PlayerEntity player = player(context, new Vec3d(4, 3, 1), stack);
            charge(context, player, 20);
            context.assertTrue(player.getMainHandStack() == stack && !stack.isEmpty(), "staff should stay in hand");
            context.assertFalse(player.isUsingRiptide(), "player should not launch");
        }
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void staffHasConfiguredStats(TestContext context) {
        PlayerEntity player = player(context, new Vec3d(4, 3, 1), new ItemStack(ModItems.Antha_Staff));
        player.tick();
        equal(context, 11, (float) player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE), "attack damage");
        equal(context, 1, (float) player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_SPEED), "attack speed");
        ItemStack stack = player.getMainHandStack();
        equal(context, 367, stack.getMaxDamage(), "durability");
        equal(context, 1, stack.getMaxCount(), "stack size");
        context.assertTrue(ModItems.Antha_Staff.canRepair(stack, new ItemStack(ModItems.Antha_Rod)), "rods should repair the staff");
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void recipeMakesStaff(TestContext context) {
        ItemStack head = new ItemStack(ModItems.Antha_Head);
        CraftingRecipeInput input = CraftingRecipeInput.create(1, 3, List.of(head, new ItemStack(ModItems.Antha_Rod), head));
        ItemStack result = context.getWorld().getRecipeManager().getFirstMatch(RecipeType.CRAFTING, input, context.getWorld())
                .map(recipe -> recipe.value().craft(input, context.getWorld().getRegistryManager())).orElse(ItemStack.EMPTY);
        context.assertTrue(result.isOf(ModItems.Antha_Staff), "expected a staff, got " + result);
        context.complete();
    }

    @GameTest(templateName = EMPTY_STRUCTURE)
    public void acceptsSwordEnchantmentsOnly(TestContext context) {
        ItemStack staff = new ItemStack(ModItems.Antha_Staff);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        context.getWorld().getRegistryManager().get(RegistryKeys.ENCHANTMENT).streamEntries().forEach(entry ->
                context.assertTrue(entry.value().isAcceptableItem(sword) == entry.value().isAcceptableItem(staff),
                        entry.getIdAsString() + " should treat the staff like a sword"));
        context.assertTrue(enchantment(context, Enchantments.SWEEPING_EDGE).value().isAcceptableItem(staff), "sweeping edge");
        context.assertFalse(enchantment(context, Enchantments.RIPTIDE).value().isAcceptableItem(staff), "riptide");
        context.complete();
    }
}
