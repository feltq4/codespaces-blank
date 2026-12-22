package com.extranightvision.gui;

import com.extranightvision.Friends;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FriendsScreen extends Screen {
    private final Screen parent;
    private EditBox nameBox;
    public FriendsScreen(Screen parent) {
        super(Component.literal("Friends"));
        this.parent = parent;
    }
    @Override
    protected void init() {
        int left = width / 2 - 132;
        int y = 12;
        Button heading = Button.builder(Component.literal(
            Friends.activeGroupName() + " — " + Friends.list().size() + "/10"), b -> {})
            .bounds(left, y, 264, 22).build();
        heading.active = false;
        addRenderableWidget(heading);
        y += 28;

        nameBox = new EditBox(font, left, y, 264, 20, Component.literal("Player name"));
        nameBox.setHint(Component.literal("Enter an exact player name"));
        nameBox.setMaxLength(16);
        addRenderableWidget(nameBox);
        y += 25;

        addRenderableWidget(Button.builder(Component.literal("Add player"), b -> {
            if (Friends.add(nameBox.getValue()))
                Minecraft.getInstance().gui.setScreen(new FriendsScreen(parent));
        }).bounds(left, y, 264, 22).build());
        y += 30;

        for (String player : Friends.list()) {
            final String playerName = player;
            Button name = Button.builder(Component.literal(playerName), b -> {})
                .bounds(left, y, 205, 21).build();
            name.active = false;
            addRenderableWidget(name);
            addRenderableWidget(Button.builder(Component.literal("Remove"), b -> {
                Friends.remove(playerName);
                Minecraft.getInstance().gui.setScreen(new FriendsScreen(parent));
            }).bounds(left + 211, y, 53, 21).build());
            y += 24;
        }

        addRenderableWidget(Button.builder(Component.literal("Back"), b ->
            Minecraft.getInstance().gui.setScreen(parent))
            .bounds(left, Math.min(height - 28, y + 4), 264, 22).build());
    }
}