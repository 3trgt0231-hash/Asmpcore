package me.vantamc.asmp;

import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class Warps {

    private final AsmpCore plugin;
    private final Teleports teleports;

    public Warps(AsmpCore plugin, Teleports teleports) {
        this.plugin = plugin;
        this.teleports = teleports;
    }

    public void command(Player p, String name, String[] args) {
        if (args.length != 1) {
            plugin.msg(p, "Usage: /" + name + " <name>");
            return;
        }
        String warpName = args[0].toLowerCase();
        if (name.equals("setwarp")) {
            if (!p.hasPermission("asmp.admin")) {
                plugin.msg(p, "No permission.");
                return;
            }
            Location l = p.getLocation();
            String data = l.getWorld().getName() + ";" + l.getX() + ";" + l.getY() + ";" + l.getZ();
            plugin.getConfig().set("warp-points." + warpName, data);
            plugin.saveConfig();
            plugin.msg(p, "Warp <white>" + warpName + "</white> set.");
            return;
        }
        ConfigurationSection points = plugin.getConfig().getConfigurationSection("warp-points");
        String data = points == null ? null : points.getString(warpName);
        if (data == null) {
            plugin.msg(p, "That warp does not exist.");
            return;
        }
        String[] s = data.split(";");
        var world = plugin.getServer().getWorld(s[0]);
        if (world == null) {
            plugin.msg(p, "That warp's world is not loaded.");
            return;
        }
        Location target = new Location(world, Double.parseDouble(s[1]),
                Double.parseDouble(s[2]), Double.parseDouble(s[3]));
        teleports.teleport(p, "warps", () -> target);
    }
}
