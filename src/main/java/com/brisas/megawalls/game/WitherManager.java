package com.brisas.megawalls.game;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Wither;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Cuida dos Withers (o boss que cada time defende). Cada time tem um.
 * Enquanto o Wither de um time estiver vivo, os jogadores desse time renascem.
 * Quando ele morre, as mortes daquele time passam a ser definitivas.
 */
public class WitherManager {

    private final Map<Team, Wither> entidades = new EnumMap<>(Team.class);
    private final Map<Team, BossBar> barras = new EnumMap<>(Team.class);
    private final Map<UUID, Team> porEntidade = new java.util.HashMap<>();
    private final Set<Team> mortos = EnumSet.noneOf(Team.class);

    public void spawnar(Arena arena) {
        limpar();
        double vida = arena.getVidaWither();
        for (Team t : Team.values()) {
            Location loc = arena.getWither(t);
            if (loc == null || loc.getWorld() == null) continue;

            Wither w = loc.getWorld().spawn(loc, Wither.class);
            w.setAI(false);
            w.setGravity(false);
            w.setRemoveWhenFarAway(false);
            w.setTarget(null);
            w.setCustomName(t.getCor() + "Wither " + t.getNome());
            w.setCustomNameVisible(true);

            AttributeInstance attr = w.getAttribute(Attribute.MAX_HEALTH);
            if (attr != null) {
                attr.setBaseValue(vida);
                w.setHealth(vida);
            }

            BossBar bar = Bukkit.createBossBar(
                    t.getCor() + "Wither " + t.getNome(),
                    t.getCorBarra(),
                    BarStyle.SOLID);
            bar.setProgress(1.0);
            for (Player p : Bukkit.getOnlinePlayers()) {
                bar.addPlayer(p);
            }

            entidades.put(t, w);
            barras.put(t, bar);
            porEntidade.put(w.getUniqueId(), t);
        }
    }

    /** Descobre de qual time e o Wither que sofreu dano. Null se nao for wither de jogo. */
    public Team timeDoWither(Entity entity) {
        return porEntidade.get(entity.getUniqueId());
    }

    /** Atualiza a barra de vida de um time com base na vida atual do wither. */
    public void atualizarBarra(Team t) {
        Wither w = entidades.get(t);
        BossBar bar = barras.get(t);
        if (w == null || bar == null) return;
        AttributeInstance attr = w.getAttribute(Attribute.MAX_HEALTH);
        double max = attr != null ? attr.getValue() : 300.0;
        double prog = Math.max(0.0, Math.min(1.0, w.getHealth() / max));
        bar.setProgress(prog);
    }

    public void marcarMorto(Team t) {
        mortos.add(t);
        BossBar bar = barras.get(t);
        if (bar != null) {
            bar.setProgress(0.0);
            bar.setTitle(t.getCor() + "Wither " + t.getNome() + " DESTRUIDO!");
        }
    }

    public boolean estaMorto(Team t) {
        return mortos.contains(t);
    }

    public void adicionarJogadorNasBarras(Player p) {
        for (BossBar bar : barras.values()) {
            bar.addPlayer(p);
        }
    }

    public void removerJogadorDasBarras(Player p) {
        for (BossBar bar : barras.values()) {
            bar.removePlayer(p);
        }
    }

    /** Remove withers e barras. Chamado no fim/reset da partida. */
    public void limpar() {
        for (Wither w : entidades.values()) {
            if (w != null && !w.isDead()) w.remove();
        }
        for (BossBar bar : barras.values()) {
            bar.removeAll();
        }
        entidades.clear();
        barras.clear();
        porEntidade.clear();
        mortos.clear();
    }
}
