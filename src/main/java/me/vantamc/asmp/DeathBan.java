package me.vantamc.asmp;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerDeathEvent;

/** Bans resets on server restart, since there's no database here yet. */
public final class DeathBan implements Listener {

    private final AsmpCore plugin;
    private final Map<UUID, Long> bannedUntil = new ConcurrentHashMap<>();

    public DeathBan(AsmpCore plugin) { this.plugin = plugin; }

    public void command(Player p, String name, String[] args) {
        if (!p.hasPermission("asmp.admin")) {
            plugin.msg(p, "No permission.");
            return;
        }
        if (args.length < 1) {
            plugin.msg(p, "Usage: /pardon <player>");
            return;
        }
        UUID id = plugin.getServer().getOfflinePlayer(args[0]).getUniqueId();
        bannedUntil.remove(id);
        plugin.msg(p, args[0] + " has been pardoned.");
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (!plugin.enabled("deathban")) return;
        Player p = e.getEntity();
        int minutes = plugin.getConfig().getInt("modules.deathban.ban-minutes", 0);
        long until = minutes <= 0 ? Long.MAX_VALUE : System.currentTimeMillis() + minutes * 60_000L;
        bannedUntil.put(p.getUniqueId(), until);
    }

    @EventHandler
    public void onPreLogin(AsyncPlayerPreLoginEvent e) {
        Long until = bannedUntil.get(e.getUniqueId());
        if (until == null) return;
        if (until < System.currentTimeMillis()) {
            bannedUntil.remove(e.getUniqueId());
            return;
        }
        String remaining = until == Long.MAX_VALUE ? "permanently"
                : "for " + ((until - System.currentTimeMillis()) / 60_000 + 1) + " more minute(s)";
        e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER,
                AsmpCore.text("<red>You died and are banned " + remaining + "."));
    }
}
