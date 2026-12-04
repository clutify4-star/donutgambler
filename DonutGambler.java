package com.donutgambler;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public class DonutGambler implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Tracker.recompile();
        ClientReceiveMessageEvents.GAME.register(Tracker::onGameMessage);
        Hud.init();
        Aura.init();
        Cmds.init();
    }
}
