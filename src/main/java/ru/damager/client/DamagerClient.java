package ru.damager.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import ru.damager.DamagerMod;

public class DamagerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(DamagerMod.DAMAGER_SCREEN_HANDLER, DamagerScreen::new);
    }
}
