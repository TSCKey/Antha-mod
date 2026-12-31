package net.tsckey.dodo.test;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.tsckey.dodo.Antha;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Tests aren't found by their annotation there, but registered like anything else. */
public class AnthaGameTests {
    public static final String EMPTY_STRUCTURE = "antha:gametest_empty";

    private static final List<Class<?>> TESTS = List.of(AnthaStaffGameTest.class, AnthaItemsGameTest.class,
            ArkGameTest.class, EyeOfAnthaGameTest.class, AnthaFightGameTest.class, SlayedGameTest.class, KalkabotGameTest.class, MirajGameTest.class,
            DreadGameTest.class, IramGameTest.class, NasnasGameTest.class, AdvancementGameTest.class, BossScalingGameTest.class);

    public static void register(RegisterGameTestsEvent event) {
        Map<String, Holder<TestEnvironmentDefinition<?>>> batches = new HashMap<>();
        for (Class<?> tests : TESTS) {
            Arrays.stream(tests.getDeclaredMethods()).filter(method -> method.isAnnotationPresent(GameTest.class))
                    .sorted(Comparator.comparing(Method::getName)).forEach(method -> {
                        GameTest test = method.getAnnotation(GameTest.class);
                        // Tests with different surroundings don't run at the same time.
                        var batch = batches.computeIfAbsent(test.batch(), name -> event.registerEnvironment(Antha.id(name.toLowerCase(Locale.ROOT))));
                        event.registerTest(Antha.id((tests.getSimpleName() + "." + method.getName()).toLowerCase(Locale.ROOT)),
                                new Instance(tests, method, new TestData<>(batch, Identifier.parse(test.template()), test.timeoutTicks(), 0, true,
                                        Rotation.NONE, false, 1, 1, test.skyAccess(), 0)));
                    });
        }
    }

    /** A player in survival who isn't connected to anything. */
    public static Player player(GameTestHelper context) {
        return context.makeMockPlayer(GameType.SURVIVAL);
    }

    private static final class Instance extends GameTestInstance {
        private final Class<?> tests;
        private final Method method;

        Instance(Class<?> tests, Method method, TestData<Holder<TestEnvironmentDefinition<?>>> data) {
            super(data);
            this.tests = tests;
            this.method = method;
        }

        @Override
        public void run(GameTestHelper context) {
            try {
                AnthaFightGameTest.gearAdvantage(context, 100);
                method.invoke(tests.getConstructor().newInstance(), context);
            } catch (InvocationTargetException e) {
                if (e.getCause() instanceof RuntimeException failure) {
                    throw failure;
                }
                throw new IllegalStateException(e.getCause());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return MapCodec.unit(this);
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Antha");
        }
    }
}
