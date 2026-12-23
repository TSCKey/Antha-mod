plugins {
    // Loaded once here, because the modules using it share its background services.
    id("net.neoforged.moddev") version "2.0.150" apply false
    id("net.neoforged.moddev.legacyforge") version "2.0.150" apply false
}

stonecutter active "1.21.1"

stonecutter parameters {
    // Which tables of stonecutter.properties.toml count for a module: its Minecraft version's and its loader's.
    properties {
        tags(current.version, branch.id)
    }

    // What Minecraft 26.1 merely calls something else. The code is written with the old names, and gets the new ones there.
    if (current.parsed >= "26.1") replacements {
        val names = mapOf(
            "ResourceLocation" to "Identifier",
            "net.minecraft.Util;" to "net.minecraft.util.Util;",
            "entity.projectile.AbstractArrow;" to "entity.projectile.arrow.AbstractArrow;",
            "entity.projectile.ThrownTrident;" to "entity.projectile.arrow.ThrownTrident;",
            "entity.monster.Spider;" to "entity.monster.spider.Spider;",
            "entity.boss.EnderDragonPart;" to "entity.boss.enderdragon.EnderDragonPart;",
            "RelativeMovement" to "Relative",
            "MobSpawnType" to "EntitySpawnReason",
            "getMinBuildHeight()" to "getMinY()",
            "getMaxBuildHeight()" to "getMaxY() + 1",
            "noCollission()" to "noCollision()",
            "registryOrThrow(" to "lookupOrThrow(",
            "getHolderOrThrow(" to "getOrThrow(",
            "getNormal()" to "getUnitVec3i()",
            ".location()" to ".identifier()",
            ".serverLevel()" to ".level()",
            ".toLong()" to ".pack()",
            "inGround &&" to "isInGround() &&",
            "import net.minecraft.world.InteractionResultHolder;" to "import net.minecraft.world.InteractionResult;",
            "InteractionResultHolder<ItemStack>" to "InteractionResult",
            "causeFallDamage(float " to "causeFallDamage(double ",
            "EntityDataAccessor<Vector3f>" to "EntityDataAccessor<org.joml.Vector3fc>",
            "sendParticles(ParticleTypes.FLASH," to "sendParticles(net.minecraft.core.particles.ColorParticleOption.create(ParticleTypes.FLASH, -1),",
            "List<Component> tooltip, TooltipFlag" to "net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> tooltip, TooltipFlag",
            "tooltip.add(" to "tooltip.accept(",
            "UseAnim.SPEAR" to "ItemUseAnimation.TRIDENT",
            "item.UseAnim;" to "item.ItemUseAnimation;",
            "UseAnim getUseAnimation" to "ItemUseAnimation getUseAnimation",
            "properties.DirectionProperty;" to "properties.EnumProperty;",
            "DirectionProperty FACING" to "EnumProperty<Direction> FACING",
            // Drawing works very differently there. See the package client.compat in common/src/modern.
            "import net.minecraft.gametest.framework.GameTest;" to "",
            "net.minecraft.world.entity.projectile.Arrow;" to "net.minecraft.world.entity.projectile.arrow.Arrow;",
            ".getRecipeManager()" to ".recipeAccess()",
            "registries.asGetterLookup()" to "registries",
            "getSharedSpawnPos()" to "getRespawnData().pos()",
            "getInventory().items" to "getInventory().getNonEquipmentItems()",
            "net.minecraft.world.entity.monster.Husk" to "net.minecraft.world.entity.monster.zombie.Husk",
            "net.minecraft.world.entity.animal.IronGolem" to "net.minecraft.world.entity.animal.golem.IronGolem",
            "net.minecraft.world.entity.monster.Pillager" to "net.minecraft.world.entity.monster.illager.Pillager",
            "h.getTags()" to "h.entityTags()",
            "mc.getToasts()" to "mc.getToastManager()",
            "mc.level.disconnect()" to "mc.level.disconnect(net.minecraft.client.multiplayer.ClientLevel.DEFAULT_QUIT_MESSAGE)",
            "mc.disconnect(new TitleScreen())" to "mc.disconnect(new TitleScreen(), false)",
            "mc.resizeDisplay()" to "mc.resizeGui()",
            ".getHolder(net" to ".get(net",
            "tag.getLong(\"City\")" to "tag.getLongOr(\"City\", 0)",
            "net.minecraft.client.renderer.RenderType;" to "net.minecraft.client.renderer.rendertype.RenderType;",
            "RenderType.entityCutoutNoCull(" to "net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(",
            "LightTexture." to "LightCoordsUtil.",
            "net.minecraft.client.renderer.LightTexture;" to "net.minecraft.util.LightCoordsUtil;",
            "RenderSystem.enableBlend();" to "",
            "RenderSystem.defaultBlendFunc();" to "",
            "RenderSystem.disableBlend();" to "",
            "import com.mojang.blaze3d.systems.RenderSystem;" to "",
            "grabOrReleaseMouse(window.getWindow()," to "grabOrReleaseMouse(window,",
            ".isSolidRender(world, next)" to ".isSolidRender()",
            "LevelRenderer.getLightColor(" to "LevelRenderer.getLightCoords(",
            "client.getTimer()" to "client.getDeltaTracker()",
            "state.updateTime(time, 1.0F);" to "",
            "state.getAccumulatedTime()" to "net.tsckey.dodo.client.compat.KeyframeAnimations.getMillis(state, time)",
        ) + mapOf(
            "gui" to listOf("GuiGraphics"),
            "animation" to listOf("KeyframeAnimations"),
            "model" to listOf("Model", "EntityModel", "HierarchicalModel"),
            "renderer.block" to listOf("BlockRenderDispatcher"),
            "renderer.blockentity" to listOf("BeaconRenderer"),
            "renderer.entity" to listOf("EntityRenderer", "MobRenderer", "ItemRenderer", "RenderLayerParent"),
            "renderer.entity.layers" to listOf("RenderLayer", "EyesLayer"),
        ).flatMap { (place, classes) -> classes.map { "net.minecraft.client.$place.$it;" to "net.tsckey.dodo.client.compat.$it;" } }
        names.forEach { (old, new) -> string(true) { replace(old, new) } }

        // The second pair would lead back to the old names, which nothing needs.
        fun pattern(old: String, new: String) = regex(true) { replace(old, new, "(?!)", "") }
        pattern("displayClientMessage\\((.*), true\\)", "sendOverlayMessage($1)")
        // What only the tests and the scripted client do.
        pattern("\\bgeneric\\.max_health\\b", "max_health")
        for ((old, new) in mapOf("doMobSpawning" to "spawn_mobs", "doDaylightCycle" to "advance_time", "sendCommandFeedback" to "send_command_feedback",
                "doWeatherCycle" to "advance_weather", "keepInventory" to "keep_inventory")) {
            pattern("gamerule $old\\b", "gamerule $new")
        }
        pattern("\\b(chunk|cp)\\.([xz])\\b(?!\\()", "$1.$2()")
        pattern("getChunk\\(at\\.x, at\\.z\\)", "getChunk(at.x(), at.z())")
        pattern("isOnCooldown\\((Items\\.SHIELD|tier\\.item)\\)", "isOnCooldown(new ItemStack($1))")
        pattern("(?<=[)s])(?<!StructureManager\\(\\))\\.get\\((type|ARK|Antha\\.(?:id|vanillaId)\\(\"\\w+\"\\)|BuiltinStructures\\.\\w+|WorldPresets\\.NORMAL)\\)", ".getValue($1)")
        pattern("\\b(city|nest|ark)\\.generate\\((?=registries)", "Modern.generate($1, ")
        pattern("(\\w+(?:\\(context\\)\\.get\\(0\\))?)\\.saveWithoutId\\(new (?:net\\.minecraft\\.nbt\\.)?CompoundTag\\(\\)\\)", "Modern.save($1)")
        pattern("\\b(copy|loaded|heart|lying)\\.load\\(", "Modern.load($1, ")
        pattern("(?<!gameMode)\\.interact\\(player, InteractionHand\\.MAIN_HAND\\)", ".interact(player, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO)")
        pattern("\\b(one|goat)\\.doHurtTarget\\(player\\)", "$1.doHurtTarget(context.getLevel(), player)")
        pattern("getInventory\\(\\)\\.selected = (\\d);", "getInventory().setSelectedSlot($1);")
        pattern("gameMode\\.interact\\(mc\\.player, (\\w+\\(\\)), ", "gameMode.interact(mc.player, $1, new net.minecraft.world.phys.EntityHitResult($1), ")
        pattern("assemble\\(input, .*?registryAccess\\(\\)\\)", "assemble(input)")
        pattern("teleportTo\\(world\\(\\), ([^;]*), ([^,;]+), ([^,;)]+)\\)", "teleportTo(world(), $1, Set.of(), $2, $3, true)")
        pattern("mc\\.screen\\.keyPressed\\((\\d+), 0, 0\\)", "mc.screen.keyPressed(new net.minecraft.client.input.KeyEvent($1, 0, 0))")
        pattern("\\bReceivingLevelScreen\\b", "LevelLoadingScreen")
        pattern("RenderType(\\.|::)(entityTranslucent|entityTranslucentEmissive|eyes|lightning)\\b", "net.minecraft.client.renderer.rendertype.RenderTypes$1$2")
        pattern("(?:\\w+|Minecraft\\.getInstance\\(\\))\\.get(ItemRenderer|BlockRenderDispatcher)\\(\\)", "net.tsckey.dodo.client.compat.$1.INSTANCE")
        // Only entities are put somewhere like this. Their navigation still moves them.
        pattern("(?<!avigation\\(\\)\\.)(?<!avigation\\.)\\bmoveTo\\(", "snapTo(")
        pattern("new ChunkPos\\((?=[^,()]*(?:\\([^()]*\\))?\\))", "ChunkPos.containing(")
        pattern("InteractionResult(?:Holder)?\\.sidedSuccess\\(.*\\)", "InteractionResult.SUCCESS")
        for (result in listOf("fail", "pass", "consume", "success")) {
            pattern("InteractionResultHolder\\.$result\\(\\w+\\)", "InteractionResult.${result.uppercase()}")
        }
        pattern("DustParticleOptions\\(new Vector3f\\(", "DustParticleOptions(net.minecraft.util.ARGB.colorFromFloat(1.0F, ")
        pattern("(\\w+)\\.isDamageSourceBlocked\\(", "net.tsckey.dodo.platform.Blocking.blocks($1, ")
        pattern("\\.create\\(world\\)", ".create(world, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED)")
        // Missing values have to be dealt with there.
        pattern("\\bnbt\\.getInt\\((\\S+?)\\)", "nbt.getIntOr($1, 0)")
        pattern("\\bnbt\\.getLong\\((\\S+?)\\)", "nbt.getLongOr($1, 0)")
        pattern("\\bnbt\\.getFloat\\((\\S+?)\\)", "nbt.getFloatOr($1, 0)")
        pattern("\\bnbt\\.getByte\\((\\S+?)\\)", "nbt.getByteOr($1, (byte) 0)")
        pattern("\\bnbt\\.getBoolean\\((\\S+?)\\)", "nbt.getBooleanOr($1, false)")
        pattern("\\bnbt\\.getString\\((\\S+?)\\)", "nbt.getStringOr($1, \"\")")
        pattern("\\bnbt\\.getCompound\\((\\S+?)\\)", "nbt.getCompoundOrEmpty($1)")
        pattern("\\b(nbt|saved)\\.getList\\((\"\\w+\"), [\\w.]+\\)", "$1.getListOrEmpty($2)")
        // What an entity saves goes through something new, which SaveData turns back into what it was.
        pattern("(?:public|protected) void addAdditionalSaveData\\(CompoundTag nbt\\) \\{", "protected void addAdditionalSaveData(net.minecraft.world.level.storage.ValueOutput output) { CompoundTag nbt = net.tsckey.dodo.platform.SaveData.of(output);")
        pattern("(?:public|protected) void readAdditionalSaveData\\(CompoundTag nbt\\) \\{", "protected void readAdditionalSaveData(net.minecraft.world.level.storage.ValueInput input) { CompoundTag nbt = net.tsckey.dodo.platform.SaveData.of(input);")
        pattern("super\\.addAdditionalSaveData\\(nbt\\)", "super.addAdditionalSaveData(output)")
        pattern("super\\.readAdditionalSaveData\\(nbt\\)", "super.readAdditionalSaveData(input)")
        // Only the server hurts anyone there.
        pattern("public boolean hurt\\(DamageSource source, float amount\\)", "public boolean hurtServer(ServerLevel serverWorld, DamageSource source, float amount)")
        pattern("super\\.hurt\\(source, ", "super.hurtServer(serverWorld, source, ")
        pattern("(?<!super)\\.hurt\\(", ".hurtOrSimulate(")
        pattern("(?<!\\.)\\bhurt\\(ModDamageTypes", "hurtOrSimulate(ModDamageTypes")
        pattern("public boolean isInvulnerableTo\\(DamageSource source\\)", "public boolean isInvulnerableTo(ServerLevel serverWorld, DamageSource source)")
        pattern("super\\.isInvulnerableTo\\(source\\)", "super.isInvulnerableTo(serverWorld, source)")
        pattern("void customServerAiStep\\(\\)", "void customServerAiStep(net.minecraft.server.level.ServerLevel serverWorld)")
        pattern("super\\.customServerAiStep\\(\\)", "super.customServerAiStep(serverWorld)")
        pattern("boolean doHurtTarget\\(Entity target\\)", "boolean doHurtTarget(net.minecraft.server.level.ServerLevel serverWorld, Entity target)")
        pattern("super\\.doHurtTarget\\(target\\)", "super.doHurtTarget(serverWorld, target)")
    }
}
