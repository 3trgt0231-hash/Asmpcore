package me.vantamc.asmp;

import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;

/** When enabled, the module's restriction is active: nobody can enter the End. */
public final class EndToggle implements Listener {

    private final AsmpCore plugin;

    public EndToggle(AsmpCore plugin) { this.plugin = plugin; }

    @EventHandler(ignoreCancelled = true)
    public void onPortal(PlayerPortalEvent e) {
        if (!plugin.enabled("end-disabled")) return;
        if (e.getTo() == null || e.getTo().getWorld() == null) return;
        if (e.getTo().getWorld().getEnvironment() == World.Environment.THE_END) {
            e.setCancelled(true);
            plugin.msg(e.getPlayer(), "The End is currently disabled on this server.");
        }
    }
}
