package com.brisas.megawalls.listeners;

import com.brisas.megawalls.MegaWalls;
import com.brisas.megawalls.kits.Kit;
import com.brisas.megawalls.kits.KitManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class KitGuiListener implements Listener {

    private final MegaWalls plugin;

    public KitGuiListener(MegaWalls plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void aoClicar(InventoryClickEvent e) {
        if (e.getView().getTitle() == null) return;
        if (!e.getView().getTitle().equals(KitManager.TITULO_MENU)) return;

        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        ItemStack item = e.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return;
        ItemMeta meta = item.getItemMeta();
        if (meta == null || meta.getDisplayName().isEmpty()) return;

        String nomeClicado = ChatColor.stripColor(meta.getDisplayName());
        KitManager km = plugin.getKitManager();
        for (Kit kit : km.todos()) {
            if (kit.getNome().equalsIgnoreCase(nomeClicado)) {
                km.escolher(p, kit.getId());
                p.sendMessage(ChatColor.GREEN + "Classe escolhida: " + ChatColor.YELLOW + kit.getNome());
                p.closeInventory();
                return;
            }
        }
    }
}
