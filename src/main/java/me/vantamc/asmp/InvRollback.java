package me.vantamc.asmp;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Snapshots live only in memory, so they're lost on a restart. */
public final class InvRollback {

    private final AsmpCore plugin;
    private final Map<UUID, Deque<ItemStack[]>> snapshots = new ConcurrentHashMap<>();

    public InvRollback(AsmpCore plugin) {
        this.plugin = plugin;
        int seconds = Math.max(30, plugin.getConfig().getInt("modules.inv-rollback.snapshot-seconds", 300));
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::snapshot, 20L * seconds, 20L * seconds);
    }

    private void snapshot() {
        if (!plugin.enabled("inv-rollback")) return;
        int keep = Math.max(1, plugin.getConfig().getInt("modules.inv-rollback.keep", 6));
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            Deque<ItemStack[]> deque = snapshots.computeIfAbsent(p.getUniqueId(), k -> new ArrayDeque<>());
            ItemStack[] source = p.getInventory().getContents();
            ItemStack[] clone = new ItemStack[source.length];
            for (int i = 0; i < source.length; i++) clone[i] = source[i] == null ? null : source[i].clone();
            deque.addFirst(clone);
            while (deque.size() > keep) deque.removeLast();
        }
    }

    public void command(Player p, String name, String[] args) {
        if (!p.hasPermission("asmp.admin")) {
            plugin.msg(p, "No permission.");
            return;
        }
        if (args.length < 2) {
            plugin.msg(p, "Usage: /invrollback <player> <snapshot number, 1 = most recent>");
            return;
        }
        Player target = plugin.getServer().getPlayerExact(args[0]);
        if (target == null) {
            plugin.msg(p, "That player is not online.");
            return;
        }
        int index;
        try {
            index = Integer.parseInt(args[1]) - 1;
        } catch (NumberFormatException e) {
            plugin.msg(p, "That is not a number.");
            return;
        }
        Deque<ItemStack[]> deque = snapshots.get(target.getUniqueId());
        if (deque == null || index < 0 || index >= deque.size()) {
            plugin.msg(p, "No snapshot at that number. This player has " + (deque == null ? 0 : deque.size()) + " saved.");
            return;
        }
        int i = 0;
        for (ItemStack[] snap : deque) {
            if (i++ == index) {
                target.getInventory().setContents(snap);
                plugin.msg(p, "Restored " + target.getName() + "'s inventory.");
                plugin.msg(target, "Your inventory was restored by an admin.");
                return;
            }
        }
    }
}
