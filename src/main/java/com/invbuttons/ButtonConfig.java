package com.invbuttons;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** config/invbuttons.json me save hota hai. x/y inventory panel ke top-left se relative hain. */
public class ButtonConfig {

    public static class Entry {
        public String name = "Button";
        public String command = "spawn";      // bina "/" ke bhi chalega
        public String item = "minecraft:paper";
        public int x, y;
        public int size = 18;
        public int style = 0;                // ButtonStyle index
        public boolean enabled = true;       // GUI se per-button ON/OFF

        public Entry() {}

        public Entry(String name, String command, String item, int x, int y) {
            this.name = name; this.command = command; this.item = item; this.x = x; this.y = y;
        }
    }

    public boolean enabled = true;
    public boolean showInContainers = false; // chest/furnace etc. me bhi dikhao
    public List<Entry> buttons = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("invbuttons.json");
    private static ButtonConfig instance;

    public static ButtonConfig get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                instance = GSON.fromJson(Files.readString(FILE), ButtonConfig.class);
            }
        } catch (Exception e) {
            InvButtonsMod.LOGGER.error("Config load fail, default use ho raha hai", e);
        }
        if (instance == null || instance.buttons == null) {
            instance = defaults();
            save();
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(get()));
        } catch (IOException e) {
            InvButtonsMod.LOGGER.error("Config save fail", e);
        }
    }

    public static void reset() {
        instance = defaults();
        save();
    }

    /**
     * Normal SMP (Essentials-style) commands. Server alag ho to /ib se edit kar lo ya /ib reset.
     * Inventory panel 176x166 hai: upar ek row (y=-20), neeche ek row (y=168).
     */
    private static ButtonConfig defaults() {
        ButtonConfig c = new ButtonConfig();
        String[][] top = {
                {"Spawn", "spawn", "minecraft:compass"},
                {"Home", "home", "minecraft:red_bed"},
                {"Back", "back", "minecraft:ender_pearl"},
                {"Random TP", "rtp", "minecraft:filled_map"},
                {"Warps", "warp", "minecraft:lodestone"},
                {"TPA Accept", "tpaccept", "minecraft:lime_dye"},
                {"TPA Deny", "tpdeny", "minecraft:red_dye"},
        };
        String[][] bottom = {
                {"Set Home", "sethome", "minecraft:name_tag"},
                {"Kit", "kit", "minecraft:chest"},
                {"Shop", "shop", "minecraft:emerald"},
                {"Sell", "sell", "minecraft:gold_ingot"},
        };
        for (int i = 0; i < top.length; i++)
            c.buttons.add(new Entry(top[i][0], top[i][1], top[i][2], 3 + i * 22, -20));
        for (int i = 0; i < bottom.length; i++)
            c.buttons.add(new Entry(bottom[i][0], bottom[i][1], bottom[i][2], 3 + i * 22, 168));
        return c;
    }
}
