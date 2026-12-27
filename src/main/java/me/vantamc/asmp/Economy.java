package me.vantamc.asmp;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

public final class Economy {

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
        if (get(p) < amount) {
            plugin.msg(p, "You don't have enough money.");
            return;
        }
        set(p, get(p) - amount);
        set(target, get(target) + amount);
        plugin.msg(p, "Paid <white>" + amount + "</white> to " + target.getName() + ".");
        plugin.msg(target, p.getName() + " paid you <white>" + amount + "</white>.");
    }
}
