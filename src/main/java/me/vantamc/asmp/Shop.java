package me.vantamc.asmp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class Shop implements Listener {

    private final AsmpCore plugin;
    private final Economy economy;

    public Shop(AsmpCore plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;
    }

    private record Entry(Material material, double price) {}

    private static final class Menu implements InventoryHolder {
        final List<Entry> entries = new ArrayList<>();
        Inventory inventory;
        @Override public Inventory getInventory() { return inventory; }
    }

    public void command(Player p, String name) {
        Menu menu = new Menu();
        menu.inventory = Bukkit.createInventory(menu, 54, AsmpCore.text("<dark_purple><bold>Shop"));
        int slot = 0;
        for (String entry : plugin.getConfig().getStringList("modules.shop.items")) {
            String[] parts = entry.split(":");
            Material material = Material.matchMaterial(parts[0]);
            if (material == null || parts.length < 2 || slot >= 54) continue;
            double price = Double.parseDouble(parts[1]);
            menu.entries.add(new Entry(material, price));
            ItemStack stack = new ItemStack(material);
            ItemMeta meta = stack.getItemMeta();
            meta.displayName(AsmpCore.text("<light_purple>" + material.name()));
            meta.lore(List.of(AsmpCore.text("<gray>Price: <white>" + price), AsmpCore.text("<gray>Tap to buy 1")));
            stack.setItemMeta(meta);
            menu.inventory.setItem(slot++, stack);
        }
        p.openInventory(menu.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Menu menu)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p)) return;
        if (e.getClickedInventory() != menu.inventory) return;
        int slot = e.getSlot();
        if (slot < 0 || slot >= menu.entries.size()) return;
        Entry entry = menu.entries.get(slot);
        if (!economy.charge(p, entry.price())) {
            plugin.msg(p, "You don't have enough money.");
            return;
        }
        p.getInventory().addItem(new ItemStack(entry.material())).values()
                .forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
        plugin.msg(p, "Bought 1 " + entry.material() + " for <white>" + entry.price() + "</white>.");
    }
}
