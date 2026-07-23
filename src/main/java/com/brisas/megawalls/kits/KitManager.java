package com.brisas.megawalls.kits;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Registra as classes disponiveis, guarda a escolha de cada jogador
 * e mostra o menu de selecao.
 */
public class KitManager {

    public static final String TITULO_MENU = ChatColor.DARK_PURPLE + "Escolha sua Classe";

    private final Map<String, Kit> kits = new LinkedHashMap<>();
    private final Map<UUID, String> escolhas = new java.util.HashMap<>();

    public KitManager() {
        registrar(new WarriorKit());
        registrar(new ArcherKit());
        // Para adicionar mais classes, crie a classe e registre aqui.
    }

    public void registrar(Kit kit) {
        kits.put(kit.getId(), kit);
    }

    public List<Kit> todos() {
        return new ArrayList<>(kits.values());
    }

    public Kit porId(String id) {
        return kits.get(id);
    }

    public void escolher(Player p, String id) {
        if (kits.containsKey(id)) {
            escolhas.put(p.getUniqueId(), id);
        }
    }

    /** Retorna o kit escolhido pelo jogador, ou o primeiro da lista como padrao. */
    public Kit kitDe(Player p) {
        String id = escolhas.get(p.getUniqueId());
        Kit kit = id != null ? kits.get(id) : null;
        if (kit != null) return kit;
        return kits.values().iterator().next();
    }

    public void abrirMenu(Player p) {
        int linhas = ((kits.size() - 1) / 9 + 1);
        Inventory inv = Bukkit.createInventory(null, linhas * 9, TITULO_MENU);
        for (Kit kit : kits.values()) {
            ItemStack item = new ItemStack(kit.getIcone());
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                meta.setDisplayName(ChatColor.GREEN + kit.getNome());
                List<String> lore = new ArrayList<>();
                lore.add(ChatColor.GRAY + kit.getDescricao());
                lore.add("");
                lore.add(ChatColor.YELLOW + "Clique para escolher");
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
            inv.addItem(item);
        }
        p.openInventory(inv);
    }

    /** Item que o jogador segura no lobby para abrir o menu de classes. */
    public static ItemStack itemSeletor() {
        ItemStack item = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Escolher Classe " + ChatColor.GRAY + "(clique direito)");
            item.setItemMeta(meta);
        }
        return item;
    }
}
