package me.vantamc.asmp;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public final class ItemBan implements Listener {

    private final AsmpCore plugin;

    public ItemBan(AsmpCore plugin) { this.plugin = plugin; }

    private Set<Material> banned() {
        Set<Material> set = ConcurrentHashMap.newKeySet();
        for (String s : plugin.getConfig().getStringList("modules.item-ban.materials")) {
            Material m = Material.matchMaterial(s);
            if (m != null) set.add(m);
        }
        return set;
    }

    public void command(Player p, String name, String[] args) {
        if (!p.hasPermission("asmp.admin")) {
            plugin.msg(p, "No permission.");
            return;
        }
        Material material;
        if (args.length > 0) {
            material = Material.matchMaterial(args[0]);
            if (material == null) {
                plugin.msg(p, "Unknown item.");
                return;
            }
        } else {
            material = p.getInventory().getItemInMainHand().getType();
            if (material.isAir()) {
                plugin.msg(p, "Hold an item, or give its name: /" + name + " <item>");
                return;
            }
        }
        List<String> list = new ArrayList<>(plugin.getConfig().getStringList("modules.item-ban.materials"));
        if (name.equals("itemban")) {
            if (!list.contains(material.name())) list.add(material.name());
            plugin.msg(p, material.name() + " is now banned (no crafting, use or pickup).");
        } else {
            list.remove(material.name());
            plugin.msg(p, material.name() + " is now allowed again.");
        }
        plugin.getConfig().set("modules.item-ban.materials", list);
        plugin.saveConfig();
    }

    @EventHandler(ignoreCancelled = true)
    public void onCraft(CraftItemEvent e) {
        if (!plugin.enabled("item-ban") || e.getRecipe().getResult() == null) return;
        if (banned().contains(e.getRecipe().getResult().getType())) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (!plugin.enabled("item-ban")) return;
        ItemStack item = e.getItem();
        if (item != null && banned().contains(item.getType())) e.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent e) {
        if (!plugin.enabled("item-ban")) return;
        if (banned().contains(e.getItem().getItemStack().getType())) e.setCancelled(true);
    }
}
