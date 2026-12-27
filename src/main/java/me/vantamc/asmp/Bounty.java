package me.vantamc.asmp;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

/** Bounties live only in memory, so they reset on a server restart. */
public final class Bounty implements Listener {

    private final AsmpCore plugin;
    private final Economy economy;
    private final Map<UUID, Double> bounties = new ConcurrentHashMap<>();

    public Bounty(AsmpCore plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;
    }

    public void command(Player p, String name, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("list")) {
            if (bounties.isEmpty()) { plugin.msg(p, "No active bounties."); return; }
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<UUID, Double> e : bounties.entrySet()) {
                var offline = plugin.getServer().getOfflinePlayer(e.getKey());
                sb.append(offline.getName()).append(": ").append(e.getValue()).append("  ");
            }
            plugin.msg(p, sb.toString());
            return;
        }
        if (args.length < 2) { plugin.msg(p, "Usage: /bounty <player> <amount>"); return; }
        Player target = plugin.getServer().getPlayerExact(args[0]);
        if (target == null || target.equals(p)) { plugin.msg(p, "That player is not online."); return; }
        double amount;
        try { amount = Double.parseDouble(args[1]); } catch (NumberFormatException e) { plugin.msg(p, "Not a valid amount."); return; }
        if (amount <= 0 || !economy.charge(p, amount)) { plugin.msg(p, "You don't have enough money."); return; }
        bounties.merge(target.getUniqueId(), amount, Double::sum);
        plugin.getServer().broadcast(AsmpCore.text("<gray>A bounty of <white>" + amount + "</white> was placed on " + target.getName() + "."));
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (!plugin.enabled("bounty")) return;
        Double amount = bounties.remove(e.getEntity().getUniqueId());
        if (amount == null) return;
        Player killer = e.getEntity().getKiller();
        if (killer != null) {
            economy.add(killer, amount);
            plugin.msg(killer, "You collected a bounty of <white>" + amount + "</white>!");
        }
    }
}
