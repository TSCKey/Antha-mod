package net.tsckey.dodo.effect;

//? if >=1.21 {
import net.minecraft.core.Holder;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.tsckey.dodo.Antha;
import net.tsckey.dodo.ModContent;

public final class ModEffects {
    /** Al-jathoom comes for whoever sleeps with it (see Nightmares). It does nothing else, and lasts until then. */
    public static final MobEffect DREAD = new DreadEffect();

    private ModEffects() {
    }

    public static void register(ModContent.Registrar registrar) {
        registrar.register(BuiltInRegistries.MOB_EFFECT, Antha.id("dread"), DREAD);
    }

    public static /*? if >=1.21 {*/Holder<MobEffect>/*?} else {*//*MobEffect*//*?}*/ dread() {
        return /*? if >=1.21 {*/BuiltInRegistries.MOB_EFFECT.wrapAsHolder(DREAD)/*?} else {*//*DREAD*//*?}*/;
    }

    public static boolean hasDread(LivingEntity entity) {
        return entity.hasEffect(dread());
    }

    public static void giveDread(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(dread(), MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
    }

    /** Its constructor isn't public in the game. */
    private static class DreadEffect extends MobEffect {
        DreadEffect() {
            super(MobEffectCategory.HARMFUL, 0x5B4A9E);
        }
    }
}
