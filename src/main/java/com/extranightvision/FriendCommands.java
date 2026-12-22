package com.extranightvision;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Commands operate on the friend group selected in the GUI. */
public final class FriendCommands {
    private FriendCommands() {}
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("friend")
                .then(ClientCommands.literal("add")
                    .then(ClientCommands.argument("playername", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Friends.onlinePlayers(), builder))
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "playername");
                            boolean added = Friends.add(name);
                            ctx.getSource().sendFeedback(Component.literal(added
                                ? "Added " + name + " to " + Friends.activeGroupName() + "."
                                : "Could not add player (already listed or group full)."));
                            return 1;
                        })))
                .then(ClientCommands.literal("remove")
                    .then(ClientCommands.argument("playername", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Friends.list(), builder))
                        .executes(ctx -> {
                            String name = StringArgumentType.getString(ctx, "playername");
                            boolean removed = Friends.remove(name);
                            ctx.getSource().sendFeedback(Component.literal(removed
                                ? "Removed " + name + " from " + Friends.activeGroupName() + "."
                                : "That player is not in the active group."));
                            return 1;
                        })))
                .then(ClientCommands.literal("list").executes(ctx -> {
                    List<String> names = Friends.list();
                    String message = names.isEmpty()
                        ? Friends.activeGroupName() + ": (none)"
                        : Friends.activeGroupName() + " (" + names.size() + "/10): " + String.join(", ", names);
                    ctx.getSource().sendFeedback(Component.literal(message));
                    return 1;
                }))));
    }
}