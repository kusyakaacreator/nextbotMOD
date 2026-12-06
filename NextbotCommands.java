package com.ultimateescape.command;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.ultimateescape.entity.NextbotEntity;
import com.ultimateescape.profile.NextbotProfile;
import com.ultimateescape.profile.NextbotProfiles;
import com.ultimateescape.registry.ModEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "ultimateescape")
public final class NextbotCommands {
    private NextbotCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("nextbot")
            .then(Commands.literal("create")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("id", StringArgumentType.word())
                .then(Commands.argument("name", StringArgumentType.string())
                .then(Commands.argument("speed", DoubleArgumentType.doubleArg(0.1D, 4.0D))
                .then(Commands.argument("damage", FloatArgumentType.floatArg(0.0F, 1000.0F))
                .then(Commands.argument("width", FloatArgumentType.floatArg(0.25F, 4.0F))
                .then(Commands.argument("height", FloatArgumentType.floatArg(0.5F, 6.0F))
                    .executes(context -> {
                        String id = StringArgumentType.getString(context, "id").toLowerCase(java.util.Locale.ROOT);
                        if (!id.matches("[a-z0-9_-]{1,32}")) {
                            context.getSource().sendFailure(Component.literal("ID: только a-z, 0-9, _ и -, максимум 32 символа."));
                            return 0;
                        }
                        NextbotProfile profile = new NextbotProfile(id,
                            StringArgumentType.getString(context, "name"),
                            DoubleArgumentType.getDouble(context, "speed"),
                            FloatArgumentType.getFloat(context, "damage"),
                            FloatArgumentType.getFloat(context, "width"),
                            FloatArgumentType.getFloat(context, "height"));
                        NextbotProfiles.put(profile);
                        context.getSource().sendSuccess(() -> Component.literal("Профиль '" + profile.name() + "' сохранён. Текстура: config/ultimateescape/textures/" + id + ".png"), true);
                        return 1;
                    }))))))))
            .then(Commands.literal("spawn")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("id", StringArgumentType.word()).executes(context -> {
                    String id = StringArgumentType.getString(context, "id").toLowerCase(java.util.Locale.ROOT);
                    NextbotProfile profile = NextbotProfiles.get(id);
                    if (profile == null) {
                        context.getSource().sendFailure(Component.literal("Профиль не найден. Используй /nextbot list."));
                        return 0;
                    }
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    NextbotEntity entity = ModEntities.NEXTBOT.get().create(player.serverLevel());
                    if (entity == null) return 0;
                    entity.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
                    entity.applyProfile(profile);
                    entity.finalizeSpawn(player.serverLevel(), player.serverLevel().getCurrentDifficultyAt(BlockPos.containing(player.position())), MobSpawnType.COMMAND, null, null);
                    player.serverLevel().addFreshEntity(entity);
                    context.getSource().sendSuccess(() -> Component.literal("Создан Nextbot: " + profile.name()), true);
                    return 1;
                })))
            .then(Commands.literal("list").executes(context -> {
                var profiles = NextbotProfiles.all();
                if (profiles.isEmpty()) context.getSource().sendSuccess(() -> Component.literal("Нет сохранённых профилей."), false);
                else profiles.forEach(profile -> context.getSource().sendSuccess(() -> Component.literal(profile.id() + " — " + profile.name() + " (скорость " + profile.speed() + ")"), false));
                return profiles.size();
            }))
            .then(Commands.literal("parkour")
                .then(Commands.argument("ability", StringArgumentType.word()).executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    String ability = StringArgumentType.getString(context, "ability").toLowerCase(java.util.Locale.ROOT);
                    if (!java.util.Set.of("dash", "wall_jump", "wall_bounce", "double_jump", "slide", "wall_run", "boost", "air_control").contains(ability)) {
                        context.getSource().sendFailure(Component.literal("Способность: dash, wall_jump, wall_bounce, double_jump, slide, wall_run или boost, air_control."));
                        return 0;
                    }
                    var data = player.getPersistentData();
                    String key = "ue_ability_" + ability;
                    boolean currentlyEnabled = !data.contains(key) || data.getBoolean(key);
                    boolean enabled = !currentlyEnabled;
                    data.putBoolean(key, enabled);
                    if (!enabled && ability.equals("boost")) data.putBoolean("ue_boost", false);
                    if (!enabled && ability.equals("wall_run")) data.putBoolean("ue_wallrun", false);
                    if (!enabled && ability.equals("slide")) data.putLong("ue_slide_until", 0L);
                    String state = enabled ? "включена" : "отключена";
                    context.getSource().sendSuccess(() -> Component.literal("Способность " + ability + " " + state + " для вашего персонажа."), false);
                    return 1;
                })))
            .then(Commands.literal("reload").requires(source -> source.hasPermission(2)).executes(context -> {
                NextbotProfiles.load();
                context.getSource().sendSuccess(() -> Component.literal("Библиотека Nextbot перезагружена."), true);
                return 1;
            }));
        event.getDispatcher().register(root);
    }
}
