/*
 * The Backrooms - a Minecraft mod about the endless yellow rooms.
 * Copyright (C) 2026 The Backrooms contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3 of the License.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.thebackrooms.world;

import com.thebackrooms.TheBackrooms;
import com.thebackrooms.common.block.ModBlocks;
import com.thebackrooms.world.LevelDef;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

/** /backrooms — level hopping and sanity poking, for testing and for server admins. */
public final class BackroomsCommands {
    private BackroomsCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("backrooms")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("list")
                                .executes(context -> list(context.getSource())))
                        .then(Commands.literal("anchor")
                                .executes(context -> {
                                    if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
                                        context.getSource().sendFailure(Component.literal("Run this as a player."));
                                        return 0;
                                    }
                                    boolean anchored = NoclipEvent.toggleAnchor(player);
                                    context.getSource().sendSuccess(() -> Component.translatable(
                                            anchored ? "message.thebackrooms.anchor_on"
                                                    : "message.thebackrooms.anchor_off"), false);
                                    return 1;
                                }))
                        .then(Commands.literal("closet")
                                .executes(context -> {
                                    if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
                                        context.getSource().sendFailure(Component.literal("Run this as a player."));
                                        return 0;
                                    }
                                    if (!HiddenCloset.buildNear(player)) {
                                        context.getSource().sendFailure(Component.literal(
                                                "No free room nearby, or you are not in a level."));
                                        return 0;
                                    }
                                    context.getSource().sendSuccess(() -> Component.literal(
                                            "The closet is a few rooms away."), false);
                                    return 1;
                                }))
                        .then(Commands.literal("level")
                                .then(Commands.argument("id", ResourceLocationArgument.id())
                                        .executes(context -> {
                                            String path = ResourceLocationArgument.getId(context, "id").getPath();
                                            return jump(context.getSource(), path);
                                        })))
                        .then(Commands.literal("dusk")
                                .then(Commands.literal("start").executes(context -> dusk(context.getSource(), true)))
                                .then(Commands.literal("stop").executes(context -> dusk(context.getSource(), false))))
                        .then(Commands.literal("sanity")
                                .then(Commands.literal("get").executes(context -> {
                                    if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
                                        return 0;
                                    }
                                    int value = com.thebackrooms.common.BackroomsCapabilities.get(player)
                                            .map(com.thebackrooms.common.Sanity::getSanity).orElse(-1);
                                    context.getSource().sendSuccess(() -> Component.literal("sanity=" + value), false);
                                    return 1;
                                }))
                                .then(Commands.literal("set")
                                        .then(Commands.argument("value", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 1000))
                                                .executes(context -> {
                                                    if (!(context.getSource().getEntity() instanceof ServerPlayer player)) {
                                                        return 0;
                                                    }
                                                    int value = com.mojang.brigadier.arguments.IntegerArgumentType
                                                            .getInteger(context, "value");
                                                    com.thebackrooms.common.BackroomsCapabilities.get(player)
                                                            .ifPresent(sanity -> sanity.setSanity(value));
                                                    context.getSource().sendSuccess(() ->
                                                            Component.literal("sanity set to " + value), false);
                                                    return 1;
                                                }))))
        );
    }

    private static int list(CommandSourceStack source) {
        for (LevelDef level : Levels.ALL) {
            source.sendSuccess(() -> Component.literal(String.format("%-10s depth %d  %-10s  %s",
                    level.id(), level.depth(), level.danger(),
                    Component.translatable(level.titleKey()).getString())), false);
        }
        return Levels.ALL.size();
    }

    private static int dusk(CommandSourceStack source, boolean active) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Run this as a player."));
            return 0;
        }
        LevelDef current = Levels.byDimension(player.level()).orElse(null);
        if (current != Levels.LEVEL_37) {
            source.sendFailure(Component.literal("The red dusk only happens on Level 37."));
            return 0;
        }
        PoolroomsEvent.force((net.minecraft.server.level.ServerLevel) player.level(), active);
        source.sendSuccess(() -> Component.literal(active ? "Red dusk started." : "Red dusk stopped."), false);
        return 1;
    }

    private static int jump(CommandSourceStack source, String id) {
        LevelDef target = Levels.byId(id).orElse(null);
        if (target == null) {
            source.sendFailure(Component.literal("Unknown level: " + id));
            return 0;
        }
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            source.sendFailure(Component.literal("Run this as a player."));
            return 0;
        }
        if (!LevelTravel.enter(player, target)) {
            return 0;
        }
        source.sendSuccess(() -> Component.literal("Entered " + target.id()), false);
        return 1;
    }

    static {
        TheBackrooms.LOGGER.debug("Backrooms commands registered");
    }
}
