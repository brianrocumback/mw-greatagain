package com.brisas.megawalls.commands;

import com.brisas.megawalls.MegaWalls;
import com.brisas.megawalls.game.Arena;
import com.brisas.megawalls.game.GameManager;
import com.brisas.megawalls.game.Team;
import com.brisas.megawalls.util.Cuboid;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MegaWallsCommand implements CommandExecutor {

    private final MegaWalls plugin;
    private final Map<UUID, Location> pos1 = new HashMap<>();

    public MegaWallsCommand(MegaWalls plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        GameManager game = plugin.getGameManager();
        Arena arena = game.getArena();

        if (args.length == 0) {
            ajuda(sender);
            return true;
        }

        String sub = args[0].toLowerCase();
        switch (sub) {
            case "ajuda":
            case "help":
                ajuda(sender);
                return true;

            case "status": {
                sender.sendMessage(ChatColor.AQUA + "Estado da partida: " + ChatColor.WHITE + game.getEstado());
                String falta = arena.oQueFalta();
                sender.sendMessage(falta == null
                        ? ChatColor.GREEN + "Arena configurada e pronta."
                        : ChatColor.RED + "Falta configurar: " + falta);
                return true;
            }

            case "kit":
            case "classe": {
                if (!(sender instanceof Player p)) { soJogador(sender); return true; }
                plugin.getKitManager().abrirMenu(p);
                return true;
            }

            case "comecar":
            case "start": {
                if (!admin(sender)) return true;
                game.iniciarPartida();
                sender.sendMessage(ChatColor.GREEN + "Partida iniciada (ou tentando).");
                return true;
            }

            case "parar":
            case "stop": {
                if (!admin(sender)) return true;
                game.resetar();
                sender.sendMessage(ChatColor.YELLOW + "Partida resetada.");
                return true;
            }

            case "setlobby": {
                if (!admin(sender) || !(sender instanceof Player p)) { soJogador(sender); return true; }
                arena.setLobby(p.getLocation());
                p.sendMessage(ChatColor.GREEN + "Lobby definido na sua posicao atual.");
                return true;
            }

            case "setspawn": {
                if (!admin(sender) || !(sender instanceof Player p)) { soJogador(sender); return true; }
                Team t = lerTime(sender, args, 1);
                if (t == null) return true;
                arena.setSpawn(t, p.getLocation());
                p.sendMessage(ChatColor.GREEN + "Spawn do time " + t.colorido() + ChatColor.GREEN + " definido.");
                return true;
            }

            case "setwither": {
                if (!admin(sender) || !(sender instanceof Player p)) { soJogador(sender); return true; }
                Team t = lerTime(sender, args, 1);
                if (t == null) return true;
                arena.setWither(t, p.getLocation());
                p.sendMessage(ChatColor.GREEN + "Local do Wither do time " + t.colorido() + ChatColor.GREEN + " definido.");
                return true;
            }

            case "setwall": {
                if (!admin(sender) || !(sender instanceof Player p)) { soJogador(sender); return true; }
                Team t = lerTime(sender, args, 1);
                if (t == null) return true;
                if (args.length < 3) {
                    p.sendMessage(ChatColor.RED + "Use: /mw setwall " + t.chave() + " <pos1|pos2>");
                    return true;
                }
                String canto = args[2].toLowerCase();
                if (canto.equals("pos1")) {
                    pos1.put(p.getUniqueId(), p.getLocation());
                    p.sendMessage(ChatColor.GREEN + "Canto 1 marcado. Agora va ao outro canto e use pos2.");
                } else if (canto.equals("pos2")) {
                    Location a = pos1.get(p.getUniqueId());
                    if (a == null) {
                        p.sendMessage(ChatColor.RED + "Marque o pos1 primeiro.");
                        return true;
                    }
                    Cuboid cuboid = new Cuboid(a, p.getLocation());
                    arena.setWall(t, cuboid);
                    p.sendMessage(ChatColor.GREEN + "Wall do time " + t.colorido() + ChatColor.GREEN + " definida!");
                } else {
                    p.sendMessage(ChatColor.RED + "Use pos1 ou pos2.");
                }
                return true;
            }

            default:
                ajuda(sender);
                return true;
        }
    }

    private void ajuda(CommandSender s) {
        s.sendMessage(ChatColor.DARK_AQUA + "===== " + ChatColor.AQUA + "Mega Walls" + ChatColor.DARK_AQUA + " =====");
        s.sendMessage(ChatColor.YELLOW + "/mw kit" + ChatColor.GRAY + " - escolher sua classe");
        s.sendMessage(ChatColor.YELLOW + "/mw status" + ChatColor.GRAY + " - ver estado e o que falta configurar");
        s.sendMessage(ChatColor.GRAY + "--- Admin ---");
        s.sendMessage(ChatColor.YELLOW + "/mw setlobby" + ChatColor.GRAY + " - define o lobby na sua posicao");
        s.sendMessage(ChatColor.YELLOW + "/mw setspawn <VERMELHO|AZUL>");
        s.sendMessage(ChatColor.YELLOW + "/mw setwither <VERMELHO|AZUL>");
        s.sendMessage(ChatColor.YELLOW + "/mw setwall <VERMELHO|AZUL> <pos1|pos2>");
        s.sendMessage(ChatColor.YELLOW + "/mw comecar" + ChatColor.GRAY + " - forca o inicio da partida");
        s.sendMessage(ChatColor.YELLOW + "/mw parar" + ChatColor.GRAY + " - reseta a partida");
    }

    private Team lerTime(CommandSender s, String[] args, int idx) {
        if (args.length <= idx) {
            s.sendMessage(ChatColor.RED + "Diga o time: VERMELHO ou AZUL.");
            return null;
        }
        try {
            return Team.valueOf(args[idx].toUpperCase());
        } catch (IllegalArgumentException e) {
            s.sendMessage(ChatColor.RED + "Time invalido. Use VERMELHO ou AZUL.");
            return null;
        }
    }

    private boolean admin(CommandSender s) {
        if (s.hasPermission("megawalls.admin")) return true;
        s.sendMessage(ChatColor.RED + "Voce nao tem permissao para isso.");
        return false;
    }

    private void soJogador(CommandSender s) {
        s.sendMessage(ChatColor.RED + "Esse comando so pode ser usado por um jogador dentro do jogo.");
    }
}
