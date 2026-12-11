package com.autocart.client;

import java.nio.file.Files;
import java.nio.file.Path;

import com.autocart.AutoCartMod;
import com.autocart.ConfigPayload;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

/** Client-Einstellungen (config/autocart.json). Werden beim Ändern an den Server gesendet. */
public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ClientConfig instance = new ClientConfig();

    public boolean enabled = true;
    public boolean refill = false;
    public int refillTicks = 20;
    public int carts = 1;
    public boolean consumeRails = false;
    public int theme = 0;

    private ClientConfig() {}

    public static ClientConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("autocart.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                ClientConfig loaded = GSON.fromJson(Files.readString(f), ClientConfig.class);
                if (loaded != null) instance = loaded;
            }
        } catch (Exception e) {
            AutoCartMod.LOGGER.warn("Konnte autocart.json nicht lesen, nutze Standardwerte", e);
        }
        instance.carts = Math.max(1, Math.min(3, instance.carts));
        instance.refillTicks = Math.max(1, Math.min(400, instance.refillTicks));
        save();
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (Exception e) {
            AutoCartMod.LOGGER.warn("Konnte autocart.json nicht speichern", e);
        }
    }

    public ConfigPayload toPayload() {
        return new ConfigPayload(enabled, refill, refillTicks, carts, consumeRails);
    }

    /** Schickt die Einstellungen an den Server (falls dieser die Mod hat). */
    public static void sync() {
        if (ClientPlayNetworking.canSend(ConfigPayload.TYPE)) {
            ClientPlayNetworking.send(instance.toPayload());
        }
    }
}
