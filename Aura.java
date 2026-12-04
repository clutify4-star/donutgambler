package com.donutgambler;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;

/** Client-side particle aura. Only you see it; nothing is sent to the server. */
public final class Aura {
    /** Set by Tracker on a win: how many burst particles are still to spawn. */
    public static int burst;

    private static double angle;
    private static int tick;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(Aura::onTick);
    }

    private static void onTick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel lvl = mc.level;
        if (p == null || lvl == null || mc.isPaused()) return;

        tick++;
        Cfg c = Cfg.INSTANCE;

        if (c.aura) {
            // White sparkle while you're up on the session, blue soul fire while you're down.
            SimpleParticleType type = c.sessionNet >= 0 ? ParticleTypes.END_ROD : ParticleTypes.SOUL_FIRE_FLAME;
            angle += 0.35;
            double rise = (tick % 40) / 40.0 * p.getBbHeight();
            for (int i = 0; i < 2; i++) {
                double a = angle + i * Math.PI;
                lvl.addParticle(type,
                        p.getX() + Math.cos(a) * 0.8,
                        p.getY() + rise,
                        p.getZ() + Math.sin(a) * 0.8,
                        0, 0.01, 0);
            }
        }

        if (burst > 0) {
            for (int i = 0; i < 3 && burst > 0; i++, burst--) {
                double a = Math.random() * Math.PI * 2;
                lvl.addParticle(ParticleTypes.TOTEM_OF_UNDYING,
                        p.getX(), p.getY() + 1.0, p.getZ(),
                        Math.cos(a) * 0.25, 0.2 + Math.random() * 0.2, Math.sin(a) * 0.25);
            }
        }
    }
}
