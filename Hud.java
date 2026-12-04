package com.donutgambler;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/** Stats panel plus a "sky glow" colour wash drawn over the screen. */
public final class Hud {
    private static final Identifier SKY_ID = Identifier.fromNamespaceAndPath("donutgambler", "sky");
    private static final Identifier PANEL_ID = Identifier.fromNamespaceAndPath("donutgambler", "panel");

    /** Presets cycled by /gl sky. -1 = off. */
    public static final int[] SKY_PRESETS = {0x7B2CFF, 0x00E5FF, 0xFF3EA5, 0xFFC107, 0x00E676, -1};

    public static void init() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, SKY_ID, Hud::sky);
        HudElementRegistry.attachElementAfter(VanillaHudElements.CHAT, PANEL_ID, Hud::panel);
    }

    private static void sky(GuiGraphicsExtractor g, DeltaTracker dt) {
        int rgb = Cfg.INSTANCE.skyTint;
        if (rgb < 0) return;
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        rgb &= 0xFFFFFF;
        // Strong at the top, fading out by 45% of the screen height, like a glowing sky.
        g.fillGradient(0, 0, w, (int) (h * 0.45), (0x66 << 24) | rgb, rgb);
        // Very light wash over everything.
        g.fill(0, 0, w, h, (0x12 << 24) | rgb);
    }

    private static void panel(GuiGraphicsExtractor g, DeltaTracker dt) {
        Cfg c = Cfg.INSTANCE;
        if (!c.hud) return;
        Minecraft mc = Minecraft.getInstance();

        int games = c.wins + c.losses + c.pushes;
        int rate = (c.wins + c.losses) == 0 ? 0 : Math.round(100f * c.wins / (c.wins + c.losses));

        String[] lines = {
                "Donut Gambler",
                "Session: " + Tracker.fmt(c.sessionNet),
                "All-time: " + Tracker.fmt(c.totalNet),
                "W/L/P: " + c.wins + "/" + c.losses + "/" + c.pushes + "  (" + rate + "%)",
                "Best: " + Tracker.fmt(c.biggestWin) + "  Worst: -" + Tracker.fmt(c.biggestLoss).replace("+", "")
        };
        int[] colors = {
                0xFFFFD54A,
                c.sessionNet >= 0 ? 0xFF55FF55 : 0xFFFF5555,
                c.totalNet >= 0 ? 0xFF55FF55 : 0xFFFF5555,
                0xFFFFFFFF,
                0xFFBBBBBB
        };

        int width = 0;
        for (String s : lines) width = Math.max(width, mc.font.width(s));
        int x = c.hudX, y = c.hudY, pad = 4, lh = 10;

        g.fill(x - pad, y - pad, x + width + pad, y + lines.length * lh + pad - 2, 0x90000000);
        // thin accent bar in the sky colour (or gold if sky is off)
        int accent = c.skyTint >= 0 ? (0xFF000000 | c.skyTint) : 0xFFFFD54A;
        g.fill(x - pad, y - pad, x - pad + 2, y + lines.length * lh + pad - 2, accent);

        for (int i = 0; i < lines.length; i++) {
            g.text(mc.font, lines[i], x, y + i * lh, colors[i], true);
        }
    }
}
