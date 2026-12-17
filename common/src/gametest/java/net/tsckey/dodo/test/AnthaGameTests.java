package net.tsckey.dodo.test;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.block.Rotation;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Collects the tests itself, so that every loader runs the same ones in the same way. */
public class AnthaGameTests {
    public static final String EMPTY_STRUCTURE = "antha:gametest_empty";

    private static final List<Class<?>> TESTS = List.of(AnthaStaffGameTest.class, AnthaItemsGameTest.class,
            ArkGameTest.class, EyeOfAnthaGameTest.class, AnthaFightGameTest.class);

    @GameTestGenerator
    public static Collection<TestFunction> all() {
        return TESTS.stream().flatMap(tests -> Arrays.stream(tests.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(GameTest.class))
                .sorted(Comparator.comparing(Method::getName))
                .map(method -> function(tests, method))).toList();
    }

    private static TestFunction function(Class<?> tests, Method method) {
        GameTest test = method.getAnnotation(GameTest.class);
        String name = (tests.getSimpleName() + "." + method.getName()).toLowerCase(Locale.ROOT);
        return new TestFunction(test.batch(), name, test.template(), Rotation.NONE, test.timeoutTicks(), test.setupTicks(),
                test.required(), test.manualOnly(), test.attempts(), test.requiredSuccesses(), test.skyAccess(),
                context -> run(tests, method, context));
    }

    private static void run(Class<?> tests, Method method, GameTestHelper context) {
        try {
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
}
