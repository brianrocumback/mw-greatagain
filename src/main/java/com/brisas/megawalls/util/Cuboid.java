package com.brisas.megawalls.util;

import org.bukkit.Location;
import org.bukkit.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Uma regiao retangular (caixa) entre dois cantos. Usada para as "walls".
 */
public class Cuboid {

    private final World world;
    private final int minX, minY, minZ;
    private final int maxX, maxY, maxZ;

    public Cuboid(Location a, Location b) {
        this.world = a.getWorld();
        this.minX = Math.min(a.getBlockX(), b.getBlockX());
        this.minY = Math.min(a.getBlockY(), b.getBlockY());
        this.minZ = Math.min(a.getBlockZ(), b.getBlockZ());
        this.maxX = Math.max(a.getBlockX(), b.getBlockX());
        this.maxY = Math.max(a.getBlockY(), b.getBlockY());
        this.maxZ = Math.max(a.getBlockZ(), b.getBlockZ());
    }

    public World getWorld() {
        return world;
    }

    public boolean contains(Location loc) {
        if (loc.getWorld() == null || !loc.getWorld().equals(world)) return false;
        int x = loc.getBlockX(), y = loc.getBlockY(), z = loc.getBlockZ();
        return x >= minX && x <= maxX
                && y >= minY && y <= maxY
                && z >= minZ && z <= maxZ;
    }

    /** Todas as posicoes de bloco dentro da caixa. */
    public List<Location> blocks() {
        List<Location> list = new ArrayList<>();
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    list.add(new Location(world, x, y, z));
                }
            }
        }
        return list;
    }

    /** Serializa em "mundo;minX;minY;minZ;maxX;maxY;maxZ". */
    public String serialize() {
        return world.getName() + ";" + minX + ";" + minY + ";" + minZ + ";" + maxX + ";" + maxY + ";" + maxZ;
    }

    public static Cuboid deserialize(String s) {
        if (s == null || s.isEmpty() || s.equalsIgnoreCase("null")) return null;
        String[] p = s.split(";");
        if (p.length < 7) return null;
        World world = org.bukkit.Bukkit.getWorld(p[0]);
        if (world == null) return null;
        try {
            Location a = new Location(world, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
            Location b = new Location(world, Integer.parseInt(p[4]), Integer.parseInt(p[5]), Integer.parseInt(p[6]));
            return new Cuboid(a, b);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
