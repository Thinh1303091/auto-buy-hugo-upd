package me.thinh.pawlyautobuy;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class AutoBuyConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pawly-autobuy.json");

    public boolean enabled = false;
    /** Maximum total spend for one complete material-buying run. */
    public long totalBudget = 100_000;
    /** Skip this requested material after every Market page has been checked. */
    public boolean skipWhenNotFound = true;
    public boolean autoConfirm = true;
    /** Slot index of HugoSMP green confirm button in the confirmation ScreenHandler. */
    public int confirmSlot = 6;
    /** Required title fragment to avoid clicking unrelated GUIs. */
    public String confirmTitle = "BESTÄTIGEN";
    /** Delay in client ticks after opening the confirmation screen. */
    public int confirmDelayTicks = 2;
    public boolean autoNextPage = true;

    public static AutoBuyConfig load() {
        try {
            if (Files.exists(FILE)) return GSON.fromJson(Files.readString(FILE), AutoBuyConfig.class);
        } catch (Exception e) {
            System.err.println("[PawlyAutoBuy] Could not read config: " + e.getMessage());
        }
        return new AutoBuyConfig();
    }

    public void saveIfMissing() {
        if (!Files.exists(FILE)) save();
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[PawlyAutoBuy] Could not save config: " + e.getMessage());
        }
    }
}
