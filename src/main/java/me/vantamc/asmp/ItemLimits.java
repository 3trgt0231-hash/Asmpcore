package me.vantamc.asmp;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Caps how many of certain items a player can hold, checked on a timer rather than every click. */
public final class ItemLimits {

    private final AsmpCore plugin;

    public ItemLimits(AsmpCore plugin) {
        this.plugin = plugin;
        int seconds = Math.max(5, plugin.getConfig().getInt("modules.item-limits.scan-seconds", 10));
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::scan, 20L * seconds, 20L * seconds);
    }

    private Map<Material, Integer> limits() {
        Map<Material, Integer> map = new HashMap<>();
        for (String entry : plugin.getConfig().getStringList("modules.item-limits.limits")) {
            String[] parts = entry.split(":");
            Material material = Material.matchMaterial(parts[0]);
            if (material != null && parts.length > 1) map.put(material, Integer.parseInt(parts[1]));
        }
        return map;
    }

    private void scan() {
        if (!plugin.enabled("item-limits")) return;
        Map<Material, Integer> limits = limits();
        if (limits.isEmpty()) return;
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            Map<Material, Integer> counts = new HashMap<>();
            for (ItemStack stack : p.getInventory().getContents()) {
                if (stack != null) counts.merge(stack.getType(), stack.getAmount(), Integer::sum);
            }
            for (Map.Entry<Material, Integer> limit : limits.entrySet()) {
                int over = counts.getOrDefault(limit.getKey(), 0) - limit.getValue();
                if (over <= 0) continue;
                removeExcess(p, limit.getKey(), over);
                plugin.msg(p, "Too many <white>" + limit.getKey() + "</white>, the extra was removed.");
            }
        }
    }

    private void removeExcess(Player p, Material material, int amountToRemove) {
        ItemStack[] contents = p.getInventory().getContents();
        for (int i = 0; i < contents.length && amountToRemove > 0; i++) {
            ItemStack stack = contents[i];
            if (stack == null || stack.getType() != material) continue;
            int take = Math.min(stack.getAmount(), amountToRemove);
            stack.setAmount(stack.getAmount() - take);
            amountToRemove -= take;
            p.getInventory().setItem(i, stack.getAmount() <= 0 ? null : stack);
        }
    }
}
