package me.vantamc.asmp;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class Kits {

    private final AsmpCore plugin;
    private final NamespacedKey lastUsed;

    public Kits(AsmpCore plugin) {
        this.plugin = plugin;
        lastUsed = new NamespacedKey(plugin, "kit_starter_last");
    }

    public void command(Player p, String name) {
        java.util.List<String> items = plugin.getConfig().getStringList("modules.kits.items");
        if (items.isEmpty()) {
            plugin.msg(p, "No kit has been set up yet. Ask an admin to add items in config.yml.");
            return;
        }
        long cooldownMillis = plugin.setting("kits", "cooldown-hours") * 3600_000L;
        long last = p.getPersistentDataContainer().getOrDefault(lastUsed, PersistentDataType.LONG, 0L);
        long remaining = last + cooldownMillis - System.currentTimeMillis();
        if (cooldownMillis > 0 && remaining > 0) {
            plugin.msg(p, "You can claim this kit again in <white>" + (remaining / 60_000 + 1) + "</white> minute(s).");
            return;
        }
        for (String entry : items) {
            String[] parts = entry.split(":");
            Material material = Material.matchMaterial(parts[0]);
            if (material == null) continue;
            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            p.getInventory().addItem(new ItemStack(material, amount)).values()
                    .forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
        }
        p.getPersistentDataContainer().set(lastUsed, PersistentDataType.LONG, System.currentTimeMillis());
        plugin.msg(p, "Kit claimed!");
    }
}
