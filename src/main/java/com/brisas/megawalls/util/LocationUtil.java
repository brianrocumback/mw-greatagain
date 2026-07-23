package com.brisas.megawalls.util;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

/**
 * Ajuda a salvar e ler Locations (posicoes no mundo) dentro do config.yml.
 */
public final class LocationUtil {

    private LocationUtil() {}

    /** Transforma uma Location em texto "mundo;x;y;z;yaw;pitch" para salvar no config. */
    public static String toString(Location loc) {
        if (loc == null || loc.getWorld() == null) return null;
        return loc.getWorld().getName() + ";"
                + loc.getX() + ";"
                + loc.getY() + ";"
                + loc.getZ() + ";"
                + loc.getYaw() + ";"
                + loc.getPitch();
    }

    /** Le de volta uma Location a partir do texto salvo. Retorna null se invalido. */
    public static Location fromString(String s) {
        if (s == null || s.isEmpty() || s.equalsIgnoreCase("null")) return null;
        String[] p = s.split(";");
        if (p.length < 4) return null;
        World world = Bukkit.getWorld(p[0]);
        if (world == null) return null;
        try {
            double x = Double.parseDouble(p[1]);
            double y = Double.parseDouble(p[2]);
            double z = Double.parseDouble(p[3]);
            float yaw = p.length > 4 ? Float.parseFloat(p[4]) : 0f;
            float pitch = p.length > 5 ? Float.parseFloat(p[5]) : 0f;
            return new Location(world, x, y, z, yaw, pitch);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Le uma Location de um caminho dentro de uma secao do config. */
    public static Location read(ConfigurationSection section, String path) {
        if (section == null) return null;
        return fromString(section.getString(path));
    }
}
