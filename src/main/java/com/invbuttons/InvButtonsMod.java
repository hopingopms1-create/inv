package com.invbuttons;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InvButtonsMod implements ClientModInitializer {

    public static final Logger LOGGER = LoggerFactory.getLogger("invbuttons");

    /** /invbuttons edit se toggle hota hai. */
    public static boolean editMode = false;

    private static boolean openGuiNextTick = false;

    /** Chat band hone ke baad GUI khulni chahiye, isliye next tick pe kholte hain. */
    public static void openGui() {
        openGuiNextTick = true;
    }

    @Override
    public void onInitializeClient() {
        ButtonConfig.load();
        InvButtonsCommand.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openGuiNextTick) {
                openGuiNextTick = false;
                client.setScreen(new InvButtonsScreen());
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            ButtonConfig cfg = ButtonConfig.get();
            if (!cfg.enabled) return;
            if (!(screen instanceof HandledScreen<?> hs)) return;
            if (!(screen instanceof InventoryScreen) && !cfg.showInContainers) return;

            for (ButtonConfig.Entry e : cfg.buttons) {
                if (!e.enabled) continue;
                Screens.getButtons(screen).add(new InvButtonWidget(hs, e));
            }
        });
    }

    public static void press(ButtonConfig.Entry e) {
        if (editMode) return; // edit mode me click se command nahi chalega
        var player = MinecraftClient.getInstance().player;
        if (player == null) return;
        String cmd = e.command.startsWith("/") ? e.command.substring(1) : e.command;
        player.networkHandler.sendChatCommand(cmd);
    }
}
