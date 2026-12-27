package me.vantamc.asmp;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

public final class JoinKit implements Listener {

    private final AsmpCore plugin;

    public JoinKit(AsmpCore plugin) { this.plugin = plugin; }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        if (!plugin.enabled("join-kit") || e.getPlayer().hasPlayedBefore()) return;
        Player p = e.getPlayer();
        for (String entry : plugin.getConfig().getStringList("modules.join-kit.items")) {
            String[] parts = entry.split(":");
            Material material = Material.matchMaterial(parts[0]);
            if (material == null) continue;
            int amount = parts.length > 1 ? Integer.parseInt(parts[1]) : 1;
            p.getInventory().addItem(new ItemStack(material, amount)).values()
                    .forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
        }
        plugin.msg(p, "Welcome! Check your inventory for a starter kit.");
    }
}
