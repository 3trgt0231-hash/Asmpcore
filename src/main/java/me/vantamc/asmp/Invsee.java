package me.vantamc.asmp;

import org.bukkit.entity.Player;

public final class Invsee {

    private final AsmpCore plugin;

    public Invsee(AsmpCore plugin) {
        this.plugin = plugin;
    }

    public void command(Player p, String[] args) {
        if (!p.hasPermission("asmp.admin")) {
            plugin.msg(p, "No permission.");
            return;
        }
        if (args.length != 1) {
            plugin.msg(p, "Usage: /invsee <player>");
            return;
        }
        Player target = plugin.getServer().getPlayerExact(args[0]);
        if (target == null) {
            plugin.msg(p, "That player is not online.");
            return;
        }
        p.openInventory(target.getInventory());
    }
}
