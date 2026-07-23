package com.brisas.megawalls.game;

import com.brisas.megawalls.MegaWalls;
import com.brisas.megawalls.kits.Kit;
import com.brisas.megawalls.kits.KitManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * O cerebro da partida: controla as fases, distribui os times,
 * derruba as walls, cuida do respawn e decide o vencedor.
 */
public class GameManager {

    public static final String PREFIXO = ChatColor.DARK_AQUA + "[MegaWalls] " + ChatColor.RESET;

    private final MegaWalls plugin;
    private final Arena arena;
    private final WallManager wallManager = new WallManager();
    private final WitherManager witherManager = new WitherManager();

    private GameState estado = GameState.ESPERANDO;
    private final Map<UUID, Team> times = new HashMap<>();
    private final Set<UUID> vivos = new HashSet<>();
    private final Set<UUID> eliminados = new HashSet<>();

    private BukkitTask relogio;
    private int contador;

    public GameManager(MegaWalls plugin, Arena arena) {
        this.plugin = plugin;
        this.arena = arena;
    }

    // ===================== ACESSO =====================

    public GameState getEstado() { return estado; }
    public Arena getArena() { return arena; }
    public WitherManager getWitherManager() { return witherManager; }
    public Team timeDe(Player p) { return times.get(p.getUniqueId()); }
    public boolean emJogo() { return estado == GameState.PREPARACAO || estado == GameState.COMBATE; }
    public boolean eliminado(Player p) { return eliminados.contains(p.getUniqueId()); }

    // ===================== LOBBY =====================

    /** Coloca o jogador no lobby com o item de selecao de classe. */
    public void mandarParaLobby(Player p) {
        p.setGameMode(GameMode.ADVENTURE);
        p.getInventory().clear();
        p.setHealth(20.0);
        p.setFoodLevel(20);
        p.getInventory().setItem(0, KitManager.itemSeletor());
        if (arena.getLobby() != null) {
            p.teleport(arena.getLobby());
        }
        p.sendMessage(PREFIXO + "Bem-vindo! Escolha sua classe e aguarde a partida comecar.");
    }

    public void jogadorEntrou(Player p) {
        if (emJogo() || estado == GameState.FIM) {
            // partida rolando: entra como espectador
            p.setGameMode(GameMode.SPECTATOR);
            witherManager.adicionarJogadorNasBarras(p);
            p.sendMessage(PREFIXO + "Uma partida ja esta rolando. Voce entrou como espectador.");
            return;
        }
        mandarParaLobby(p);
        tentarIniciarContagem();
    }

    public void jogadorSaiu(Player p) {
        witherManager.removerJogadorDasBarras(p);
        UUID id = p.getUniqueId();
        vivos.remove(id);
        if (estado == GameState.COMBATE) {
            eliminados.add(id);
            checarVitoria();
        }
        if (estado == GameState.CONTAGEM && contarLobby() < arena.getMinJogadores()) {
            cancelarContagem();
        }
    }

    private int contarLobby() {
        return Bukkit.getOnlinePlayers().size();
    }

    // ===================== CONTAGEM =====================

    public void tentarIniciarContagem() {
        if (estado != GameState.ESPERANDO) return;
        if (arena.oQueFalta() != null) return;
        if (contarLobby() < arena.getMinJogadores()) return;
        estado = GameState.CONTAGEM;
        contador = arena.getCountdownSegundos();
        garantirRelogio();
        anunciar(ChatColor.GREEN + "Jogadores suficientes! Comecando em " + contador + "s...");
    }

    private void cancelarContagem() {
        estado = GameState.ESPERANDO;
        pararRelogio();
        anunciar(ChatColor.RED + "Contagem cancelada: jogadores insuficientes.");
    }

    private void garantirRelogio() {
        if (relogio == null) {
            relogio = Bukkit.getScheduler().runTaskTimer(plugin, this::tick, 20L, 20L);
        }
    }

    private void pararRelogio() {
        if (relogio != null) {
            relogio.cancel();
            relogio = null;
        }
    }

    private void tick() {
        if (estado == GameState.CONTAGEM) {
            if (contarLobby() < arena.getMinJogadores()) { cancelarContagem(); return; }
            if (contador <= 0) { iniciarPartida(); return; }
            if (contador <= 5 || contador % 10 == 0) {
                anunciar(ChatColor.YELLOW + "A partida comeca em " + contador + "s");
            }
            contador--;
        } else if (estado == GameState.PREPARACAO) {
            if (contador <= 0) { droparWalls(); return; }
            if (contador <= 5 || contador % 30 == 0) {
                anunciar(ChatColor.GOLD + "As walls caem em " + contador + "s! Prepare sua defesa.");
            }
            contador--;
        }
    }

    // ===================== INICIO DA PARTIDA =====================

    /** Pode ser chamado pela contagem ou pelo comando /mw comecar. */
    public boolean iniciarPartida() {
        String falta = arena.oQueFalta();
        if (falta != null) {
            anunciar(ChatColor.RED + "Nao da pra comecar: falta configurar " + falta);
            estado = GameState.ESPERANDO;
            return false;
        }
        estado = GameState.PREPARACAO;
        garantirRelogio();

        distribuirTimes();
        wallManager.levantar(arena, arena.getMaterialWall());

        KitManager km = plugin.getKitManager();
        for (Player p : Bukkit.getOnlinePlayers()) {
            Team t = times.get(p.getUniqueId());
            if (t == null) continue;
            vivos.add(p.getUniqueId());
            p.setGameMode(GameMode.SURVIVAL);
            p.setHealth(20.0);
            p.setFoodLevel(20);
            Location spawn = arena.getSpawn(t);
            if (spawn != null) p.teleport(spawn);
            Kit kit = km.kitDe(p);
            kit.aplicar(p);
            p.sendMessage(PREFIXO + "Voce esta no time " + t.colorido()
                    + ChatColor.RESET + " com a classe " + ChatColor.GREEN + kit.getNome());
        }

        contador = arena.getTempoPreparacao();
        anunciar(ChatColor.AQUA + "Fase de PREPARACAO! Construa sua defesa. Walls caem em " + contador + "s.");
        return true;
    }

    private void distribuirTimes() {
        times.clear();
        vivos.clear();
        eliminados.clear();
        List<Player> jogadores = new ArrayList<>(Bukkit.getOnlinePlayers());
        Team[] ts = Team.values();
        int i = 0;
        for (Player p : jogadores) {
            times.put(p.getUniqueId(), ts[i % ts.length]);
            i++;
        }
    }

    // ===================== COMBATE =====================

    private void droparWalls() {
        estado = GameState.COMBATE;
        pararRelogio();
        wallManager.dropar();
        witherManager.spawnar(arena);
        anunciar(ChatColor.RED + "" + ChatColor.BOLD + "AS WALLS CAIRAM! Ao combate! Destrua o Wither inimigo!");
        for (Player p : Bukkit.getOnlinePlayers()) {
            p.playSound(p.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1f, 1f);
        }
    }

    // ===================== MORTE / RESPAWN =====================

    /**
     * Decide o que acontece quando um jogador morre.
     * Se o Wither do time dele ainda estiver vivo, ele renasce.
     * Se ja estiver destruido, a morte e definitiva (vira espectador).
     * Retorna true se a morte foi definitiva.
     */
    public boolean processarMorte(Player p) {
        Team t = timeDe(p);
        if (t == null || estado != GameState.COMBATE) return false;
        boolean definitiva = witherManager.estaMorto(t);
        if (definitiva) {
            eliminados.add(p.getUniqueId());
            vivos.remove(p.getUniqueId());
            anunciar(t.getCor() + p.getName() + ChatColor.GRAY + " foi eliminado definitivamente!");
        }
        return definitiva;
    }

    /** Onde o jogador deve renascer. */
    public Location localDeRespawn(Player p) {
        Team t = timeDe(p);
        if (t != null && arena.getSpawn(t) != null && !eliminado(p)) {
            return arena.getSpawn(t);
        }
        return arena.getLobby();
    }

    /** Ajusta o jogador logo depois do respawn. */
    public void aoRespawnar(Player p) {
        if (eliminado(p)) {
            p.setGameMode(GameMode.SPECTATOR);
            p.sendMessage(PREFIXO + ChatColor.GRAY + "Voce esta eliminado. Assista o resto da partida.");
            checarVitoria();
            return;
        }
        Team t = timeDe(p);
        if (t == null) return;
        p.setGameMode(GameMode.SURVIVAL);
        p.setHealth(20.0);
        p.setFoodLevel(20);
        Kit kit = plugin.getKitManager().kitDe(p);
        kit.aplicar(p);
    }

    // ===================== VITORIA =====================

    public void checarVitoria() {
        if (estado != GameState.COMBATE) return;
        Set<Team> timesVivos = EnumSet.noneOf(Team.class);
        for (Map.Entry<UUID, Team> e : times.entrySet()) {
            if (!eliminados.contains(e.getKey())) {
                timesVivos.add(e.getValue());
            }
        }
        if (timesVivos.size() <= 1) {
            Team vencedor = timesVivos.isEmpty() ? null : timesVivos.iterator().next();
            terminar(vencedor);
        }
    }

    private void terminar(Team vencedor) {
        estado = GameState.FIM;
        pararRelogio();
        if (vencedor != null) {
            anunciar(ChatColor.GOLD + "" + ChatColor.BOLD + "TIME " + vencedor.getNome().toUpperCase()
                    + " VENCEU A PARTIDA!");
        } else {
            anunciar(ChatColor.GRAY + "A partida terminou sem vencedor (empate).");
        }
        Bukkit.getScheduler().runTaskLater(plugin, this::resetar, 20L * 10);
    }

    /** Limpa tudo e volta pro lobby. Tambem usado pelo comando /mw parar. */
    public void resetar() {
        estado = GameState.ESPERANDO;
        pararRelogio();
        witherManager.limpar();
        wallManager.restaurar();
        times.clear();
        vivos.clear();
        eliminados.clear();
        for (Player p : Bukkit.getOnlinePlayers()) {
            mandarParaLobby(p);
        }
        anunciar(ChatColor.AQUA + "Partida encerrada. De volta ao lobby!");
        tentarIniciarContagem();
    }

    // ===================== UTIL =====================

    public void anunciar(String msg) {
        Bukkit.broadcastMessage(PREFIXO + msg);
    }
}
