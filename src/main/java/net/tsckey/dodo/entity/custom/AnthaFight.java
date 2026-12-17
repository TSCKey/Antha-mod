package net.tsckey.dodo.entity.custom;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.tsckey.dodo.block.AnthaSpawnBlock;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.network.ShowAnthaTitlePayload;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/** The rules of Antha's fight: arena, phases, boss bar, lightning, goats and when it ends. Server only. */
public class AnthaFight {
    public static final double ARENA_RADIUS = 48.0;
    public static final int EMPTY_ARENA_TICKS = 200;
    public static final int MAX_GOATS = 4;

    /** How far from his spawn block Antha may go before he is brought back to the deck. */
    private static final double LEASH = 36.0;
    private static final int MAX_DROP_BELOW_DECK = 3;

    private static final int LIGHTNING_INTERVAL = 100;
    private static final int LIGHTNING_WARNING = 20;
    private static final double LIGHTNING_RADIUS = 2.0;
    private static final int GOAT_INTERVAL = 200;
    private static final int GOATS_PER_CALL = 2;

    private final AnthaEntity antha;
    private final ServerBossBar bossBar;
    private final List<Strike> strikes = new ArrayList<>();

    @Nullable
    private BlockPos home;
    /** Where he lands and is brought back to: the block above the deck beside his spawn block. */
    @Nullable
    private BlockPos landing;
    private int phase = 1;
    private boolean hovering;
    private int hoverTicks;
    private boolean roarPending;
    private int lightningTimer;
    private int goatTimer;
    /** A world time rather than a countdown, so it also runs out while nobody is near enough to keep Antha loaded. */
    private long lastPlayerTime;
    @Nullable
    private CheaterBinding binding;

    AnthaFight(AnthaEntity antha) {
        this.antha = antha;
        bossBar = new ServerBossBar(Text.translatable("bossbar.antha.antha"), BossBar.Color.WHITE, BossBar.Style.PROGRESS);
    }

    void begin(ServerWorld world, BlockPos spawnBlock) {
        home = spawnBlock.toImmutable();
        landing = findLanding(world, home);
        hovering = true;
        lastPlayerTime = world.getTime();
        int extraPlayers = Math.max(0, fighters(world).size() - 1);
        antha.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(AnthaEntity.BASE_HEALTH + 100.0 * extraPlayers);
        antha.setHealth(antha.getMaxHealth());
    }

    void tick(ServerWorld world) {
        if (home == null) {
            // Spawned with a command: the fight takes place wherever he is.
            begin(world, antha.getBlockPos().down());
        }
        updateBossBar(world);

        if (!playersInArena(world).isEmpty()) {
            lastPlayerTime = world.getTime();
        } else if (world.getTime() - lastPlayerTime >= EMPTY_ARENA_TICKS) {
            reset(world);
            return;
        }

        if (binding != null && !binding.tick(world)) {
            releaseCheater();
        }
        if (hovering) {
            return;
        }

        updatePhase();
        updateTarget(world);
        returnToDeckIfGone(world);
        tickStrikes(world);
        // An execution is between him and the cheater; nobody else gets hurt meanwhile.
        if (phase >= 2 && binding == null && antha.getAction() != AnthaAction.ROAR) {
            if (--lightningTimer <= 0) {
                lightningTimer = LIGHTNING_INTERVAL;
                fighters(world).forEach(player -> strikes.add(new Strike(groundBelow(world, player.getPos()))));
            }
            if (--goatTimer <= 0) {
                goatTimer = GOAT_INTERVAL;
                callGoats(world);
            }
        }
    }

    // Players

    /** Everyone who keeps the fight going, including creative players. */
    public List<ServerPlayerEntity> playersInArena(ServerWorld world) {
        return world.getPlayers(player -> player.isAlive() && !player.isSpectator() && isInArena(player));
    }

    /** The players Antha fights normally. */
    public List<ServerPlayerEntity> fighters(ServerWorld world) {
        return world.getPlayers(player -> player.isAlive() && !player.isSpectator() && !player.isCreative() && isInArena(player));
    }

    @Nullable
    public ServerPlayerEntity findCheater(ServerWorld world) {
        return playersInArena(world).stream().filter(ServerPlayerEntity::isCreative)
                .min(Comparator.comparingDouble(antha::squaredDistanceTo)).orElse(null);
    }

    public boolean isInArena(Entity entity) {
        return home != null && entity.getPos().isInRange(home.toCenterPos(), ARENA_RADIUS);
    }

    public void faceClosestPlayer(ServerWorld world) {
        playersInArena(world).stream().min(Comparator.comparingDouble(antha::squaredDistanceTo))
                .ifPresent(player -> antha.turnTowards(player.getPos()));
    }

    private void updateTarget(ServerWorld world) {
        LivingEntity target = antha.getTarget();
        List<ServerPlayerEntity> fighters = fighters(world);
        if (target == null || !fighters.contains(target) || antha.age % 40 == 0) {
            antha.setTarget(fighters.stream().min(Comparator.comparingDouble(antha::squaredDistanceTo)).orElse(null));
        }
    }

    // Phases

    /** Phases only go up, and a single big hit can skip one. */
    private void updatePhase() {
        float health = antha.getHealth() / antha.getMaxHealth();
        int reached = health <= 1.0F / 3.0F ? 3 : health <= 2.0F / 3.0F ? 2 : 1;
        if (reached > phase) {
            phase = reached;
            roarPending = true;
            lightningTimer = LIGHTNING_INTERVAL / 2;
            goatTimer = 0;
        }
    }

    public int getPhase() {
        return phase;
    }

    /** True once after each phase change. */
    public boolean isRoarPending() {
        return roarPending;
    }

    public void startRoar(ServerWorld world) {
        roarPending = false;
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI / 2 * i + Math.PI / 4;
            showLightning(world, antha.getPos().add(Math.cos(angle) * 3, 0, Math.sin(angle) * 3));
        }
    }

    // Hovering

    public boolean isHovering() {
        return hovering;
    }

    public int nextHoverTick() {
        return ++hoverTicks;
    }

    public void finishHovering() {
        hovering = false;
    }

    // Arena

    @Nullable
    public BlockPos getHome() {
        return home;
    }

    public Vec3d getSpawnBlockTop() {
        return home == null ? antha.getPos() : home.up().toBottomCenterPos();
    }

    public Vec3d getDeck() {
        return landing == null ? getSpawnBlockTop() : landing.toBottomCenterPos();
    }

    /** Next to a spawn block that stands on the deck, starting at its front. On top of one that is level with the deck. */
    private BlockPos findLanding(ServerWorld world, BlockPos spawnBlock) {
        Direction front = world.getBlockState(spawnBlock).getOrEmpty(AnthaSpawnBlock.FACING).orElse(Direction.NORTH);
        for (Direction side : new Direction[]{front, front.rotateYClockwise(), front.rotateYCounterclockwise(), front.getOpposite()}) {
            BlockPos spot = spawnBlock.offset(side, 2);
            BlockPos floor = spot.down();
            if (world.getBlockState(floor).isSideSolidFullSquare(world, floor, Direction.UP)
                    && world.isSpaceEmpty(antha, antha.getType().getDimensions().getBoxAt(spot.toBottomCenterPos()))) {
                return spot;
            }
        }
        return spawnBlock.up();
    }

    /** The title card, for everyone who can see him arrive. */
    public void showTitle(ServerWorld world) {
        for (ServerPlayerEntity player : world.getPlayers(this::isInArena)) {
            if (ServerPlayNetworking.canSend(player, ShowAnthaTitlePayload.ID)) {
                ServerPlayNetworking.send(player, ShowAnthaTitlePayload.INSTANCE);
            }
        }
    }

    private void returnToDeckIfGone(ServerWorld world) {
        Vec3d deck = getDeck();
        boolean fell = antha.getY() < deck.y - MAX_DROP_BELOW_DECK;
        boolean tooFar = antha.getPos().subtract(deck).horizontalLengthSquared() > LEASH * LEASH;
        if ((fell || tooFar) && binding == null) {
            returnToDeck(world);
        }
    }

    public void returnToDeck(ServerWorld world) {
        Vec3d deck = getDeck();
        puff(world);
        antha.setFlying(false);
        antha.setVelocity(Vec3d.ZERO);
        antha.getNavigation().stop();
        antha.requestTeleport(deck.x, deck.y, deck.z);
        puff(world);
        antha.playSound(SoundEvents.ENTITY_ENDERMAN_TELEPORT, 1.0F, 0.6F);
    }

    private void puff(ServerWorld world) {
        world.spawnParticles(ParticleTypes.CLOUD, antha.getX(), antha.getBodyY(0.5), antha.getZ(), 30, 0.4, 0.9, 0.4, 0.05);
    }

    // Lightning

    /** Lightning that never burns, hurts or damages anything. Damage is dealt separately. */
    public static void showLightning(ServerWorld world, Vec3d pos) {
        LightningEntity lightning = EntityType.LIGHTNING_BOLT.create(world);
        if (lightning != null) {
            lightning.refreshPositionAfterTeleport(pos);
            lightning.setCosmetic(true);
            world.spawnEntity(lightning);
        }
    }

    private void tickStrikes(ServerWorld world) {
        for (Iterator<Strike> iterator = strikes.iterator(); iterator.hasNext(); ) {
            Strike strike = iterator.next();
            if (strike.ticksLeft-- > 0) {
                strike.warn(world);
                continue;
            }
            iterator.remove();
            showLightning(world, strike.pos);
            for (ServerPlayerEntity player : fighters(world)) {
                Vec3d offset = player.getPos().subtract(strike.pos);
                if (offset.horizontalLengthSquared() <= LIGHTNING_RADIUS * LIGHTNING_RADIUS && Math.abs(offset.y) <= 4.0) {
                    antha.hit(player, ModDamageTypes.ANTHA_LIGHTNING, AnthaEntity.LIGHTNING_DAMAGE);
                }
            }
        }
    }

    /** The floor under a point, or the point itself if there is none close by. */
    private static Vec3d groundBelow(ServerWorld world, Vec3d pos) {
        BlockPos.Mutable block = BlockPos.ofFloored(pos).mutableCopy();
        for (int i = 0; i < 12; i++) {
            BlockPos below = block.down();
            if (!world.getBlockState(below).getCollisionShape(world, below).isEmpty()) {
                return new Vec3d(pos.x, block.getY(), pos.z);
            }
            block.move(Direction.DOWN);
        }
        return pos;
    }

    // Goats

    private List<AnthaGoatEntity> goats(ServerWorld world) {
        return world.getEntitiesByType(ModEntities.ANTHA_GOAT, new Box(getDeck(), getDeck()).expand(ARENA_RADIUS * 2),
                goat -> goat.isAlive() && goat.isOwnedBy(antha));
    }

    private void callGoats(ServerWorld world) {
        int count = Math.min(GOATS_PER_CALL, MAX_GOATS - goats(world).size());
        for (int i = 0; i < count; i++) {
            AnthaGoatEntity goat = new AnthaGoatEntity(ModEntities.ANTHA_GOAT, world);
            Vec3d spot = findGoatSpot(world, goat);
            goat.refreshPositionAndAngles(spot.x, spot.y, spot.z, antha.getRandom().nextFloat() * 360.0F, 0.0F);
            goat.setOwner(antha);
            world.spawnEntity(goat);
            world.spawnParticles(ParticleTypes.CLOUD, spot.x, spot.y + 0.6, spot.z, 15, 0.4, 0.4, 0.4, 0.02);
            goat.playSound(SoundEvents.ENTITY_GOAT_SCREAMING_AMBIENT, 1.0F, 1.0F);
        }
    }

    private Vec3d findGoatSpot(ServerWorld world, AnthaGoatEntity goat) {
        for (int attempt = 0; attempt < 10; attempt++) {
            Vec3d spot = getDeck().add(antha.getRandom().nextBetween(-5, 5), 0, antha.getRandom().nextBetween(-5, 5));
            BlockPos floor = BlockPos.ofFloored(spot).down();
            if (world.getBlockState(floor).isSolidBlock(world, floor) && world.isSpaceEmpty(goat, goat.getType().getDimensions().getBoxAt(spot))) {
                return spot;
            }
        }
        return getDeck();
    }

    // Cheaters

    public void bindCheater(ServerWorld world, ServerPlayerEntity player) {
        releaseCheater();
        strikes.clear();
        Vec3d ground = groundBelow(world, player.getPos());
        BlockPos floor = BlockPos.ofFloored(ground).down();
        // High in the air or past the edge of the deck: hold them where Antha lands instead.
        boolean onDeck = ground.y >= getDeck().y - MAX_DROP_BELOW_DECK && !world.getBlockState(floor).getCollisionShape(world, floor).isEmpty();
        binding = new CheaterBinding(player, onDeck ? ground : getDeck());
    }

    public void releaseCheater() {
        if (binding != null) {
            binding.release();
            binding = null;
        }
    }

    public boolean isBound(@Nullable ServerPlayerEntity player) {
        return binding != null && binding.isFor(player);
    }

    // Boss bar and ending

    private void updateBossBar(ServerWorld world) {
        bossBar.setPercent(antha.getHealth() / antha.getMaxHealth());
        bossBar.setColor(switch (phase) {
            case 1 -> BossBar.Color.WHITE;
            case 2 -> BossBar.Color.YELLOW;
            default -> BossBar.Color.RED;
        });
        for (ServerPlayerEntity player : world.getPlayers()) {
            if (isInArena(player)) {
                bossBar.addPlayer(player);
            } else {
                bossBar.removePlayer(player);
            }
        }
    }

    public ServerBossBar getBossBar() {
        return bossBar;
    }

    void hideBossBar(ServerPlayerEntity player) {
        bossBar.removePlayer(player);
    }

    private void reset(ServerWorld world) {
        antha.setHealth(antha.getMaxHealth());
        puff(world);
        antha.discard();
    }

    /** Cleans up everything the fight leaves in the world. Safe to call more than once. */
    void end() {
        releaseCheater();
        strikes.clear();
        bossBar.clearPlayers();
        if (antha.getWorld() instanceof ServerWorld world) {
            goats(world).forEach(AnthaGoatEntity::vanish);
        }
    }

    // Saving

    NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();
        if (home != null) {
            nbt.put("Home", NbtHelper.fromBlockPos(home));
        }
        if (landing != null) {
            nbt.put("Landing", NbtHelper.fromBlockPos(landing));
        }
        nbt.putInt("Phase", phase);
        nbt.putBoolean("Hovering", hovering);
        nbt.putInt("HoverTicks", hoverTicks);
        nbt.putBoolean("RoarPending", roarPending);
        nbt.putLong("LastPlayerTime", lastPlayerTime);
        return nbt;
    }

    void readNbt(NbtCompound nbt) {
        home = NbtHelper.toBlockPos(nbt, "Home").orElse(null);
        landing = NbtHelper.toBlockPos(nbt, "Landing").orElse(null);
        phase = Math.clamp(nbt.getInt("Phase"), 1, 3);
        hovering = nbt.getBoolean("Hovering");
        hoverTicks = nbt.getInt("HoverTicks");
        roarPending = nbt.getBoolean("RoarPending");
        lastPlayerTime = nbt.getLong("LastPlayerTime");
        // He may have been saved in the middle of a flying move that won't be picked up again.
        antha.setFlying(false);
    }

    /** A spot lightning is about to hit, marked so players can step away. */
    private static class Strike {
        private final Vec3d pos;
        private int ticksLeft = LIGHTNING_WARNING;

        private Strike(Vec3d pos) {
            this.pos = pos;
        }

        private void warn(ServerWorld world) {
            if (ticksLeft == LIGHTNING_WARNING - 1) {
                world.playSound(null, pos.x, pos.y, pos.z, SoundEvents.ITEM_TRIDENT_RETURN, SoundCategory.HOSTILE, 1.5F, 0.6F);
            }
            for (int i = 0; i < 12; i++) {
                double angle = Math.PI * 2 * i / 12;
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, pos.x + Math.cos(angle) * LIGHTNING_RADIUS, pos.y + 0.15,
                        pos.z + Math.sin(angle) * LIGHTNING_RADIUS, 1, 0, 0, 0, 0);
            }
        }
    }
}
