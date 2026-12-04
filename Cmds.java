package com.donutgambler;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

/** /gl  (client-side only, never sent to the server). */
public final class Cmds {
    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) ->
                dispatcher.register(ClientCommands.literal("gl")
                        .executes(ctx -> { stats(ctx.getSource()); return Command.SINGLE_SUCCESS; })
                        .then(ClientCommands.literal("hud").executes(ctx -> {
                            Cfg.INSTANCE.hud = !Cfg.INSTANCE.hud;
                            Cfg.INSTANCE.save();
                            say(ctx.getSource(), "HUD " + (Cfg.INSTANCE.hud ? "on" : "off"));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommands.literal("aura").executes(ctx -> {
                            Cfg.INSTANCE.aura = !Cfg.INSTANCE.aura;
                            Cfg.INSTANCE.save();
                            say(ctx.getSource(), "Aura " + (Cfg.INSTANCE.aura ? "on" : "off"));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommands.literal("sky").executes(ctx -> {
                            int cur = -2;
                            for (int i = 0; i < Hud.SKY_PRESETS.length; i++) {
                                if (Hud.SKY_PRESETS[i] == Cfg.INSTANCE.skyTint) cur = i;
                            }
                            Cfg.INSTANCE.skyTint = Hud.SKY_PRESETS[(cur + 1) % Hud.SKY_PRESETS.length];
                            Cfg.INSTANCE.save();
                            say(ctx.getSource(), Cfg.INSTANCE.skyTint < 0
                                    ? "Sky tint off"
                                    : String.format("Sky tint #%06X", Cfg.INSTANCE.skyTint));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommands.literal("reset").executes(ctx -> {
                            Cfg.INSTANCE.sessionNet = 0;
                            say(ctx.getSource(), "Session reset (all-time kept).");
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommands.literal("resetall").executes(ctx -> {
                            Cfg c = Cfg.INSTANCE;
                            c.sessionNet = 0; c.totalNet = 0;
                            c.wins = c.losses = c.pushes = 0;
                            c.biggestWin = c.biggestLoss = 0;
                            c.history.clear();
                            c.save();
                            say(ctx.getSource(), "All stats wiped.");
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommands.literal("last").executes(ctx -> {
                            say(ctx.getSource(), "Last server messages (copy the win/loss wording into the config regexes):");
                            for (String s : Tracker.RECENT) say(ctx.getSource(), "- " + s);
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(ClientCommands.literal("reload").executes(ctx -> {
                            Cfg.INSTANCE = Cfg.load();
                            Tracker.recompile();
                            say(ctx.getSource(), "Config reloaded (session reset to 0).");
                            return Command.SINGLE_SUCCESS;
                        }))));
    }

    private static void stats(FabricClientCommandSource src) {
        Cfg c = Cfg.INSTANCE;
        say(src, "Session " + Tracker.fmt(c.sessionNet) + " | All-time " + Tracker.fmt(c.totalNet));
        say(src, "W/L/P " + c.wins + "/" + c.losses + "/" + c.pushes);
        say(src, "Commands: hud, aura, sky, reset, resetall, last, reload");
    }

    private static void say(FabricClientCommandSource src, String s) {
        src.sendFeedback(Component.literal("[Gambler] " + s));
    }
}
