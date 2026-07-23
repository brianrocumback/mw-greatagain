package com.brisas.megawalls.kits;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

/**
 * ARQUEIRO - classe de longo alcance e mobilidade.
 * Passiva: Velocidade.
 * Habilidade (Salto): impulso na direcao do olhar.
 */
public class ArcherKit extends Kit {

    public ArcherKit() {
        super("arqueiro", "Arqueiro", Material.BOW,
                "Longo alcance e mobilidade. Passiva: velocidade. Habilidade: Salto.");
    }

    @Override
    public void aplicar(Player p) {
        p.getInventory().clear();

        p.getInventory().setHelmet(new ItemStack(Material.LEATHER_HELMET));
        p.getInventory().setChestplate(new ItemStack(Material.CHAINMAIL_CHESTPLATE));
        p.getInventory().setLeggings(new ItemStack(Material.LEATHER_LEGGINGS));
        p.getInventory().setBoots(new ItemStack(Material.LEATHER_BOOTS));

        p.getInventory().addItem(new ItemStack(Material.BOW));
        p.getInventory().addItem(new ItemStack(Material.STONE_SWORD));
        p.getInventory().addItem(new ItemStack(Material.ARROW, 16));
        p.getInventory().addItem(nomeado(Material.FEATHER, "Salto (clique direito)"));
        p.getInventory().addItem(new ItemStack(Material.COOKED_BEEF, 8));

        p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, Integer.MAX_VALUE, 0, true, false));
    }

    @Override
    public void habilidade(Player p) {
        Vector impulso = p.getLocation().getDirection().normalize().multiply(1.4).setY(0.6);
        p.setVelocity(impulso);
        p.getWorld().playSound(p.getLocation(), org.bukkit.Sound.ENTITY_ENDER_DRAGON_FLAP, 1f, 1.2f);
        p.sendMessage("§bVoce ativou §lSalto§b!");
    }

    @Override
    public int cooldownSegundos() {
        return 12;
    }

    @Override
    public Material itemHabilidade() {
        return Material.FEATHER;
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
