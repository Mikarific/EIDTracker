package com.mikarific.eidtracker.commands;

import com.mikarific.eidtracker.mixins.accessors.CommandSelectionAccessor;
import com.mikarific.eidtracker.mixins.accessors.EntityAccessor;
import com.mikarific.eidtracker.networking.ServerNetworkingHandler;
import com.mikarific.eidtracker.networking.packets.CounterPayload;
import com.mikarific.eidtracker.networking.packets.SubscribePayload;
import com.mikarific.eidtracker.utils.TrackerManager;
import com.mikarific.eidtracker.utils.Translation;
//? if <=26.1.2
import com.mikarific.eidtracker.utils.TweakerooHelper;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
//? if <=26.1.2
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
//? if >1.21.10
//import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class EIDCommand {
    public static final Set<UUID> subscribers = ConcurrentHashMap.newKeySet();
    //? if <=26.1.2
    public static boolean singleplayerEntityIdFix = false;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandSelectionAccessor environment) {
        dispatcher.register(Commands.literal("eid")
            //? if <=1.21.10
            .requires((source) -> source.hasPermission(2))
            //? else
            //.requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
            .then(Commands.literal("get").executes(c -> get(c.getSource())))
            .then(Commands.literal("set")
                .then(Commands.argument("value", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE))
                    .executes(c -> set(c.getSource(), IntegerArgumentType.getInteger(c, "value")))
                )
            )
            .then(Commands.literal("increment")
                .executes(c -> increment(c.getSource(), 1))
                .then(Commands.argument("value", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE))
                    .executes(c -> increment(c.getSource(), IntegerArgumentType.getInteger(c, "value")))
                )
            )
            .then(Commands.literal("decrement")
                .executes(c -> decrement(c.getSource(), 1))
                .then(Commands.argument("value", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE))
                    .executes(c -> decrement(c.getSource(), IntegerArgumentType.getInteger(c, "value")))
                )
            )
            .then(Commands.literal("track")
                .executes(c -> track(c.getSource()))
                .then(Commands.literal("start")
                    .executes(c -> beginTrack(c.getSource()))
                )
                .then(Commands.literal("stop")
                    .executes(c -> endTrack(c.getSource()))
                )
            )
            .then(Commands.literal("entity")
                .executes(c -> entity(c.getSource(), c.getSource().getEntityOrException()))
                .then(Commands.argument("entity", EntityArgument.entities())
                    .executes(c -> entity(c.getSource(), EntityArgument.getEntity(c, "entity")))
                )
            )
        );
        if (environment.eidtracker$getIncludeDedicated()) {
            dispatcher.register(Commands.literal("eid")
                //? if <=1.21.10
                .requires((source) -> source.getPlayer() != null && ServerNetworkingHandler.hasClientMod(source.getPlayer().getUUID()) && source.hasPermission(2))
                //? else
                //.requires((source) -> source.getPlayer() != null && ServerNetworkingHandler.hasClientMod(source.getPlayer().getUUID()) && source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.literal("subscribe")
                    .executes(context -> subscribe(context.getSource()))
                )
            );
        }
        //? if <=26.1.2 {
        if (environment.eidtracker$getIncludeIntegrated() && !TweakerooHelper.isTweakerooInstalled()) {
            dispatcher.register(Commands.literal("eid")
                    .then(Commands.literal("fix")
                            .executes(c -> fix(c.getSource(), !singleplayerEntityIdFix))
                            .then(Commands.argument("value", BoolArgumentType.bool())
                                    .executes(c -> fix(c.getSource(), BoolArgumentType.getBool(c, "value")))
                            )
                    )
            );
        }
        //?}
    }

    private static int get(CommandSourceStack source) {
        int value = EntityAccessor.eidtracker$getEntityCounter().get();
        Component displayId = Component.literal(String.valueOf(value)).withStyle(ChatFormatting.YELLOW);
        source.sendSuccess(() -> Translation.tr(source.getPlayer(), "eidtracker.commands.eid.get", displayId), false);

        return Command.SINGLE_SUCCESS;
    }

    private static int set(CommandSourceStack source, int value) {
        EntityAccessor.eidtracker$getEntityCounter().set(value);

        MutableComponent displayValue = Component.literal(String.valueOf(value)).withStyle(ChatFormatting.YELLOW);
        source.sendSuccess(() -> Translation.tr(source.getPlayer(), "eidtracker.commands.eid.set", displayValue), true);

        return Command.SINGLE_SUCCESS;
    }

    private static int increment(CommandSourceStack source, int value) {
        AtomicInteger counter = EntityAccessor.eidtracker$getEntityCounter();
        counter.set(counter.get() + value);

        MutableComponent displayValue = Component.literal(String.valueOf(value)).withStyle(ChatFormatting.YELLOW);
        MutableComponent displayId = Component.literal(String.valueOf(counter.get())).withStyle(ChatFormatting.YELLOW);
        source.sendSuccess(() -> Translation.tr(source.getPlayer(), "eidtracker.commands.eid.increment", displayValue, displayId), true);

        return Command.SINGLE_SUCCESS;
    }

    private static int decrement(CommandSourceStack source, int value) {
        AtomicInteger counter = EntityAccessor.eidtracker$getEntityCounter();
        counter.set(counter.get() - value);

        MutableComponent displayValue = Component.literal(String.valueOf(value)).withStyle(ChatFormatting.YELLOW);
        MutableComponent displayId = Component.literal(String.valueOf(counter.get())).withStyle(ChatFormatting.YELLOW);
        source.sendSuccess(() -> Translation.tr(source.getPlayer(), "eidtracker.commands.eid.decrement", displayValue, displayId), true);

        return Command.SINGLE_SUCCESS;
    }

    private static int beginTrack(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();

        if (TrackerManager.isTracking(player)) {
            source.sendFailure(Translation.tr(player, "eidtracker.commands.eid.track.start.fail"));
            return 0;
        }
        TrackerManager.addTracker(player);

        source.sendSuccess(() -> Translation.tr(player, "eidtracker.commands.eid.track.start", Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true)), false);

        return Command.SINGLE_SUCCESS;
    }

    private static int endTrack(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int tickCount = source.getServer().getTickCount();

        if (!TrackerManager.isTracking(player)) {
            source.sendFailure(Translation.tr(player, "eidtracker.commands.eid.track.stop.fail"));
            return 0;
        }
        TrackerManager.removeTracker(player, tickCount);

        source.sendSuccess(() -> Translation.tr(player, "eidtracker.commands.eid.track.stop", Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true)), false);

        return Command.SINGLE_SUCCESS;
    }

    private static int track(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        int tickCount = source.getServer().getTickCount();

        if (!TrackerManager.isTracking(player)) return beginTrack(source);
        TrackerManager.sendRate(player, tickCount);

        return Command.SINGLE_SUCCESS;
    }

    private static int entity(CommandSourceStack source, Entity entity) {
        Component displayName = entity.getDisplayName();
        Component displayId = Component.literal(String.valueOf(entity.getId())).withStyle(ChatFormatting.YELLOW);
        source.sendSuccess(() -> Translation.tr(source.getPlayer(), "eidtracker.commands.eid.entity", displayName, displayId), false);

        return Command.SINGLE_SUCCESS;
    }

    private static int subscribe(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        UUID uuid = player.getUUID();

        if (!ServerNetworkingHandler.hasClientMod(uuid)) {
            source.sendFailure(Translation.tr(player, "eidtracker.commands.eid.subscribe.uninstalled"));
            return 0;
        }

        if (subscribers.contains(uuid)) {
            subscribers.remove(uuid);
            ServerPlayNetworking.send(player, new SubscribePayload(false));
        } else {
            subscribers.add(uuid);
            ServerPlayNetworking.send(player, new SubscribePayload(true));
            ServerPlayNetworking.send(player, new CounterPayload(EntityAccessor.eidtracker$getEntityCounter().get()));
        }

        boolean subscribed = subscribers.contains(uuid);
        source.sendSuccess(() -> Translation.tr(player, "eidtracker.commands.eid.subscribe" + (subscribed ? ".true" : ".false"), Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true), player.getDisplayName()), true);

        return Command.SINGLE_SUCCESS;
    }

    //? if <=26.1.2 {
    private static int fix(CommandSourceStack source, boolean value) {
        singleplayerEntityIdFix = value;
        source.sendSuccess(() -> Translation.tr(source.getPlayer(), "eidtracker.commands.eid.fix" + (value ? ".true" : ".false")), true);
        return Command.SINGLE_SUCCESS;
    }
    //?}
}
