package com.example.mystretch;

import com.google.gson.Gson;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MyStretch implements ClientModInitializer {
    /** Saved to config/mystretch.json */
    public static class Config {
        public boolean enabled = false;
        public int width = 1440;
        public int height = 1080;
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mystretch.json");
    public static Config config = new Config();

    @Override
    public void onInitializeClient() {
        try {
            if (Files.exists(FILE)) {
                Config loaded = new Gson().fromJson(Files.readString(FILE), Config.class);
                if (loaded != null) config = loaded;
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[mystretch] Using default settings: " + e);
        }

        // adds the button to the top left of Minecraft's Options screen
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof OptionsScreen) {
                Screens.getWidgets(screen).add(Button.builder(Component.literal("Extra Options"),
                        b -> client.gui.setScreen(new StretchScreen(screen))).bounds(5, 5, 90, 20).build());
            }
        });
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(config));
        } catch (IOException e) {
            System.err.println("[mystretch] Could not save settings: " + e);
        }
    }
}
