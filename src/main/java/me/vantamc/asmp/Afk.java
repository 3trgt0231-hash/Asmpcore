package me.vantamc.asmp;

import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class Afk implements Listener {

    private final AsmpCore plugin;
    private final ConcurrentHashMap<UUID, Long> lastActive = new ConcurrentHashMap<>();
    private final Set<UUID> afk = ConcurrentHashMap.newKeySet();

    public Afk(AsmpCore plugin) {
        this.plugin = plugin;
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::check, 20L, 20L);
    }

    private void check() {
        if (!plugin.enabled("afk")) return;
        long idleMillis = plugin.setting("afk", "idle-seconds") * 1000L;
        long now = System.currentTimeMillis();
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            UUID id = p.getUniqueId();
            long idleFor = now - lastActive.getOrDefault(id, now);
            if (idleFor >= idleMillis && afk.add(id)) {
                plugin.getServer().broadcast(AsmpCore.text("<gray>" + p.getName() + " is now AFK."));
            }
        }
    }

    public void command(Player p, String name) {
        UUID id = p.getUniqueId();
        if (afk.remove(id)) {
            lastActive.put(id, System.currentTimeMillis());
            plugin.getServer().broadcast(AsmpCore.text("<gray>" + p.getName() + " is no longer AFK."));
        } else {
            afk.add(id);
            plugin.getServer().broadcast(AsmpCore.text("<gray>" + p.getName() + " is now AFK."));
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent e) {
        if (e.hasChangedBlock()) touch(e.getPlayer());
    }

    @EventHandler
    public void onChat(AsyncChatEvent e) {
        touch(e.getPlayer());
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        lastActive.put(e.getPlayer().getUniqueId(), System.currentTimeMillis());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        UUID id = e.getPlayer().getUniqueId();
        lastActive.remove(id);
        afk.remove(id);
    }

    private void touch(Player p) {
        UUID id = p.getUniqueId();
        lastActive.put(id, System.currentTimeMillis());
        if (afk.remove(id)) {
            plugin.getServer().broadcast(AsmpCore.text("<gray>" + p.getName() + " is no longer AFK."));
        }
    }
}
