package com.extranightvision;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;

import java.util.List;

/** /friend add <name>, /friend remove <name>, /friend list. */
public final class FriendCommands {
    private FriendCommands() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("friend")
                .then(ClientCommandManager.literal("add")
                    .then(ClientCommandManager.argument("playername", StringArgumentType.word())
                        .executes(ctx -> {
                            Friends.add(StringArgumentType.getString(ctx, "playername"));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("remove")
                    .then(ClientCommandManager.argument("playername", StringArgumentType.word())
                        .executes(ctx -> {
                            Friends.remove(StringArgumentType.getString(ctx, "playername"));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("list")
                    .executes(ctx -> {
                        List<String> names = Friends.list();
                        String message = names.isEmpty()
                                ? "Friends: (none)"
                                : "Friends (" + names.size() + "): " + String.join(", ", names);
                        ctx.getSource().sendFeedback(Component.literal(message));
                        return 1;
                    }))));
    }
}
