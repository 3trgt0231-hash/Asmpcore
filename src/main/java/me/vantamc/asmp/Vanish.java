package me.vantamc.asmp;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class Vanish implements Listener {

    private final AsmpCore plugin;
    private final Set<UUID> vanished = ConcurrentHashMap.newKeySet();

    public Vanish(AsmpCore plugin) {
        this.plugin = plugin;
    }

    public void command(Player p, String name) {
        if (!p.hasPermission("asmp.admin")) {
            plugin.msg(p, "No permission.");
            return;
        }
        if (vanished.remove(p.getUniqueId())) {
            for (Player viewer : plugin.getServer().getOnlinePlayers()) viewer.showPlayer(plugin, p);
            plugin.msg(p, "You are now <white>visible</white>.");
        } else {
            vanished.add(p.getUniqueId());
            for (Player viewer : plugin.getServer().getOnlinePlayers()) viewer.hidePlayer(plugin, p);
            plugin.msg(p, "You are now <white>vanished</white>.");
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        for (UUID id : vanished) {
            Player hidden = plugin.getServer().getPlayer(id);
            if (hidden != null) e.getPlayer().hidePlayer(plugin, hidden);
        }
    }
}
