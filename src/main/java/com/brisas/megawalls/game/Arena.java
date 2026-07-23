package com.brisas.megawalls.game;

import com.brisas.megawalls.MegaWalls;
import com.brisas.megawalls.util.Cuboid;
import com.brisas.megawalls.util.LocationUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.EnumMap;
import java.util.Map;

/**
 * Le e guarda toda a configuracao da arena a partir do config.yml.
 * Tambem salva de volta quando o admin usa os comandos de setup.
 */
public class Arena {

    private final MegaWalls plugin;

    private Location lobby;
    private final Map<Team, Location> spawns = new EnumMap<>(Team.class);
    private final Map<Team, Location> withers = new EnumMap<>(Team.class);
    private final Map<Team, Cuboid> walls = new EnumMap<>(Team.class);

    private int minJogadores = 2;
    private int countdownSegundos = 20;
    private int tempoPreparacao = 180;
    private int vidaWither = 300;
    private Material materialWall = Material.STONE;

    public Arena(MegaWalls plugin) {
        this.plugin = plugin;
        recarregar();
    }

    public void recarregar() {
        FileConfiguration c = plugin.getConfig();
        this.minJogadores = c.getInt("min-jogadores", 2);
        this.countdownSegundos = c.getInt("countdown-segundos", 20);
        this.tempoPreparacao = c.getInt("tempo-preparacao", 180);
        this.vidaWither = c.getInt("vida-wither", 300);

        Material m = Material.matchMaterial(c.getString("material-wall", "STONE"));
        this.materialWall = (m != null) ? m : Material.STONE;

        this.lobby = LocationUtil.fromString(c.getString("lobby"));

        spawns.clear();
        withers.clear();
        walls.clear();
        for (Team t : Team.values()) {
            String base = "times." + t.chave() + ".";
            spawns.put(t, LocationUtil.fromString(c.getString(base + "spawn")));
            withers.put(t, LocationUtil.fromString(c.getString(base + "wither")));
            walls.put(t, Cuboid.deserialize(c.getString(base + "wall")));
        }
    }

    // ---- Setters que tambem salvam no config ----

    public void setLobby(Location loc) {
        this.lobby = loc;
        plugin.getConfig().set("lobby", LocationUtil.toString(loc));
        plugin.saveConfig();
    }

    public void setSpawn(Team t, Location loc) {
        spawns.put(t, loc);
        plugin.getConfig().set("times." + t.chave() + ".spawn", LocationUtil.toString(loc));
        plugin.saveConfig();
    }

    public void setWither(Team t, Location loc) {
        withers.put(t, loc);
        plugin.getConfig().set("times." + t.chave() + ".wither", LocationUtil.toString(loc));
        plugin.saveConfig();
    }

    public void setWall(Team t, Cuboid cuboid) {
        walls.put(t, cuboid);
        plugin.getConfig().set("times." + t.chave() + ".wall", cuboid == null ? null : cuboid.serialize());
        plugin.saveConfig();
    }

    // ---- Getters ----

    public Location getLobby() { return lobby; }
    public Location getSpawn(Team t) { return spawns.get(t); }
    public Location getWither(Team t) { return withers.get(t); }
    public Cuboid getWall(Team t) { return walls.get(t); }

    public int getMinJogadores() { return minJogadores; }
    public int getCountdownSegundos() { return countdownSegundos; }
    public int getTempoPreparacao() { return tempoPreparacao; }
    public int getVidaWither() { return vidaWither; }
    public Material getMaterialWall() { return materialWall; }

    /**
     * Confere se a arena tem o minimo configurado para rodar.
     * Retorna null se estiver tudo certo, ou uma mensagem do que falta.
     */
    public String oQueFalta() {
        if (lobby == null) return "o lobby (use /mw setlobby)";
        for (Team t : Team.values()) {
            if (spawns.get(t) == null) return "o spawn do time " + t.getNome() + " (/mw setspawn " + t.chave() + ")";
            if (withers.get(t) == null) return "o wither do time " + t.getNome() + " (/mw setwither " + t.chave() + ")";
        }
        return null;
    }
}
