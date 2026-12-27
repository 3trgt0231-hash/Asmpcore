package me.vantamc.asmp;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class Sell {

    private final AsmpCore plugin;
    private final Economy economy;

    public Sell(AsmpCore plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;
    }

    private Map<Material, Double> prices() {
        Map<Material, Double> map = new HashMap<>();
        for (String entry : plugin.getConfig().getStringList("modules.sell.prices")) {
            String[] parts = entry.split(":");
            Material m = Material.matchMaterial(parts[0]);
            if (m != null && parts.length > 1) map.put(m, Double.parseDouble(parts[1]));
        }
        return map;
    }

    public void command(Player p, String name) {
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand.getType().isAir()) { plugin.msg(p, "Hold the item you want to sell."); return; }
        Double price = prices().get(hand.getType());
        if (price == null) { plugin.msg(p, "That item can't be sold here."); return; }
        double total = price * hand.getAmount();
        economy.add(p, total);
        p.getInventory().setItemInMainHand(null);
        plugin.msg(p, "Sold for <white>" + total + "</white>.");
    }
}
