package me.vantamc.asmp;

import java.util.UUID;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.persistence.PersistentDataType;

public final class Economy implements Listener {

    private final AsmpCore plugin;
    private final NamespacedKey key;

    public Economy(AsmpCore plugin) {
        this.plugin = plugin;
        key = new NamespacedKey(plugin, "balance");
    }

    public double get(Player p) {
        double fallback = plugin.setting("economy", "starting-balance");
        return p.getPersistentDataContainer().getOrDefault(key, PersistentDataType.DOUBLE, fallback);
    }

    private void set(Player p, double value) {
        p.getPersistentDataContainer().set(key, PersistentDataType.DOUBLE, value);
    }

    public void add(Player p, double amount) {
        set(p, get(p) + amount);
    }

    public boolean charge(Player p, double amount) {
        if (get(p) < amount) return false;
        set(p, get(p) - amount);
        return true;
    }

    /** Pays a possibly-offline player; if they're not online, it's credited the next time they join. */
    public void payLater(UUID id, double amount) {
        Player online = plugin.getServer().getPlayer(id);
        if (online != null) {
            add(online, amount);
            return;
        }
        double pending = plugin.getConfig().getDouble("pending-payouts." + id, 0);
        plugin.getConfig().set("pending-payouts." + id, pending + amount);
        plugin.saveConfig();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        String path = "pending-payouts." + e.getPlayer().getUniqueId();
        double pending = plugin.getConfig().getDouble(path, 0);
        if (pending > 0) {
            add(e.getPlayer(), pending);
            plugin.getConfig().set(path, null);
            plugin.saveConfig();
            plugin.msg(e.getPlayer(), "You received <white>" + pending + "</white> from a sale while you were offline.");
        }
    }

    public void command(Player p, String name, String[] args) {
        if (name.equals("balance")) {
            plugin.msg(p, "Your balance: <white>" + get(p));
            return;
        }
        if (args.length != 2) {
            plugin.msg(p, "Usage: /pay <player> <amount>");
            return;
        }
        Player target = plugin.getServer().getPlayerExact(args[0]);
        if (target == null || target.equals(p)) {
            plugin.msg(p, "That player is not online.");
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            plugin.msg(p, "That is not a valid amount.");
            return;
        }
        if (amount <= 0) {
            plugin.msg(p, "The amount must be greater than 0.");
            return;
        }
        if (!charge(p, amount)) {
            plugin.msg(p, "You don't have enough money.");
            return;
        }
        add(target, amount);
        plugin.msg(p, "Paid <white>" + amount + "</white> to " + target.getName() + ".");
        plugin.msg(target, p.getName() + " paid you <white>" + amount + "</white>.");
    }
}
