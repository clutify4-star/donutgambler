package com.donutgambler;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saved to .minecraft/config/donutgambler.json. Edit the regexes there if the server's messages differ. */
public class Cfg {
    public static class Entry {
        public String result; // WIN / LOSS / PUSH
        public long amount;
        public long time;
    }

    // Group 1 must capture the amount, e.g. "1.5k", "250,000", "2M".
    // THESE ARE GUESSES: copy a real win/loss message from your chat and adjust.
    public String winRegex  = "(?i)you won \\$?([\\d.,]+[kmb]?)";
    public String lossRegex = "(?i)you lost \\$?([\\d.,]+[kmb]?)";
    public String pushRegex = "(?i)\\bpush\\b|\\btie\\b|\\bdraw\\b";

    public boolean hud = true;
    public boolean aura = true;
    public int skyTint = 0x7B2CFF; // -1 = off
    public int hudX = 6, hudY = 6;

    public long totalNet, sessionNet, biggestWin, biggestLoss;
    public int wins, losses, pushes;
    public List<Entry> history = new ArrayList<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("donutgambler.json"); }

    public static Cfg INSTANCE = load();

    public static Cfg load() {
        try {
            if (Files.exists(path())) {
                Cfg c = GSON.fromJson(Files.readString(path()), Cfg.class);
                if (c != null) { c.sessionNet = 0; return c; }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return new Cfg();
    }

    public void save() {
        try { Files.writeString(path(), GSON.toJson(this)); } catch (Exception e) { e.printStackTrace(); }
    }
}
