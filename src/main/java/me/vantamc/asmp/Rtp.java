package me.vantamc.asmp;

import java.util.Random;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public final class Rtp {

    private final AsmpCore plugin;
    private final Teleports teleports;

    public Rtp(AsmpCore plugin, Teleports teleports) {
        this.plugin = plugin;
        this.teleports = teleports;
    }

    public void command(Player p, String name) {
        int radius = Math.max(50, plugin.getConfig().getInt("modules.rtp.radius", 1000));
        World world = p.getWorld();
        Location center = world.getSpawnLocation();
        Random random = new Random();
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = random.nextDouble() * radius;
        int x = (int) (center.getX() + Math.cos(angle) * distance);
        int z = (int) (center.getZ() + Math.sin(angle) * distance);
        int y = world.getHighestBlockYAt(x, z) + 1;
        Location target = new Location(world, x + 0.5, y, z + 0.5);
        plugin.msg(p, "Finding a spot...");
        teleports.teleport(p, "rtp", () -> target);
    }
}
