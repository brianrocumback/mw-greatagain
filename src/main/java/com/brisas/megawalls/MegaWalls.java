package com.brisas.megawalls;

import com.brisas.megawalls.commands.MegaWallsCommand;
import com.brisas.megawalls.game.Arena;
import com.brisas.megawalls.game.GameManager;
import com.brisas.megawalls.kits.KitManager;
import com.brisas.megawalls.listeners.KitGuiListener;
import com.brisas.megawalls.listeners.PlayerListener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Plugin Mega Walls - ponto de entrada.
 */
public class MegaWalls extends JavaPlugin {

    private Arena arena;
    private KitManager kitManager;
    private GameManager gameManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.arena = new Arena(this);
        this.kitManager = new KitManager();
        this.gameManager = new GameManager(this, arena);

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new KitGuiListener(this), this);

        MegaWallsCommand cmd = new MegaWallsCommand(this);
        if (getCommand("mw") != null) {
            getCommand("mw").setExecutor(cmd);
        }

        getLogger().info("MegaWalls ativado! Configure a arena com /mw e veja /mw status.");
    }

    @Override
    public void onDisable() {
        if (gameManager != null) {
            gameManager.resetar();
        }
        getLogger().info("MegaWalls desativado.");
    }

    public Arena getArena() { return arena; }
    public KitManager getKitManager() { return kitManager; }
    public GameManager getGameManager() { return gameManager; }
}
