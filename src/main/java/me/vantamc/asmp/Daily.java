package me.vantamc.asmp;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class Daily {

    private final AsmpCore plugin;
    private final Economy economy;
    private final NamespacedKey lastClaim;

    public Daily(AsmpCore plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;
        lastClaim = new NamespacedKey(plugin, "daily_last");
    }

    public void command(Player p, String name) {
        long cooldown = plugin.getConfig().getInt("modules.daily.cooldown-hours", 24) * 3_600_000L;
        long last = p.getPersistentDataContainer().getOrDefault(lastClaim, PersistentDataType.LONG, 0L);
        long remaining = last + cooldown - System.currentTimeMillis();
        if (remaining > 0) {
            plugin.msg(p, "Come back in <white>" + (remaining / 3_600_000 + 1) + "</white> hour(s).");
            return;
        }
        double amount = plugin.getConfig().getInt("modules.daily.amount", 100);
        economy.add(p, amount);
        for (String entry : plugin.getConfig().getStringList("modules.daily.items")) {
            String[] parts = entry.split(":");
            Material material = Material.matchMaterial(parts[0]);
            if (material == null) continue;
            int qty = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            p.getInventory().addItem(new ItemStack(material, qty)).values()
                    .forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
        }
        p.getPersistentDataContainer().set(lastClaim, PersistentDataType.LONG, System.currentTimeMillis());
        plugin.msg(p, "Claimed your daily reward: <white>" + amount + "</white> money.");
    }
}
