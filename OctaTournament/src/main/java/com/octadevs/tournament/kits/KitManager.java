package com.octadevs.tournament.kits;

import com.octadevs.tournament.configuration.ConfigManager;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;

public class KitManager {
    private final ConfigManager config;

    public KitManager(ConfigManager config) {
        this.config = config;
    }

    public void clearAndResetPlayer(Player player) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);
        player.getInventory().setItemInOffHand(null);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setSaturation(20.0f);
        player.setFireTicks(0);
        for (PotionEffect effect : player.getActivePotionEffects()) {
            player.removePotionEffect(effect.getType());
        }
    }

    public void giveNetheritePvPKit(Player player) {
        clearAndResetPlayer(player);
        PlayerInventory inv = player.getInventory();

        int prot = config.getArmorProtectionLevel();
        int unb = config.getArmorUnbreakingLevel();
        int sharp = config.getSwordSharpnessLevel();
        int swordUnb = config.getSwordUnbreakingLevel();

        inv.setHelmet(createArmor(Material.NETHERITE_HELMET, prot, unb));
        inv.setChestplate(createArmor(Material.NETHERITE_CHESTPLATE, prot, unb));
        inv.setLeggings(createArmor(Material.NETHERITE_LEGGINGS, prot, unb));
        inv.setBoots(createArmor(Material.NETHERITE_BOOTS, prot, unb));

        ItemStack sword = new ItemStack(Material.NETHERITE_SWORD, 1);
        ItemMeta swordMeta = sword.getItemMeta();
        if (swordMeta != null) {
            if (sharp > 0) swordMeta.addEnchant(Enchantment.SHARPNESS, sharp, true);
            if (swordUnb > 0) swordMeta.addEnchant(Enchantment.UNBREAKING, swordUnb, true);
            sword.setItemMeta(swordMeta);
        }
        inv.setItem(0, sword);

        int gapples = config.getGoldenApples();
        if (gapples > 0) {
            inv.setItem(1, new ItemStack(Material.GOLDEN_APPLE, gapples));
        }
        int beef = config.getCookedBeef();
        if (beef > 0) {
            inv.setItem(2, new ItemStack(Material.COOKED_BEEF, beef));
        }

        if (config.isShieldEnabled()) {
            inv.setItemInOffHand(new ItemStack(Material.SHIELD, 1));
        }

        player.updateInventory();
    }

    private ItemStack createArmor(Material material, int prot, int unb) {
        ItemStack item = new ItemStack(material, 1);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (prot > 0) meta.addEnchant(Enchantment.PROTECTION, prot, true);
            if (unb > 0) meta.addEnchant(Enchantment.UNBREAKING, unb, true);
            item.setItemMeta(meta);
        }
        return item;
    }
}

