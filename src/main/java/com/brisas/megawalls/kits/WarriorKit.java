package com.brisas.megawalls.kits;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * GUERREIRO - classe corpo a corpo resistente.
 * Passiva: Regeneracao lenta constante.
 * Habilidade (Furia): forca temporaria ao usar o item.
 */
public class WarriorKit extends Kit {

    public WarriorKit() {
        super("guerreiro", "Guerreiro", Material.IRON_SWORD,
                "Corpo a corpo resistente. Passiva: regeneracao. Habilidade: Furia (forca).");
    }

    @Override
    public void aplicar(Player p) {
        p.getInventory().clear();

        p.getInventory().setHelmet(new ItemStack(Material.IRON_HELMET));
        p.getInventory().setChestplate(new ItemStack(Material.IRON_CHESTPLATE));
        p.getInventory().setLeggings(new ItemStack(Material.IRON_LEGGINGS));
        p.getInventory().setBoots(new ItemStack(Material.IRON_BOOTS));

        p.getInventory().addItem(new ItemStack(Material.IRON_SWORD));
        p.getInventory().addItem(nomeado(Material.BLAZE_POWDER, "Furia (clique direito)"));
        p.getInventory().addItem(new ItemStack(Material.COOKED_BEEF, 8));

        // passiva: regeneracao lenta e permanente
        p.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, Integer.MAX_VALUE, 0, true, false));
    }

    @Override
    public void habilidade(Player p) {
        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 6, 1, true, true));
        p.sendMessage("§cVoce ativou §lFuria§c! (Forca por 6s)");
    }

    @Override
    public int cooldownSegundos() {
        return 25;
    }

    @Override
    public Material itemHabilidade() {
        return Material.BLAZE_POWDER;
    }

    private ItemStack nomeado(Material mat, String nome) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName("§e" + nome);
            item.setItemMeta(meta);
        }
        return item;
    }
}
