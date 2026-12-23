package net.tsckey.dodo.test.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.server.WorldLoader;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The test server leaves out the dimensions of data packs, unlike every other server. Forge tests on a normal one. */
@Mixin(GameTestServer.class)
public abstract class TestDimensionsMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target =
            "Lnet/minecraft/world/level/levelgen/WorldDimensions;bake(Lnet/minecraft/core/Registry;)Lnet/minecraft/world/level/levelgen/WorldDimensions$Complete;"))
    private static WorldDimensions.Complete antha$addDataDimensions(WorldDimensions dimensions, Registry<LevelStem> none, Operation<WorldDimensions.Complete> bake,
                                                                    @Local(argsOnly = true) WorldLoader.DataLoadContext context) {
        return bake.call(dimensions, context.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM));
    }
}
