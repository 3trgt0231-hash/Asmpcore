package me.vantamc.asmp;

import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;

public final class AnchorCap implements Listener {

    private final AsmpCore plugin;

    public AnchorCap(AsmpCore plugin) { this.plugin = plugin; }

    @EventHandler(ignoreCancelled = true)
    public void onAnchorExplode(BlockExplodeEvent e) {
        if (!plugin.enabled("anchor-cap") || e.getBlock().getType() != Material.RESPAWN_ANCHOR) return;
        if (!plugin.getConfig().getBoolean("modules.anchor-cap.allow-block-damage", false)) {
            e.blockList().clear();
        }
    }
}
