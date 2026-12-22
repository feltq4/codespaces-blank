package com.extranightvision;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Friends {
    public static final int MAX_GROUPS = 5, MAX_FRIENDS = 10;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final List<Group> GROUPS = new ArrayList<>();
    private static int activeGroup;
    private static boolean loaded;

    public static final class Group {
        public String name;
        public List<String> names = new ArrayList<>();
        public Group() {}
        Group(String name) { this.name = name; }
    }
    private static final class Data {
        List<Group> groups = new ArrayList<>();
        int activeGroup;
    }
    private Friends() {}

    private static synchronized void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        Path path = FabricLoader.getInstance().getConfigDir().resolve("extranightvision-friends.json");
        if (Files.exists(path)) {
            try {
                Data data = GSON.fromJson(Files.readString(path), Data.class);
                if (data != null && data.groups != null) {
                    for (Group group : data.groups) {
                        if (group == null || group.name == null || GROUPS.size() >= MAX_GROUPS) continue;
                        Group clean = new Group(cleanName(group.name));
                        if (group.names != null) for (String name : group.names) {
                            if (name != null && !name.isBlank() && clean.names.size() < MAX_FRIENDS
                                    && !contains(clean.names, name.trim())) clean.names.add(name.trim());
                        }
                        GROUPS.add(clean);
                    }
                    activeGroup = data.activeGroup;
                }
            } catch (Exception e) {
                System.err.println("[ExtraNightVision] Could not load friend groups: " + e);
            }
        }
        if (GROUPS.isEmpty()) GROUPS.add(new Group("Default"));
        activeGroup = Math.max(0, Math.min(activeGroup, GROUPS.size() - 1));
    }
    private static String cleanName(String name) {
        String value = name == null ? "" : name.trim().replaceAll("[\\r\\n\\t]", "");
        return value.length() > 20 ? value.substring(0, 20) : value;
    }
    private static boolean contains(List<String> names, String target) {
        return names.stream().anyMatch(n -> n.equalsIgnoreCase(target));
    }
    private static void save() {
        try {
            Data data = new Data();
            data.groups = new ArrayList<>(GROUPS);
            data.activeGroup = activeGroup;
            Path path = FabricLoader.getInstance().getConfigDir().resolve("extranightvision-friends.json");
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(data));
        } catch (IOException e) {
            System.err.println("[ExtraNightVision] Could not save friend groups: " + e);
        }
    }
    public static synchronized List<String> onlinePlayers() {
        Minecraft client = Minecraft.getInstance();
        if (client.getConnection() == null) return List.of();
        List<String> names = new ArrayList<>();
        for (PlayerInfo info : client.getConnection().getOnlinePlayers())
            if (info.getProfile() != null) names.add(info.getProfile().getName());
        names.sort(String.CASE_INSENSITIVE_ORDER);
        return names;
    }
    public static synchronized boolean isFriend(String name) {
        ensureLoaded();
        return name != null && contains(active().names, name);
    }
    public static synchronized boolean add(String name) {
        ensureLoaded();
        String clean = name == null ? "" : name.trim();
        if (clean.isBlank() || contains(active().names, clean) || active().names.size() >= MAX_FRIENDS) return false;
        active().names.add(clean);
        active().names.sort(String.CASE_INSENSITIVE_ORDER);
        save();
        return true;
    }
    public static synchronized boolean remove(String name) {
        ensureLoaded();
        if (name == null) return false;
        boolean removed = active().names.removeIf(n -> n.equalsIgnoreCase(name.trim()));
        if (removed) save();
        return removed;
    }
    public static synchronized List<String> list() {
        ensureLoaded();
        return new ArrayList<>(active().names);
    }
    public static synchronized List<String> groupNames() {
        ensureLoaded();
        List<String> result = new ArrayList<>();
        for (Group group : GROUPS) result.add(group.name);
        return result;
    }
    public static synchronized int activeGroupIndex() { ensureLoaded(); return activeGroup; }
    public static synchronized String activeGroupName() { ensureLoaded(); return active().name; }
    private static Group active() { return GROUPS.get(activeGroup); }
    public static synchronized boolean createGroup(String name) {
        ensureLoaded();
        String clean = cleanName(name);
        if (clean.isBlank() || GROUPS.size() >= MAX_GROUPS) return false;
        for (Group group : GROUPS) if (group.name.equalsIgnoreCase(clean)) return false;
        GROUPS.add(new Group(clean));
        activeGroup = GROUPS.size() - 1;
        save();
        return true;
    }
    public static synchronized boolean renameActiveGroup(String name) {
        ensureLoaded();
        String clean = cleanName(name);
        if (clean.isBlank()) return false;
        for (int i = 0; i < GROUPS.size(); i++)
            if (i != activeGroup && GROUPS.get(i).name.equalsIgnoreCase(clean)) return false;
        active().name = clean;
        save();
        return true;
    }
    public static synchronized void switchGroup(int index) {
        ensureLoaded();
        if (index >= 0 && index < GROUPS.size()) { activeGroup = index; save(); }
    }
    public static synchronized boolean deleteActiveGroup() {
        ensureLoaded();
        if (GROUPS.size() <= 1) return false;
        GROUPS.remove(activeGroup);
        activeGroup = Math.max(0, activeGroup - 1);
        save();
        return true;
    }
}