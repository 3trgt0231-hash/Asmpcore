package me.vantamc.asmp;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitTask;
import java.util.function.Supplier;

/** Spawn, home and TPA. Moving or taking damage cancels a pending teleport. */
public final class Teleports implements Listener {

    private record Request(UUID from, long expires) {}

    private final AsmpCore plugin;
    private final NamespacedKey homeKey;
    private final Map<UUID, Request> requests = new HashMap<>();
    private final Map<UUID, BukkitTask> pending = new HashMap<>();

    public Teleports(AsmpCore plugin) {
        this.plugin = plugin;
        homeKey = new NamespacedKey(plugin, "home");
    }

    public void command(Player p, String name, String[] args) {
        switch (name) {
            case "setspawn" -> {
                if (!p.hasPermission("asmp.admin")) {
                    plugin.msg(p, "No permission.");
                    return;
                }
                plugin.getConfig().set("spawn-location", p.getLocation());
                plugin.saveConfig();
                plugin.msg(p, "Spawn set.");
            }
            case "spawn" -> {
                Location spawn = plugin.getConfig().getLocation("spawn-location");
                if (spawn == null) plugin.msg(p, "Spawn is not set.");
                else teleport(p, "spawn", () -> spawn);
            }
            case "sethome" -> {
                Location l = p.getLocation();
                String data = l.getWorld().getName() + ";" + l.getX() + ";" + l.getY() + ";" + l.getZ();
                p.getPersistentDataContainer().set(homeKey, PersistentDataType.STRING, data);
                plugin.msg(p, "Home set.");
            }
            case "home" -> {
                String data = p.getPersistentDataContainer().get(homeKey, PersistentDataType.STRING);
                if (data == null) {
                    plugin.msg(p, "Set a home first with /sethome.");
                    return;
                }
                String[] s = data.split(";");
                var world = plugin.getServer().getWorld(s[0]);
                if (world == null) {
                    plugin.msg(p, "Your home world is not loaded.");
                    return;
                }
                Location home = new Location(world, Double.parseDouble(s[1]),
                        Double.parseDouble(s[2]), Double.parseDouble(s[3]));
                teleport(p, "homes", () -> home);
            }
            case "tpa" -> {
                Player target = args.length == 1 ? plugin.getServer().getPlayerExact(args[0]) : null;
                if (target == null || target.equals(p)) {
                    plugin.msg(p, "Usage: /tpa (online player)");
                    return;
                }
                long expires = System.currentTimeMillis() + plugin.setting("tpa", "expire-seconds") * 1000L;
                requests.put(target.getUniqueId(), new Request(p.getUniqueId(), expires));
                plugin.msg(p, "Request sent.");
                plugin.msg(target, p.getName() + " wants to teleport to you. Type /tpaccept");
            }
            case "tpaccept" -> {
                Request r = requests.remove(p.getUniqueId());
                Player from = r == null ? null : plugin.getServer().getPlayer(r.from());
                if (from == null || System.currentTimeMillis() > r.expires()) {
                    plugin.msg(p, "No active request.");
                    return;
                }
                plugin.msg(p, "Accepted.");
                teleport(from, "tpa", () -> p.isOnline() ? p.getLocation() : null);
            }
            default -> { }
        }
    }

    private void teleport(Player p, String module, Supplier<Location> target) {
        cancel(p);
        int delay = plugin.setting(module, "delay-seconds");
        if (delay > 0) plugin.msg(p, "Teleporting in " + delay + "s. Don't move!");
        pending.put(p.getUniqueId(), plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            pending.remove(p.getUniqueId());
            Location to = target.get();
            if (to != null) p.teleportAsync(to);
        }, delay * 20L));
    }

    private boolean cancel(Player p) {
        BukkitTask task = pending.remove(p.getUniqueId());
        if (task != null) task.cancel();
        return task != null;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.hasChangedBlock() && cancel(e.getPlayer())) plugin.msg(e.getPlayer(), "Teleport cancelled.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageEvent e) {
        if (e.getEntity() instanceof Player p && cancel(p)) plugin.msg(p, "Teleport cancelled.");
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        cancel(e.getPlayer());
        requests.remove(e.getPlayer().getUniqueId());
    }
}
