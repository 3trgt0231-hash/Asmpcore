package me.vantamc.asmp;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public final class Strength implements Listener {

    private final AsmpCore plugin;
    private final NamespacedKey level;
    private final NamespacedKey token;

    public Strength(AsmpCore plugin) {
        this.plugin = plugin;
        level = new NamespacedKey(plugin, "strength");
        token = new NamespacedKey(plugin, "strength_item");
    }

    private int get(Player p) {
        return p.getPersistentDataContainer().getOrDefault(level, PersistentDataType.INTEGER, 0);
    }

    private void set(Player p, int value) {
        p.getPersistentDataContainer().set(level, PersistentDataType.INTEGER, value);
    }

    private int max() { return plugin.setting("strength", "max-strength"); }
    private int min() { return plugin.setting("strength", "min-strength"); }

    private ItemStack strengthItem() {
        ItemStack stack = new ItemStack(Material.AMETHYST_SHARD);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(AsmpCore.text("<gradient:#7b2ff7:#f107a3><bold>Strength Shard"));
        meta.lore(List.of(AsmpCore.text("<gray>Use to gain +1 strength")));
        meta.getPersistentDataContainer().set(token, PersistentDataType.BYTE, (byte) 1);
        stack.setItemMeta(meta);
        return stack;
    }

    private void give(Player p) {
        p.getInventory().addItem(strengthItem()).values()
                .forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
    }

    public void command(Player p, String name) {
        if (name.equals("strength")) {
            plugin.msg(p, "Your strength: <white>" + get(p));
        } else if (!plugin.getConfig().getBoolean("modules.strength.withdraw-allowed")) {
            plugin.msg(p, "Withdraw is disabled.");
        } else if (get(p) <= 0) {
            plugin.msg(p, "You have no strength to withdraw.");
        } else {
            set(p, get(p) - 1);
            give(p);
            plugin.msg(p, "Withdrew 1 strength.");
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (!plugin.enabled("strength")) return;
        Player victim = e.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;
        // At the minimum nothing moves, so strength cannot be farmed.
        if (get(victim) <= min()) return;
        set(victim, get(victim) - 1);
        plugin.msg(victim, "You lost 1 strength. Now: <white>" + get(victim));
        if (get(killer) < max()) {
            set(killer, get(killer) + 1);
            plugin.msg(killer, "You gained 1 strength. Now: <white>" + get(killer));
        } else {
            victim.getWorld().dropItemNaturally(victim.getLocation(), strengthItem());
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent e) {
        if (!plugin.enabled("strength") || !(e.getDamager() instanceof Player p)) return;
        double bonus = get(p) * plugin.setting("strength", "damage-percent-per-level") / 100.0;
        e.setDamage(e.getDamage() * Math.max(0, 1 + bonus));
    }

    @EventHandler
    public void onUse(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        ItemStack stack = e.getItem();
        if (stack == null || !stack.hasItemMeta()
                || !stack.getItemMeta().getPersistentDataContainer().has(token, PersistentDataType.BYTE)) return;
        e.setCancelled(true);
        Player p = e.getPlayer();
        if (!plugin.enabled("strength")) return;
        if (get(p) >= max()) {
            plugin.msg(p, "You are already at max strength.");
            return;
        }
        set(p, get(p) + 1);
        stack.setAmount(stack.getAmount() - 1);
        plugin.msg(p, "Strength: <white>" + get(p));
    }
}
