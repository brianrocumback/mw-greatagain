package com.brisas.megawalls.game;

import com.brisas.megawalls.util.Cuboid;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Cuida das paredes (walls): levanta na preparacao, derruba no combate,
 * e restaura os blocos originais no fim para nao estragar o mapa.
 */
public class WallManager {

    private final Map<Team, Map<Location, BlockData>> snapshots = new EnumMap<>(Team.class);

    /**
     * Levanta as walls de todos os times: guarda os blocos que estavam la
     * e preenche a regiao com o material configurado.
     */
    public void levantar(Arena arena, Material material) {
        snapshots.clear();
        for (Team t : Team.values()) {
            Cuboid wall = arena.getWall(t);
            if (wall == null) continue;
            Map<Location, BlockData> snap = new HashMap<>();
            for (Location loc : wall.blocks()) {
                Block b = loc.getBlock();
                snap.put(loc, b.getBlockData());
                b.setType(material, false);
            }
            snapshots.put(t, snap);
        }
    }

    /** Derruba TODAS as walls (vira ar). Chamado quando o combate comeca. */
    public void dropar() {
        for (Team t : Team.values()) {
            dropar(t);
        }
    }

    /** Derruba a wall de um time especifico. */
    public void dropar(Team t) {
        Map<Location, BlockData> snap = snapshots.get(t);
        if (snap == null) return;
        for (Location loc : snap.keySet()) {
            loc.getBlock().setType(Material.AIR, false);
        }
    }

    /** Restaura os blocos originais (chamado no fim da partida). */
    public void restaurar() {
        for (Map<Location, BlockData> snap : snapshots.values()) {
            for (Map.Entry<Location, BlockData> e : snap.entrySet()) {
                e.getKey().getBlock().setBlockData(e.getValue(), false);
            }
        }
        snapshots.clear();
    }
}
