package com.extranightvision.gui;

import com.extranightvision.Friends;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FriendGroupsScreen extends Screen {
    private final Screen parent;
    private EditBox nameBox;
    public FriendGroupsScreen(Screen parent) {
        super(Component.literal("Friend groups"));
        this.parent = parent;
    }
    @Override
    protected void init() {
        int left = width / 2 - 132;
        int y = 12;
        Button title = Button.builder(Component.literal(
            "Friend groups (" + Friends.groupNames().size() + "/5)"), b -> {})
            .bounds(left, y, 264, 22).build();
        title.active = false;
        addRenderableWidget(title);
        y += 28;

        for (int i = 0; i < Friends.groupNames().size(); i++) {
            final int index = i;
            String prefix = i == Friends.activeGroupIndex() ? "✓ " : "";
            addRenderableWidget(Button.builder(Component.literal(prefix + Friends.groupNames().get(i)), b -> {
                Friends.switchGroup(index);
                Minecraft.getInstance().gui.setScreen(new FriendGroupsScreen(parent));
            }).bounds(left, y, 264, 21).build());
            y += 24;
        }

        nameBox = new EditBox(font, left, y, 264, 20, Component.literal("Group name"));
        nameBox.setHint(Component.literal("New name (up to 20 characters)"));
        nameBox.setMaxLength(20);
        addRenderableWidget(nameBox);
        y += 25;

        addRenderableWidget(Button.builder(Component.literal("Create group"), b -> {
            if (Friends.createGroup(nameBox.getValue()))
                Minecraft.getInstance().gui.setScreen(new FriendGroupsScreen(parent));
        }).bounds(left, y, 264, 22).build());
        y += 26;

        addRenderableWidget(Button.builder(Component.literal("Rename active"), b -> {
            if (Friends.renameActiveGroup(nameBox.getValue()))
                Minecraft.getInstance().gui.setScreen(new FriendGroupsScreen(parent));
        }).bounds(left, y, 264, 22).build());
        y += 26;

        addRenderableWidget(Button.builder(Component.literal("Delete active group"), b -> {
            if (Friends.deleteActiveGroup())
                Minecraft.getInstance().gui.setScreen(new FriendGroupsScreen(parent));
        }).bounds(left, y, 264, 22).build());
        y += 26;

        addRenderableWidget(Button.builder(Component.literal("Manage active friends"), b ->
            Minecraft.getInstance().gui.setScreen(new FriendsScreen(this)))
            .bounds(left, y, 264, 22).build());
        y += 26;

        addRenderableWidget(Button.builder(Component.literal("Back"), b ->
            Minecraft.getInstance().gui.setScreen(parent))
            .bounds(left, Math.min(height - 28, y), 264, 22).build());
    }
}