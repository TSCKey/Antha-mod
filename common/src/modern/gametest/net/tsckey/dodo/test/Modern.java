package net.tsckey.dodo.test;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.clock.WorldClocks;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import java.util.List;
import java.util.function.Predicate;

/** Things the tests do that need more than another name. */
final class Modern {
    private Modern() {
    }

    static CompoundTag save(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
    }

    static CompoundTag saveWithId(Entity entity) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
        entity.save(output);
        return output.buildResult();
    }

    static void load(Entity entity, CompoundTag nbt) {
        entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), nbt));
    }

    /** Someone who has been here before is loaded, and in the right world, before they join. */
    static ServerPlayer readSaved(ServerPlayer player) {
        CompoundTag nbt = player.level().getServer().getPlayerList().loadPlayerData(player.nameAndId()).orElse(null);
        if (nbt == null) {
            return player;
        }
        ServerLevel world = player.level().getServer().getLevel(nbt.read("Dimension", Level.RESOURCE_KEY_CODEC).orElse(Level.OVERWORLD));
        ServerPlayer saved = new ServerPlayer(world.getServer(), world, player.getGameProfile(), player.clientInformation());
        load(saved, nbt);
        return saved;
    }

    static void setDayTime(ServerLevel world, long time) {
        world.getServer().clockManager().setTotalTicks(world.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).getOrThrow(WorldClocks.OVERWORLD), time);
    }

    static void addTooltip(Item item, List<Component> lines) {
        item.appendHoverText(new ItemStack(item), Item.TooltipContext.EMPTY, TooltipDisplay.DEFAULT, lines::add, TooltipFlag.NORMAL);
    }

    static StructureStart generate(Structure structure, RegistryAccess registries, ChunkGenerator generator, BiomeSource biomes, RandomState noise,
                                   StructureTemplateManager templates, long seed, ChunkPos chunk, int references, LevelHeightAccessor height,
                                   Predicate<Holder<Biome>> valid) {
        return structure.generate(registries.lookupOrThrow(Registries.STRUCTURE).wrapAsHolder(structure), Level.OVERWORLD, registries, generator, biomes,
                noise, templates, seed, chunk, references, height, valid);
    }
}
