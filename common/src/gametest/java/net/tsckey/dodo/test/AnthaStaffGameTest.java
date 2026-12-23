package net.tsckey.dodo.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.entity.custom.AnthaStaffProjectileEntity;
import net.tsckey.dodo.entity.custom.StaffShadowEntity;
import net.tsckey.dodo.item.ModItems;
import net.tsckey.dodo.item.custom.AnthaStaff;
import net.tsckey.dodo.item.custom.StaffDive;
import net.tsckey.dodo.item.custom.StaffKeys;
import net.tsckey.dodo.item.custom.StaffMode;

import java.util.ArrayList;
import java.util.List;

public class AnthaStaffGameTest {
    /** What every staff should be able to do, weakest first. The cooldown is in ticks. */
    private record Tier(Item item, float melee, float launch, int cooldown, float launchHit, int durability) {
    }

    private static final List<Tier> TIERS = List.of(
            new Tier(ModItems.Antha_Staff, 11, 1.5F, 40, 6, 367),
            new Tier(ModItems.Slayed_Staff, 13, 1.9F, 35, 7, 700),
            new Tier(ModItems.Kalkabot_Staff, 15, 2.25F, 30, 8, 1100),
            new Tier(ModItems.Miraj_Staff, 17, 2.6F, 25, 10, 1600),
            new Tier(ModItems.Nasnas_Staff, 19, 3.0F, 20, 12, 2031));

    private static Player player(GameTestHelper context, Vec3 pos, ItemStack held) {
        Player player = AnthaGameTests.player(context);
        Vec3 abs = context.absoluteVec(pos);
        player.moveTo(abs.x, abs.y, abs.z, 0.0F, 0.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static ItemStack staff(StaffMode mode) {
        return staff(ModItems.Antha_Staff, mode);
    }

    private static ItemStack staff(Item item, StaffMode mode) {
        ItemStack stack = new ItemStack(item);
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
    public void thrownMirajStaffExplodes(GameTestHelper context) {
        floor(context);
        Mob thrower = dummy(context, 3, 2, 4);
        Mob target = dummy(context, EntityType.PILLAGER, 4, 2, 5);
        Mob near = dummy(context, EntityType.PILLAGER, 6, 2, 5);
        Mob far = dummy(context, EntityType.PILLAGER, 0.5, 2, 0.5);
        fire(context, thrower, new ItemStack(ModItems.Miraj_Staff), new Vec3(4, 3, 3), new Vec3(0, 0, 1.5));
        context.runAtTickTime(25, () -> {
            for (Mob mob : List.of(target, near)) {
                equal(context, 88, mob.getHealth(), "health of a mob in reach");
                context.assertFalse(mob.isOnFire() || mob.hasEffect(MobEffects.POISON), "should neither burn nor be poisoned");
            }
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
        for (Tier tier : TIERS) {
            Player player = player(context, new Vec3(4, 3, 1), staff(tier.item, StaffMode.LAUNCH));
            context.assertFalse(player.isInWaterOrRain(), "test must run dry");
            charge(context, player, 10);
            context.assertTrue(player.isAutoSpinAttack(), "player should be launched");
            equal(context, tier.launch, (float) player.getDeltaMovement().length(), tier.item + " launch speed");
            for (int i = 1; i < tier.cooldown; i++) {
                player.getCooldowns().tick();
            }
            context.assertTrue(player.getCooldowns().isOnCooldown(tier.item), tier.item + " cooldown is too short");
            player.getCooldowns().tick();
            context.assertFalse(player.getCooldowns().isOnCooldown(tier.item), tier.item + " cooldown is too long");
            context.assertTrue(player.getMainHandItem().getDamageValue() == 1, "a launch should cost 1 durability");
        }
        context.succeed();
    }

    /** However fast the player is already going, and wherever to. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void everyLaunchGoesEquallyFar(GameTestHelper context) {
        floor(context);
        for (float pitch : new float[]{-90, -45}) {
            Vec3 first = null;
            for (Vec3 before : new Vec3[]{null, Vec3.ZERO, new Vec3(0, -1.5, 0), new Vec3(0, 1.5, 0), new Vec3(0.5, -0.5, -0.5)}) {
                Player player = player(context, new Vec3(4, before == null ? 2 : 4, 4), staff(StaffMode.LAUNCH));
                if (before == null) {
                    for (int i = 0; i < 5; i++) {
                        player.tick();
                    }
                    context.assertTrue(player.onGround(), "the first launch should start on the ground");
                } else {
                    player.setDeltaMovement(before);
                }
                player.setXRot(pitch);
                Vec3 start = player.position();
                charge(context, player, 10);
                for (int i = 0; i < 8; i++) {
                    player.tick();
                }
                Vec3 way = player.position().subtract(start);
                if (first == null) {
                    first = way;
                }
                context.assertTrue(way.distanceTo(first) < 0.01, "launched " + way + " instead of " + first + " when moving " + before);
            }
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void launchCollisionDamages(GameTestHelper context) {
        for (Tier tier : TIERS) {
            Mob target = dummy(context, EntityType.PILLAGER, 4, 3, 4);
            Player player = player(context, new Vec3(4, 3, 1), staff(tier.item, StaffMode.LAUNCH));
            for (int i = 0; i < 30; i++) {
                player.tick(); // applies the held item's attributes and fills the attack meter
            }
            player.moveTo(target.getX(), target.getY(), target.getZ() - 0.5, 0.0F, 0.0F);
            player.setDeltaMovement(Vec3.ZERO); // falling would make it a critical hit
            player.fallDistance = 0;
            charge(context, player, 10);
            player.aiStep();
            equal(context, 100 - tier.launchHit, target.getHealth(), "health after a launch with " + tier.item);
            context.assertFalse(player.isAutoSpinAttack(), "hitting a mob should end the launch");
            target.discard();
        }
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

    private static Tier tier(Item staff) {
        return TIERS.stream().filter(tier -> tier.item == staff).findFirst().orElseThrow();
    }

    private static float meleeDamage(Item staff) {
        return tier(staff).melee;
    }

    /** The staffs last longer than they once did. One from back then shouldn't break or be repaired by that. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void olderStaffKeepsItsDamage(GameTestHelper context) {
        ItemStack stack = staff(ModItems.Slayed_Staff, StaffMode.LAUNCH);
        stack.setDamageValue(366);
        equal(context, 334, stack.getMaxDamage() - stack.getDamageValue(), "uses left");
        Player player = player(context, new Vec3(4, 3, 1), stack);
        charge(context, player, 10);
        context.assertTrue(player.isAutoSpinAttack() && stack.getDamageValue() == 367, "should still launch");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffsAreInTierOrder(GameTestHelper context) {
        context.assertTrue(ModItems.STAFFS.equals(TIERS.stream().map(Tier::item).toList()), "order is " + ModItems.STAFFS);
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void staffHasConfiguredStats(GameTestHelper context) {
        for (Item item : ModItems.STAFFS) {
            Player player = player(context, new Vec3(4, 3, 1), new ItemStack(item));
            player.tick();
            equal(context, meleeDamage(item), (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE), item + " attack damage");
            equal(context, 1, (float) player.getAttributeValue(Attributes.ATTACK_SPEED), item + " attack speed");
            ItemStack stack = player.getMainHandItem();
            equal(context, tier(item).durability, stack.getMaxDamage(), item + " durability");
            equal(context, 1, stack.getMaxStackSize(), item + " stack size");
            context.assertTrue(/*? if >=26.1 {*//*stack.isValidRepairItem(*//*?} else {*/item.isValidRepairItem(stack, /*?}*/new ItemStack(ModItems.Antha_Head)), "heads should repair " + item);
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void acceptsSwordEnchantmentsOnly(GameTestHelper context) {
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        for (Item item : ModItems.STAFFS) {
            ItemStack staff = new ItemStack(item);
            context.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT)/*? if >=26.1 {*//*.listElements()*//*?} else {*/.holders()/*?}*/.forEach(entry ->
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

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void tooltipNamesAbility(GameTestHelper context) {
        for (Item item : ModItems.STAFFS) {
            List<Component> lines = new ArrayList<>();
            //? if >=26.1 {
            /*Modern.addTooltip(item, lines);
            *///?} else {
            item.appendHoverText(new ItemStack(item), /*? if >=1.21 {*/Item.TooltipContext.EMPTY/*?} else {*//*context.getLevel()*//*?}*/, lines, TooltipFlag.NORMAL);
            //?}
            List<String> texts = lines.stream().map(line -> line.getContents() instanceof TranslatableContents text ? text.getKey() : "").toList();
            boolean dives = item == ModItems.Miraj_Staff || item == ModItems.Nasnas_Staff;
            context.assertTrue(texts.contains("item.antha.antha_staff.dive_hint") == dives, "tooltip of " + item + ": " + lines);
            boolean named = item != ModItems.Antha_Staff && item != ModItems.Miraj_Staff;
            context.assertTrue(texts.contains(item.getDescriptionId() + ".ability") == named, "tooltip of " + item + ": " + lines);
        }
        context.succeed();
    }

    // Diving

    /** A player who has just launched straight up from the floor. */
    private static Player launchUp(GameTestHelper context, Item staff) {
        floor(context);
        Player player = player(context, new Vec3(4, 2, 4), staff(staff, StaffMode.LAUNCH));
        for (int i = 0; i < 5; i++) {
            player.tick();
        }
        context.assertTrue(player.onGround(), "should start on the ground");
        player.setXRot(-90);
        charge(context, player, 10);
        return player;
    }

    private static void fall(GameTestHelper context, Player player) {
        for (int i = 0; i < 200 && !player.onGround(); i++) {
            player.tick();
        }
        context.assertTrue(player.onGround(), "should have landed");
        player.tick();
    }

    private static Player launchAndDive(GameTestHelper context, Item staff) {
        Player player = launchUp(context, staff);
        for (int i = 0; i < 6; i++) {
            player.tick();
        }
        player.setXRot(90);
        player.setShiftKeyDown(true);
        player.tick();
        return player;
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void diveHitsOnLanding(GameTestHelper context) {
        Player player = launchAndDive(context, ModItems.Miraj_Staff);
        context.assertTrue(StaffDive.isDiving(player) && player.getDeltaMovement().y < -1.5, "should dive, not move by " + player.getDeltaMovement());
        double height = player.getY() - context.absoluteVec(new Vec3(0, 2, 0)).y;
        context.assertTrue(height > 6, "too low to hurt: " + height);
        Mob near = dummy(context, 6, 2, 4);
        Mob far = dummy(context, 7.5, 2, 7.5);
        fall(context, player);
        equal(context, 88, near.getHealth(), "nearby mob health");
        equal(context, 100, far.getHealth(), "distant mob health");
        equal(context, player.getMaxHealth(), player.getHealth(), "player health");
        context.assertTrue(!StaffDive.isDiving(player) && player.fallDistance >= 0, "the dive should be over");
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                context.assertBlockPresent(Blocks.DIRT, new BlockPos(x, 1, z));
            }
        }
        // Later falls hurt as usual.
        player.setShiftKeyDown(false);
        player.moveTo(player.getX(), player.getY() + 12, player.getZ());
        player.setOnGround(false);
        fall(context, player);
        context.assertTrue(player.getHealth() < player.getMaxHealth(), "the next fall should hurt");
        equal(context, 88, near.getHealth(), "health after falling next to it");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void diveNeedsLaunchAndSneak(GameTestHelper context) {
        Player player = launchUp(context, ModItems.Miraj_Staff);
        // Enough to live through the first fall.
        player.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);
        player.setHealth(100);
        Mob near = dummy(context, 6, 2, 4);
        for (int i = 0; i < 3; i++) {
            player.tick();
        }
        context.assertFalse(StaffDive.isDiving(player), "should not dive without sneaking");
        fall(context, player);
        equal(context, 100, near.getHealth(), "health after landing without sneaking");
        player.setHealth(player.getMaxHealth());
        player.moveTo(player.getX(), player.getY() + 5, player.getZ());
        player.setOnGround(false);
        player.setShiftKeyDown(true);
        fall(context, player);
        equal(context, 100, near.getHealth(), "health after sneaking without a launch");
        context.assertTrue(player.getHealth() < player.getMaxHealth(), "a normal fall should hurt");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void onlyTheBestStaffsDive(GameTestHelper context) {
        for (Item item : ModItems.STAFFS) {
            Player player = launchAndDive(context, item);
            context.assertTrue(StaffDive.isDiving(player) == (item == ModItems.Miraj_Staff || item == ModItems.Nasnas_Staff), "diving with " + item);
        }
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void nasnasDiveHitsOnLanding(GameTestHelper context) {
        Player player = launchAndDive(context, ModItems.Nasnas_Staff);
        Mob near = dummy(context, 6, 2, 4);
        fall(context, player);
        equal(context, 86, near.getHealth(), "nearby mob health");
        equal(context, player.getMaxHealth(), player.getHealth(), "player health");
        context.succeed();
    }

    /** Where someone moves in one tick of a dive while looking like this. */
    private static Vec3 diveTowards(Player player, float yaw, float pitch) {
        player.setYRot(yaw);
        player.setXRot(pitch);
        Vec3 before = player.position();
        player.tick();
        return player.position().subtract(before);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void diveFollowsTheView(GameTestHelper context) {
        Player player = launchUp(context, ModItems.Miraj_Staff);
        for (int i = 0; i < 6; i++) {
            player.tick();
        }
        player.setShiftKeyDown(true);
        for (float[] view : new float[][]{{-90, 50}, {30, 35}, {180, 80}}) {
            Vec3 way = diveTowards(player, view[0], view[1]);
            Vec3 expected = Vec3.directionFromRotation(view[1], view[0]).scale(2);
            context.assertTrue(StaffDive.isDiving(player) && way.closerThan(expected, 0.01), "moved by " + way + " instead of " + expected);
        }
        // Whoever looks up still comes down.
        Vec3 up = diveTowards(player, 0, -90);
        context.assertTrue(up.closerThan(Vec3.directionFromRotation(20, 0).scale(2), 0.01), "looking up moved them by " + up);
        // And doesn't slide on after landing.
        player.moveTo(context.absoluteVec(new Vec3(4, 2.5, 2)));
        player.setXRot(20);
        fall(context, player);
        context.assertTrue(player.getDeltaMovement().horizontalDistance() < 0.01, "still moves by " + player.getDeltaMovement());
        context.succeed();
    }

    /** Someone with keys of their own can sneak as they like. */
    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void ownKeysReplaceSneaking(GameTestHelper context) {
        Player player = launchUp(context, ModItems.Miraj_Staff);
        StaffKeys keys = new StaffKeys(true, true);
        StaffKeys.receive(player, keys, StaffKeys.Press.NOTHING);
        player.setShiftKeyDown(true);
        for (int i = 0; i < 6; i++) {
            player.tick();
        }
        context.assertFalse(StaffDive.isDiving(player), "sneaking shouldn't dive anymore");
        StaffKeys.receive(player, keys, StaffKeys.Press.DIVE);
        player.tick();
        context.assertTrue(StaffDive.isDiving(player), "the key should dive");
        player.setXRot(90);
        fall(context, player);

        ItemStack staff = player.getMainHandItem();
        StaffKeys.receive(player, keys, StaffKeys.Press.DIVE);
        player.moveTo(player.getX(), player.getY() + 5, player.getZ());
        player.setOnGround(false);
        player.tick();
        player.tick();
        context.assertFalse(StaffDive.isDiving(player), "the key shouldn't dive without a launch");
        player.getCooldowns().removeCooldown(/*? if >=26.1 {*//*player.getCooldowns().getCooldownGroup(staff)*//*?} else {*/staff.getItem()/*?}*/);
        staff.use(context.getLevel(), player, InteractionHand.MAIN_HAND);
        context.assertTrue(player.isUsingItem() && AnthaStaff.getMode(staff) == StaffMode.LAUNCH, "sneaking shouldn't switch the mode anymore");
        StaffKeys.receive(player, keys, StaffKeys.Press.SWITCH_MODE);
        context.assertTrue(AnthaStaff.getMode(staff) == StaffMode.LAUNCH, "shouldn't switch while charging");
        player.stopUsingItem();
        StaffKeys.receive(player, keys, StaffKeys.Press.SWITCH_MODE);
        context.assertTrue(AnthaStaff.getMode(staff) == StaffMode.THROW, "the key should switch the mode");

        StaffKeys.receive(player, StaffKeys.NONE, StaffKeys.Press.NOTHING);
        staff.use(context.getLevel(), player, InteractionHand.MAIN_HAND);
        context.assertTrue(AnthaStaff.getMode(staff) == StaffMode.LAUNCH, "without a key, sneaking should switch the mode again");
        context.succeed();
    }

    private static void assertDiveEnded(GameTestHelper context, Player player, String why) {
        context.assertTrue(!StaffDive.isDiving(player) && player.fallDistance >= 0, why + " should end the dive, fall distance " + player.fallDistance);
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void losingTheStaffEndsDive(GameTestHelper context) {
        Player thrower = launchAndDive(context, ModItems.Miraj_Staff);
        // Another one shouldn't take over.
        thrower.getInventory().setItem(5, new ItemStack(ModItems.Miraj_Staff));
        thrower.setShiftKeyDown(false);
        AnthaStaff.setMode(thrower.getMainHandItem(), StaffMode.THROW);
        charge(context, thrower, 10);
        assertDiveEnded(context, thrower, "throwing");
        context.getLevel().getEntitiesOfClass(AnthaStaffProjectileEntity.class, thrower.getBoundingBox().inflate(4)).forEach(Entity::discard);

        Player dropper = launchAndDive(context, ModItems.Miraj_Staff);
        dropper.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        dropper.tick();
        assertDiveEnded(context, dropper, "dropping the staff");
        context.succeed();
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE/*? if >=1.21 {*/, skyAccess = true/*?}*/)
    public void waterAndFlyingEndDive(GameTestHelper context) {
        Player swimmer = launchAndDive(context, ModItems.Miraj_Staff);
        Mob near = dummy(context, 6, 2, 4);
        BlockPos pool = new BlockPos(4, 3, 4);
        context.setBlock(pool, Blocks.WATER);
        Vec3 inside = context.absoluteVec(new Vec3(4.5, 3, 4.5));
        for (int i = 0; i < 2; i++) {
            swimmer.moveTo(inside.x, inside.y, inside.z);
            swimmer.setDeltaMovement(Vec3.ZERO);
            swimmer.tick();
        }
        context.setBlock(pool, Blocks.AIR);
        assertDiveEnded(context, swimmer, "water");
        equal(context, 100, near.getHealth(), "nearby mob health");

        Player flyer = launchAndDive(context, ModItems.Miraj_Staff);
        flyer.getAbilities().flying = true;
        flyer.tick();
        assertDiveEnded(context, flyer, "flying");
        context.succeed();
    }

    // The shadow

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void nasnasShadowStrikesFromBehind(GameTestHelper context) {
        floor(context);
        Mob thrower = dummy(context, 3, 2, 1);
        Mob target = dummy(context, EntityType.PILLAGER, 4, 2, 4);
        Mob near = dummy(context, EntityType.PILLAGER, 6, 2, 4);
        fire(context, thrower, new ItemStack(ModItems.Nasnas_Staff), new Vec3(4, 3, 2), new Vec3(0, 0, 1.5));
        List<Float> healths = new ArrayList<>();
        boolean[] behind = {false};
        context.onEachTick(() -> {
            if (healths.isEmpty() || healths.get(healths.size() - 1) != target.getHealth()) {
                healths.add(target.getHealth());
            }
            for (StaffShadowEntity shadow : shadows(context)) {
                behind[0] |= shadow.getZ() > target.getZ() + 2 && shadow.getStack().is(ModItems.Nasnas_Staff);
            }
        });
        context.runAtTickTime(35, () -> {
            context.assertTrue(healths.equals(List.of(100.0F, 86.0F, 79.0F)), "expected 14 and then 7 damage, but health was " + healths);
            context.assertTrue(behind[0], "the shadow should come from the other side");
            equal(context, 86, near.getHealth(), "nearby mob health");
            equal(context, 100, thrower.getHealth(), "thrower health");
            context.assertTrue(shadows(context).isEmpty(), "the shadow should be gone");
            context.succeed();
        });
    }

    @GameTest(template = AnthaGameTests.EMPTY_STRUCTURE)
    public void shadowNeedsALivingTarget(GameTestHelper context) {
        floor(context);
        Mob thrower = dummy(context, 3, 2, 1);
        Mob immune = dummy(context, 2, 2, 4);
        immune.setInvulnerable(true);
        Mob dying = dummy(context, 6, 2, 4);
        fire(context, thrower, new ItemStack(ModItems.Nasnas_Staff), new Vec3(2, 3, 2), new Vec3(0, 0, 1.5));
        context.runAtTickTime(6, () -> {
            context.assertTrue(shadows(context).isEmpty(), "no shadow for someone the staff can't hurt");
            fire(context, thrower, new ItemStack(ModItems.Nasnas_Staff), new Vec3(6, 3, 2), new Vec3(0, 0, 1.5));
        });
        context.runAtTickTime(10, () -> {
            context.assertTrue(shadows(context).size() == 1, "a shadow should be there");
            dying.discard();
        });
        context.runAtTickTime(13, () -> {
            context.assertTrue(shadows(context).isEmpty(), "the shadow should leave with its target");
            context.succeed();
        });
    }

    private static List<StaffShadowEntity> shadows(GameTestHelper context) {
        Vec3 middle = context.absoluteVec(new Vec3(4, 3, 4));
        return context.getLevel().getEntitiesOfClass(StaffShadowEntity.class, new AABB(middle, middle).inflate(6), Entity::isAlive);
    }
}
