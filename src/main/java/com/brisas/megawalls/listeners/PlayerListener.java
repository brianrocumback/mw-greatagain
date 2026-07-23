package com.brisas.megawalls.listeners;

import com.brisas.megawalls.MegaWalls;
import com.brisas.megawalls.game.GameManager;
import com.brisas.megawalls.game.GameState;
import com.brisas.megawalls.game.Team;
import com.brisas.megawalls.kits.Kit;
import com.brisas.megawalls.util.Cuboid;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wither;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerListener implements Listener {

    private final MegaWalls plugin;
    private final GameManager game;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public PlayerListener(MegaWalls plugin) {
        this.plugin = plugin;
        this.game = plugin.getGameManager();
    }

    // ---------- ENTRAR / SAIR ----------

    @EventHandler
    public void aoEntrar(PlayerJoinEvent e) {
        game.jogadorEntrou(e.getPlayer());
    }

    @EventHandler
    public void aoSair(PlayerQuitEvent e) {
        game.jogadorSaiu(e.getPlayer());
    }

    // ---------- MORTE / RESPAWN ----------

    @EventHandler
    public void aoMorrer(PlayerDeathEvent e) {
        Player p = e.getEntity();
        if (game.timeDe(p) == null) return;
        e.setKeepInventory(false);
        e.getDrops().clear();
        e.setDroppedExp(0);
        game.processarMorte(p);
        // respawn automatico no proximo tick
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (p.isOnline() && p.isDead()) {
                p.spigot().respawn();
            }
        }, 1L);
    }

    @EventHandler
    public void aoRespawnar(PlayerRespawnEvent e) {
        Player p = e.getPlayer();
        if (game.timeDe(p) == null) return;
        if (game.localDeRespawn(p) != null) {
            e.setRespawnLocation(game.localDeRespawn(p));
        }
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> game.aoRespawnar(p), 1L);
    }

    // ---------- INTERACAO (habilidade / seletor de classe) ----------

    @EventHandler
    public void aoInteragir(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        Player p = e.getPlayer();
        if (e.getItem() == null) return;
        Material mat = e.getItem().getType();

        // seletor de classe no lobby
        if (mat == Material.NETHER_STAR && !game.emJogo()) {
            plugin.getKitManager().abrirMenu(p);
            return;
        }

        // habilidade da classe (so no combate)
        if (game.getEstado() != GameState.COMBATE) return;
        if (game.eliminado(p)) return;
        Kit kit = plugin.getKitManager().kitDe(p);
        if (kit.itemHabilidade() == null || kit.itemHabilidade() != mat) return;

        long agora = System.currentTimeMillis();
        long ate = cooldowns.getOrDefault(p.getUniqueId(), 0L);
        if (agora < ate) {
            long resta = (ate - agora) / 1000 + 1;
            p.sendMessage(ChatColor.RED + "Habilidade recarregando: " + resta + "s");
            return;
        }
        kit.habilidade(p);
        cooldowns.put(p.getUniqueId(), agora + kit.cooldownSegundos() * 1000L);
    }

    // ---------- REGRAS DAS FASES ----------

    @EventHandler
    public void aoQuebrarBloco(BlockBreakEvent e) {
        // durante a preparacao ninguem quebra as walls
        if (game.getEstado() == GameState.PREPARACAO) {
            for (Team t : Team.values()) {
                Cuboid wall = game.getArena().getWall(t);
                if (wall != null && wall.contains(e.getBlock().getLocation())) {
                    e.setCancelled(true);
                    e.getPlayer().sendMessage(ChatColor.RED + "Voce nao pode quebrar as walls antes de elas cairem!");
                    return;
                }
            }
        }
    }

    @EventHandler
    public void aoTomarDano(EntityDamageByEntityEvent e) {
        // sem PvP durante a preparacao
        if (game.getEstado() == GameState.PREPARACAO
                && e.getEntity() instanceof Player
                && e.getDamager() instanceof Player) {
            e.setCancelled(true);
            return;
        }

        // dano no Wither: so vale no combate; atualiza a barra
        if (e.getEntity() instanceof Wither w) {
            Team dono = game.getWitherManager().timeDoWither(w);
            if (dono != null) {
                if (game.getEstado() != GameState.COMBATE) {
                    e.setCancelled(true);
                    return;
                }
                plugin.getServer().getScheduler().runTaskLater(plugin,
                        () -> game.getWitherManager().atualizarBarra(dono), 1L);
            }
        }
    }

    // ---------- PROTECAO DO WITHER (sem explosao / sem quebrar mapa) ----------

    @EventHandler
    public void aoMorrerWither(EntityDeathEvent e) {
        if (!(e.getEntity() instanceof Wither w)) return;
        Team dono = game.getWitherManager().timeDoWither(w);
        if (dono == null) return;
        e.getDrops().clear();
        e.setDroppedExp(0);
        game.getWitherManager().marcarMorto(dono);
        game.anunciar(dono.getCor() + "O Wither do time " + dono.getNome()
                + ChatColor.RED + " foi DESTRUIDO! As mortes desse time agora sao definitivas.");
        game.checarVitoria();
    }

    @EventHandler
    public void aoExplodir(EntityExplodeEvent e) {
        if (e.getEntity() instanceof Wither) {
            e.blockList().clear();
        }
    }

    @EventHandler
    public void aoPrimarExplosao(ExplosionPrimeEvent e) {
        if (e.getEntity() instanceof Wither) {
            e.setRadius(0f);
            e.setFire(false);
        }
    }

    @EventHandler
    public void aoMudarBloco(EntityChangeBlockEvent e) {
        if (e.getEntity() instanceof Wither) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void aoDanoGeral(EntityDamageEvent e) {
        // impede que os Withers percam vida por fogo/spawn antes do combate
        if (e.getEntity() instanceof Wither w) {
            Team dono = game.getWitherManager().timeDoWither(w);
            if (dono != null && game.getEstado() != GameState.COMBATE) {
                e.setCancelled(true);
            }
        }
    }
}
