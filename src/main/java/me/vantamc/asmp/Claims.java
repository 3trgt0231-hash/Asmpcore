package me.vantamc.asmp;

import org.bukkit.Chunk;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;

public final class Claims implements Listener {

    private final AsmpCore plugin;

    public Claims(AsmpCore plugin) { this.plugin = plugin; }

    private String key(Chunk c) {
        return c.getWorld().getName() + "_" + c.getX() + "_" + c.getZ();
    }

    public void command(Player p, String name) {
        Chunk c = p.getLocation().getChunk();
        String key = key(c);
        if (name.equals("claim")) {
            String owner = plugin.getConfig().getString("claims." + key);
            if (owner != null) { plugin.msg(p, "This chunk is already claimed."); return; }
            int max = plugin.getConfig().getInt("modules.claims.max-claims-per-player", 10);
            int owned = 0;
            ConfigurationSection section = plugin.getConfig().getConfigurationSection("claims");
            if (section != null) {
                for (String k : section.getKeys(false)) {
                    if (p.getUniqueId().toString().equals(section.getString(k))) owned++;
                }
            }
            if (owned >= max) { plugin.msg(p, "You have reached your claim limit (" + max + ")."); return; }
            plugin.getConfig().set("claims." + key, p.getUniqueId().toString());
            plugin.saveConfig();
            plugin.msg(p, "This chunk is now claimed.");
        } else {
            String owner = plugin.getConfig().getString("claims." + key);
            if (owner == null) { plugin.msg(p, "This chunk isn't claimed."); return; }
            if (!owner.equals(p.getUniqueId().toString()) && !p.hasPermission("asmp.admin")) {
                plugin.msg(p, "You don't own this claim.");
                return;
            }
            plugin.getConfig().set("claims." + key, null);
            plugin.saveConfig();
            plugin.msg(p, "Claim removed.");
        }
    }

    private boolean protectedFor(Block block, Player actor) {
        if (!plugin.enabled("claims")) return false;
        String owner = plugin.getConfig().getString("claims." + key(block.getChunk()));
        return owner != null && !owner.equals(actor.getUniqueId().toString()) && !actor.hasPermission("asmp.admin");
    }

    @EventHandler(ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        if (protectedFor(e.getBlock(), e.getPlayer())) {
            e.setCancelled(true);
            plugin.msg(e.getPlayer(), "This area is claimed by someone else.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        if (protectedFor(e.getBlock(), e.getPlayer())) {
            e.setCancelled(true);
            plugin.msg(e.getPlayer(), "This area is claimed by someone else.");
        }
    }
}
