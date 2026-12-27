package me.vantamc.asmp;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public final class Moderation implements Listener {

    private final AsmpCore plugin;
    private final Map<UUID, Long> mutedUntil = new ConcurrentHashMap<>();
    private final Set<UUID> frozen = ConcurrentHashMap.newKeySet();

    public Moderation(AsmpCore plugin) { this.plugin = plugin; }

    public void command(Player p, String name, String[] args) {
        if (!p.hasPermission("asmp.admin")) {
            plugin.msg(p, "No permission.");
            return;
        }
        switch (name) {
            case "mute" -> {
                Player target = target(p, args);
                if (target == null) return;
                long minutes = args.length > 1 ? parseLong(args[1]) : 0;
                long until = minutes <= 0 ? Long.MAX_VALUE : System.currentTimeMillis() + minutes * 60_000L;
                mutedUntil.put(target.getUniqueId(), until);
                plugin.msg(p, target.getName() + " has been muted" + (minutes > 0 ? " for " + minutes + " minute(s)." : " permanently."));
                plugin.msg(target, "You have been muted.");
            }
            case "unmute" -> {
                Player target = target(p, args);
                if (target == null) return;
                mutedUntil.remove(target.getUniqueId());
                plugin.msg(p, target.getName() + " has been unmuted.");
            }
            case "freeze" -> {
                Player target = target(p, args);
                if (target == null) return;
                if (!frozen.add(target.getUniqueId())) {
                    frozen.remove(target.getUniqueId());
                    plugin.msg(p, target.getName() + " has been unfrozen.");
                    plugin.msg(target, "You can move again.");
                } else {
                    plugin.msg(p, target.getName() + " has been frozen.");
                    plugin.msg(target, "You have been frozen by an admin. Do not log out.");
                }
            }
            case "setjail" -> {
                Location l = p.getLocation();
                String data = l.getWorld().getName() + ";" + l.getX() + ";" + l.getY() + ";" + l.getZ();
                plugin.getConfig().set("modules.moderation.jail-point", data);
                plugin.saveConfig();
                plugin.msg(p, "Jail point set here.");
            }
            case "jail" -> {
                Player target = target(p, args);
                if (target == null) return;
                Location jail = jailLocation();
                if (jail == null) {
                    plugin.msg(p, "Set a jail point first with /setjail.");
                    return;
                }
                target.teleport(jail);
                frozen.add(target.getUniqueId());
                plugin.msg(p, target.getName() + " has been jailed.");
                plugin.msg(target, "You have been jailed.");
            }
            case "unjail" -> {
                Player target = target(p, args);
                if (target == null) return;
                frozen.remove(target.getUniqueId());
                plugin.msg(p, target.getName() + " has been released.");
                plugin.msg(target, "You have been released from jail.");
            }
        }
    }

    private Location jailLocation() {
        String data = plugin.getConfig().getString("modules.moderation.jail-point");
        if (data == null) return null;
        String[] s = data.split(";");
        var world = plugin.getServer().getWorld(s[0]);
        if (world == null) return null;
        return new Location(world, Double.parseDouble(s[1]), Double.parseDouble(s[2]), Double.parseDouble(s[3]));
    }

    private Player target(Player p, String[] args) {
        if (args.length < 1) {
            plugin.msg(p, "Specify a player.");
            return null;
        }
        Player target = plugin.getServer().getPlayerExact(args[0]);
        if (target == null) plugin.msg(p, "That player is not online.");
        return target;
    }

    private long parseLong(String s) {
        try { return Long.parseLong(s); } catch (NumberFormatException e) { return 0; }
    }

    public boolean isMuted(Player p) {
        Long until = mutedUntil.get(p.getUniqueId());
        if (until == null) return false;
        if (until < System.currentTimeMillis()) {
            mutedUntil.remove(p.getUniqueId());
            return false;
        }
        return true;
    }

    @EventHandler(ignoreCancelled = true)
    public void onChat(AsyncChatEvent e) {
        if (isMuted(e.getPlayer())) {
            e.setCancelled(true);
            plugin.msg(e.getPlayer(), "You are muted.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onMove(PlayerMoveEvent e) {
        if (e.hasChangedBlock() && frozen.contains(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
        }
    }
}
