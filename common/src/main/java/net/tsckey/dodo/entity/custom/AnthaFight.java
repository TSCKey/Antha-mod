package net.tsckey.dodo.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tsckey.dodo.ModAdvancements;
import net.tsckey.dodo.ModGameRules;
import net.tsckey.dodo.block.AnthaSpawnBlock;
import net.tsckey.dodo.entity.ModDamageTypes;
import net.tsckey.dodo.entity.ModEntities;
import net.tsckey.dodo.network.TitleCard;
import net.tsckey.dodo.platform.AnthaPlatform;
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
    private static final int HELPER_INTERVAL = 200;
    private static final int HELPERS_PER_CALL = 2;

    protected final AnthaEntity antha;
    private final ServerBossEvent bossBar;
    private final List<Strike> strikes = new ArrayList<>();

    @Nullable
    private BlockPos home;
    /** Where he lands and is brought back to: the block above the deck beside his spawn block. */
    @Nullable
    private BlockPos landing;
    private int phase = 1;
    /** The game allows no more than 1024 health. For many players a boss takes less damage instead, as if he had the rest too. */
    private float damageShare = 1.0F;
    private final BossScaling scaling = new BossScaling();
    private boolean entering;
    private int entranceTicks;
    private boolean roarPending;
    private int lightningTimer;
    private int helperTimer;
    /** A world time rather than a countdown, so it also runs out while nobody is near enough to keep Antha loaded. */
    private long lastPlayerTime;
    @Nullable
    private CheaterBinding binding;

    AnthaFight(AnthaEntity antha, String name) {
        this.antha = antha;
        bossBar = new ServerBossEvent(/*? if >=26.1 {*//*java.util.UUID.randomUUID(), *//*?}*/Component.translatable(name), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
    }

    void begin(ServerLevel world, BlockPos spawnBlock) {
        claim(world, spawnBlock);
        startEntrance(world);
    }

    /** Makes the place around a block his arena. */
    void claim(ServerLevel world, BlockPos spawnBlock) {
        home = spawnBlock.immutable();
        landing = findLanding(world, home);
    }

    protected void startEntrance(ServerLevel world) {
        entering = true;
        entranceTicks = 0;
        lastPlayerTime = world.getGameTime();
        int extraPlayers = Math.max(0, fighters(world).size() - 1);
        double health = antha.getBaseHealth() + 100.0 * extraPlayers;
        antha.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
        damageShare = (float) Math.min(1.0, antha.getMaxHealth() / health);
        antha.setHealth(antha.getMaxHealth());
    }

    void tick(ServerLevel world) {
        if (home == null) {
            // Spawned with a command: the fight takes place wherever he is.
            begin(world, antha.blockPosition().below());
        }
        updateBossBar(world);

        if (!playersInArena(world).isEmpty()) {
            lastPlayerTime = world.getGameTime();
        } else if (world.getGameTime() - lastPlayerTime >= EMPTY_ARENA_TICKS) {
            reset(world);
            return;
        }

        if (binding != null && !binding.tick(world)) {
            releaseCheater();
        }
        if (entering) {
            return;
        }

        updatePhase();
        updateTarget(world);
        returnToDeckIfGone(world);
        tickStrikes(world);
        // An execution is between him and the cheater; nobody else gets hurt meanwhile.
        if (hasPowers() && binding == null && antha.getAction() != AnthaAction.ROAR) {
            tickPowers(world);
        }
    }

    /** Whether something happens around him in this phase. */
    protected boolean hasPowers() {
        return phase >= 2;
    }

    /** What that is. His own attacks are goals. */
    protected void tickPowers(ServerLevel world) {
        if (--lightningTimer <= 0) {
            lightningTimer = LIGHTNING_INTERVAL;
            fighters(world).forEach(player -> strikes.add(new Strike(groundBelow(world, player.position()))));
        }
        tickHelpers(world);
    }

    protected void tickHelpers(ServerLevel world) {
        if (--helperTimer <= 0) {
            helperTimer = HELPER_INTERVAL;
            callHelpers(world);
        }
    }

    // Players

    /** Everyone who keeps the fight going, including creative players. */
    public List<ServerPlayer> playersInArena(ServerLevel world) {
        return world.getPlayers(player -> player.isAlive() && !player.isSpectator() && isInArena(player));
    }

    /** The players Antha fights normally. */
    public List<ServerPlayer> fighters(ServerLevel world) {
        return world.getPlayers(player -> player.isAlive() && !player.isSpectator() && !isCheater(world, player) && isInArena(player));
    }

    /** A creative player, unless a game rule allows them to fight. */
    public static boolean isCheater(ServerLevel world, ServerPlayer player) {
        return player.isCreative() && ModGameRules.punishesCreative(world);
    }

    @Nullable
    public ServerPlayer findCheater(ServerLevel world) {
        return playersInArena(world).stream().filter(player -> isCheater(world, player))
                .min(Comparator.comparingDouble(antha::distanceToSqr)).orElse(null);
    }

    public boolean isInArena(Entity entity) {
        return home != null && entity.position().closerThan(home.getCenter(), ARENA_RADIUS);
    }

    public void faceClosestPlayer(ServerLevel world) {
        playersInArena(world).stream().min(Comparator.comparingDouble(antha::distanceToSqr))
                .ifPresent(player -> antha.turnTowards(player.position()));
    }

    private void updateTarget(ServerLevel world) {
        LivingEntity target = antha.getTarget();
        List<ServerPlayer> fighters = fighters(world);
        if (target == null || !fighters.contains(target) || antha.tickCount % 40 == 0) {
            antha.setTarget(fighters.stream().min(Comparator.comparingDouble(antha::distanceToSqr)).orElse(null));
        }
    }

    // Phases

    /** The phase for a share of his health from 0 to 1. */
    protected int getPhaseAt(float health) {
        return health <= 1.0F / 3.0F ? 3 : health <= 2.0F / 3.0F ? 2 : 1;
    }

    /** Phases only go up, and a single big hit can skip one. */
    private void updatePhase() {
        int reached = getPhaseAt(antha.getHealth() / antha.getMaxHealth());
        if (reached > phase) {
            phase = reached;
            roarPending = true;
            lightningTimer = LIGHTNING_INTERVAL / 2;
            helperTimer = 0;
        }
    }

    /** What is left of every hit on him. */
    float getDamageShare() {
        return damageShare;
    }

    BossScaling getScaling() {
        return scaling;
    }

    public int getPhase() {
        return phase;
    }

    public boolean canCharge() {
        return phase == 3;
    }

    /** Back to the start, for a boss who stays when a fight is called off. */
    protected void restart() {
        phase = 1;
        roarPending = false;
        entering = false;
    }

    /** True once after each phase change. */
    public boolean isRoarPending() {
        return roarPending;
    }

    public void startRoar(ServerLevel world) {
        roarPending = false;
        showRoar(world);
    }

    protected void showRoar(ServerLevel world) {
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI / 2 * i + Math.PI / 4;
            showLightning(world, antha.position().add(Math.cos(angle) * 3, 0, Math.sin(angle) * 3));
        }
    }

    // Entrance

    /** Until this is over he can't be hurt and attacks nobody. */
    public boolean isEntering() {
        return entering;
    }

    public int nextEntranceTick() {
        return ++entranceTicks;
    }

    public void finishEntering() {
        entering = false;
    }

    // Arena

    @Nullable
    public BlockPos getHome() {
        return home;
    }

    public Vec3 getSpawnBlockTop() {
        return home == null ? antha.position() : Vec3.atBottomCenterOf(home.above());
    }

    public Vec3 getDeck() {
        return landing == null ? getSpawnBlockTop() : Vec3.atBottomCenterOf(landing);
    }

    /** Next to a spawn block that stands on the deck, starting at its front. On top of one that is level with the deck. */
    protected BlockPos findLanding(ServerLevel world, BlockPos spawnBlock) {
        Direction front = world.getBlockState(spawnBlock).getOptionalValue(AnthaSpawnBlock.FACING).orElse(Direction.NORTH);
        for (Direction side : new Direction[]{front, front.getClockWise(), front.getCounterClockWise(), front.getOpposite()}) {
            BlockPos spot = spawnBlock.relative(side, 2);
            BlockPos floor = spot.below();
            if (world.getBlockState(floor).isFaceSturdy(world, floor, Direction.UP)
                    && world.noCollision(antha, antha.getType().getDimensions().makeBoundingBox(Vec3.atBottomCenterOf(spot)))) {
                return spot;
            }
        }
        return spawnBlock.above();
    }

    /** The title card, for everyone who can see him arrive. */
    public void showTitle(ServerLevel world) {
        for (ServerPlayer player : world.getPlayers(this::isInArena)) {
            AnthaPlatform.INSTANCE.showTitleCard(player, getTitleCard());
        }
    }

    protected TitleCard getTitleCard() {
        return TitleCard.ANTHA;
    }

    protected double getLeash() {
        return LEASH;
    }

    private void returnToDeckIfGone(ServerLevel world) {
        Vec3 deck = getDeck();
        boolean fell = antha.getY() < deck.y - MAX_DROP_BELOW_DECK;
        boolean tooFar = antha.position().subtract(deck).horizontalDistanceSqr() > getLeash() * getLeash();
        if ((fell || tooFar) && binding == null) {
            returnToDeck(world);
        }
    }

    public void returnToDeck(ServerLevel world) {
        Vec3 deck = getDeck();
        puff(world);
        antha.setFlying(false);
        antha.setDeltaMovement(Vec3.ZERO);
        antha.getNavigation().stop();
        antha.teleportTo(deck.x, deck.y, deck.z);
        puff(world);
        antha.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 0.6F);
    }

    protected void puff(ServerLevel world) {
        world.sendParticles(ParticleTypes.CLOUD, antha.getX(), antha.getY(0.5), antha.getZ(), 30, 0.4, 0.9, 0.4, 0.05);
    }

    // Lightning

    /** Lightning that never burns, hurts or damages anything. Damage is dealt separately. */
    public static void showLightning(ServerLevel world, Vec3 pos) {
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world);
        if (lightning != null) {
            lightning.moveTo(pos);
            lightning.setVisualOnly(true);
            world.addFreshEntity(lightning);
        }
    }

    private void tickStrikes(ServerLevel world) {
        for (Iterator<Strike> iterator = strikes.iterator(); iterator.hasNext(); ) {
            Strike strike = iterator.next();
            if (strike.ticksLeft-- > 0) {
                strike.warn(world);
                continue;
            }
            iterator.remove();
            showLightning(world, strike.pos);
            for (ServerPlayer player : fighters(world)) {
                Vec3 offset = player.position().subtract(strike.pos);
                if (offset.horizontalDistanceSqr() <= LIGHTNING_RADIUS * LIGHTNING_RADIUS && Math.abs(offset.y) <= 4.0) {
                    antha.hit(player, ModDamageTypes.ANTHA_LIGHTNING, AnthaEntity.LIGHTNING_DAMAGE);
                }
            }
        }
    }

    /** The floor under a point, or the point itself if there is none close by. */
    private static Vec3 groundBelow(ServerLevel world, Vec3 pos) {
        BlockPos.MutableBlockPos block = BlockPos.containing(pos).mutable();
        for (int i = 0; i < 12; i++) {
            BlockPos below = block.below();
            if (!world.getBlockState(below).getCollisionShape(world, below).isEmpty()) {
                return new Vec3(pos.x, block.getY(), pos.z);
            }
            block.move(Direction.DOWN);
        }
        return pos;
    }

    // Helpers

    protected EntityType<? extends Mob> getHelperType() {
        return ModEntities.ANTHA_GOAT;
    }

    protected int getMaxHelpers() {
        return MAX_GOATS;
    }

    protected SoundEvent getHelperSound() {
        return SoundEvents.GOAT_SCREAMING_AMBIENT;
    }

    private List<? extends Mob> helpers(ServerLevel world) {
        return world.getEntities(getHelperType(), new AABB(getDeck(), getDeck()).inflate(ARENA_RADIUS * 2),
                helper -> helper.isAlive() && ((FightHelper) helper).isOwnedBy(antha));
    }

    private void callHelpers(ServerLevel world) {
        int count = Math.min(HELPERS_PER_CALL, getMaxHelpers() - helpers(world).size());
        for (int i = 0; i < count; i++) {
            Mob helper = getHelperType().create(world);
            if (helper == null) {
                return;
            }
            Vec3 spot = findHelperSpot(world, helper);
            helper.moveTo(spot.x, spot.y, spot.z, antha.getRandom().nextFloat() * 360.0F, 0.0F);
            ((FightHelper) helper).setOwner(antha);
            world.addFreshEntity(helper);
            world.sendParticles(ParticleTypes.CLOUD, spot.x, spot.y + 0.6, spot.z, 15, 0.4, 0.4, 0.4, 0.02);
            helper.playSound(getHelperSound(), 1.0F, 1.0F);
        }
    }

    private Vec3 findHelperSpot(ServerLevel world, Mob helper) {
        for (int attempt = 0; attempt < 10; attempt++) {
            Vec3 spot = getDeck().add(antha.getRandom().nextIntBetweenInclusive(-5, 5), 0, antha.getRandom().nextIntBetweenInclusive(-5, 5));
            BlockPos floor = BlockPos.containing(spot).below();
            if (world.getBlockState(floor).isRedstoneConductor(world, floor) && world.noCollision(helper, helper.getType().getDimensions().makeBoundingBox(spot))) {
                return spot;
            }
        }
        return getDeck();
    }

    // Cheaters

    public void bindCheater(ServerLevel world, ServerPlayer player) {
        releaseCheater();
        strikes.clear();
        Vec3 ground = groundBelow(world, player.position());
        BlockPos floor = BlockPos.containing(ground).below();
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

    public boolean isBound(@Nullable ServerPlayer player) {
        return binding != null && binding.isFor(player);
    }

    // Boss bar and ending

    private void updateBossBar(ServerLevel world) {
        bossBar.setProgress(antha.getHealth() / antha.getMaxHealth());
        bossBar.setColor(getBossBarColor());
        for (ServerPlayer player : world.players()) {
            if (isInArena(player)) {
                bossBar.addPlayer(player);
            } else {
                bossBar.removePlayer(player);
            }
        }
    }

    protected BossEvent.BossBarColor getBossBarColor() {
        return switch (phase) {
            case 1 -> BossEvent.BossBarColor.WHITE;
            case 2 -> BossEvent.BossBarColor.YELLOW;
            default -> BossEvent.BossBarColor.RED;
        };
    }

    public ServerBossEvent getBossBar() {
        return bossBar;
    }

    void hideBossBar(ServerPlayer player) {
        bossBar.removePlayer(player);
    }

    /** Nobody is left to fight. */
    protected void reset(ServerLevel world) {
        antha.setHealth(antha.getMaxHealth());
        puff(world);
        antha.discard();
    }

    /** He was beaten by everyone who is still fighting, whoever landed the last hit. */
    void creditFighters() {
        if (!isEntering() && antha.level() instanceof ServerLevel world) {
            fighters(world).forEach(player -> ModAdvancements.beat(player, antha.getType()));
        }
    }

    /** Cleans up everything the fight leaves in the world. Safe to call more than once. */
    void end() {
        releaseCheater();
        strikes.clear();
        bossBar.removeAllPlayers();
        if (antha.level() instanceof ServerLevel world) {
            helpers(world).forEach(helper -> ((FightHelper) helper).vanish());
        }
    }

    // Saving

    CompoundTag toNbt() {
        CompoundTag nbt = new CompoundTag();
        if (home != null) {
            /*? if >=26.1 {*//*nbt.store("Home", BlockPos.CODEC, home)*//*?} else {*/nbt.put("Home", NbtUtils.writeBlockPos(home))/*?}*/;
        }
        if (landing != null) {
            /*? if >=26.1 {*//*nbt.store("Landing", BlockPos.CODEC, landing)*//*?} else {*/nbt.put("Landing", NbtUtils.writeBlockPos(landing))/*?}*/;
        }
        nbt.putInt("Phase", phase);
        nbt.putFloat("DamageShare", damageShare);
        nbt.putBoolean("Hovering", entering);
        nbt.putInt("HoverTicks", entranceTicks);
        nbt.putBoolean("RoarPending", roarPending);
        nbt.putLong("LastPlayerTime", lastPlayerTime);
        return nbt;
    }

    void readNbt(CompoundTag nbt) {
        home = readPos(nbt, "Home");
        landing = readPos(nbt, "Landing");
        phase = Mth.clamp(nbt.getInt("Phase"), 1, 3);
        damageShare = nbt.contains("DamageShare") ? nbt.getFloat("DamageShare") : 1.0F;
        entering = nbt.getBoolean("Hovering");
        entranceTicks = nbt.getInt("HoverTicks");
        roarPending = nbt.getBoolean("RoarPending");
        lastPlayerTime = nbt.getLong("LastPlayerTime");
        // He may have been saved in the middle of a flying move that won't be picked up again.
        antha.setFlying(false);
    }

    @Nullable
    private static BlockPos readPos(CompoundTag nbt, String key) {
        //? if >=26.1 {
        /*return nbt.read(key, BlockPos.CODEC).orElse(null);
        *///?} elif >=1.21 {
        return NbtUtils.readBlockPos(nbt, key).orElse(null);
        //?} else {
        /*return nbt.contains(key) ? NbtUtils.readBlockPos(nbt.getCompound(key)) : null;
        *///?}
    }

    /** A spot lightning is about to hit, marked so players can step away. */
    private static class Strike {
        private final Vec3 pos;
        private int ticksLeft = LIGHTNING_WARNING;

        private Strike(Vec3 pos) {
            this.pos = pos;
        }

        private void warn(ServerLevel world) {
            if (ticksLeft == LIGHTNING_WARNING - 1) {
                world.playSound(null, pos.x, pos.y, pos.z, SoundEvents.TRIDENT_RETURN, SoundSource.HOSTILE, 1.5F, 0.6F);
            }
            for (int i = 0; i < 12; i++) {
                double angle = Math.PI * 2 * i / 12;
                world.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x + Math.cos(angle) * LIGHTNING_RADIUS, pos.y + 0.15,
                        pos.z + Math.sin(angle) * LIGHTNING_RADIUS, 1, 0, 0, 0, 0);
            }
        }
    }
}
