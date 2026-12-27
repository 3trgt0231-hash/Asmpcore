package me.vantamc.asmp;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

/** Purple admin menu. Uses single taps only, so Bedrock players can use it too. */
public final class Gui implements Listener {

    private final AsmpCore plugin;

    public Gui(AsmpCore plugin) { this.plugin = plugin; }

    private static final class Menu implements InventoryHolder {
        final String module; // null = main page
        final List<String> keys = new ArrayList<>();
        Inventory inventory;
        Menu(String module) { this.module = module; }
        @Override public Inventory getInventory() { return inventory; }
    }

    private Menu create(String module, String title) {
        Menu menu = new Menu(module);
        menu.inventory = Bukkit.createInventory(menu, 54, AsmpCore.text(title));
        ItemStack pane = item(Material.PURPLE_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 54; i++) {
            if (i < 9 || i >= 45 || i % 9 == 0 || i % 9 == 8) menu.inventory.setItem(i, pane);
        }
        return menu;
    }

    private static ItemStack item(Material material, String name, String... lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        meta.displayName(AsmpCore.text(name));
        meta.lore(java.util.Arrays.stream(lore).map(AsmpCore::text).toList());
        stack.setItemMeta(meta);
        return stack;
    }

    public void openMain(Player p) {
        Menu menu = create(null, "<gradient:#7b2ff7:#f107a3><bold>AsmpCore Modules");
        int slot = 10;
        for (String id : plugin.getConfig().getConfigurationSection("modules").getKeys(false)) {
            menu.keys.add(id);
            Material icon = switch (id) {
                case "strength" -> Material.NETHERITE_SWORD;
                case "spawn" -> Material.BEACON;
                case "homes" -> Material.PURPLE_BED;
                case "tpa" -> Material.ENDER_PEARL;
                case "economy" -> Material.EMERALD;
                case "kits" -> Material.CHEST;
                case "warps" -> Material.COMPASS;
                case "afk" -> Material.CLOCK;
                case "vanish" -> Material.POTION;
                case "invsee" -> Material.ENDER_CHEST;
                case "item-limits" -> Material.HOPPER;
                case "anchor-cap" -> Material.RESPAWN_ANCHOR;
                case "join-kit" -> Material.CHEST;
                case "end-disabled" -> Material.BARRIER;
                case "moderation" -> Material.IRON_BARS;
                case "deathban" -> Material.WITHER_SKELETON_SKULL;
                case "inv-rollback" -> Material.RECOVERY_COMPASS;
                case "item-ban" -> Material.TRIPWIRE_HOOK;
                case "teams" -> Material.WHITE_BANNER;
                case "claims" -> Material.GOLDEN_SHOVEL;
                case "daily" -> Material.SUNFLOWER;
                case "shop" -> Material.EMERALD_BLOCK;
                case "sell" -> Material.GOLD_INGOT;
                case "rtp" -> Material.ENDER_EYE;
                case "bounty" -> Material.TARGET;
                case "auction" -> Material.ANVIL;
                case "custom-maces" -> Material.MACE;
                default -> Material.AMETHYST_SHARD;
            };
            Material chosen = Material.matchMaterial(
                    plugin.getConfig().getString("modules." + id + ".icon", icon.name()));
            if (chosen != null && chosen.isItem() && !chosen.isAir()) icon = chosen;
            List<String> lore = new ArrayList<>();
            lore.add(plugin.enabled(id) ? "<green>● Enabled" : "<red>● Disabled");
            for (String c : AsmpCore.commandsOf(id)) {
                lore.add((plugin.commandEnabled(id, c) ? "<green>/" : "<red>/") + c);
            }
            lore.add("<gray>Tap to manage");
            menu.inventory.setItem(slot++, item(icon, "<light_purple><bold>" + id.toUpperCase(),
                    lore.toArray(String[]::new)));
        }
        p.openInventory(menu.inventory);
    }

    private void openModule(Player p, String id) {
        Menu menu = create(id, "<dark_purple><bold>" + id.toUpperCase() + " Settings");
        ConfigurationSection section = plugin.getConfig().getConfigurationSection("modules." + id);
        boolean on = plugin.enabled(id);
        menu.inventory.setItem(4, item(on ? Material.LIME_DYE : Material.GRAY_DYE,
                on ? "<green><bold>ENABLED" : "<red><bold>DISABLED", "<gray>Tap to toggle"));
        int row = 1;
        for (String key : section.getKeys(false)) {
            if (key.equals("enabled") || key.equals("commands") || key.equals("icon")) continue;
            menu.keys.add(key);
            int base = row * 9;
            Object value = section.get(key);
            menu.inventory.setItem(base + 4, item(Material.AMETHYST_SHARD,
                    "<light_purple>" + key, "<white>Value: " + value));
            if (value instanceof Boolean) {
                menu.inventory.setItem(base + 6, item(Material.LEVER, "<yellow>Toggle"));
            } else {
                menu.inventory.setItem(base + 2, item(Material.RED_CONCRETE, "<red>-1"));
                menu.inventory.setItem(base + 6, item(Material.LIME_CONCRETE, "<green>+1"));
            }
            row++;
        }
        menu.inventory.setItem(47, item(Material.COMMAND_BLOCK, "<light_purple><bold>Commands",
                "<gray>Enable or disable commands"));
        menu.inventory.setItem(49, item(Material.ARROW, "<light_purple>Back"));
        menu.inventory.setItem(51, item(Material.ITEM_FRAME, "<light_purple><bold>Change Icon",
                "<gray>Hold an item, then tap"));
        p.openInventory(menu.inventory);
    }

    private void openCommands(Player p, String id) {
        Menu menu = create("commands:" + id, "<dark_purple><bold>" + id.toUpperCase() + " Commands");
        int slot = 20;
        for (String c : AsmpCore.commandsOf(id)) {
            menu.keys.add(c);
            boolean on = plugin.commandEnabled(id, c);
            menu.inventory.setItem(slot, item(on ? Material.LIME_DYE : Material.GRAY_DYE,
                    "<light_purple><bold>/" + c, on ? "<green>Enabled" : "<red>Disabled",
                    "<gray>Tap to toggle"));
            slot += 2;
        }
        menu.inventory.setItem(49, item(Material.ARROW, "<light_purple>Back"));
        p.openInventory(menu.inventory);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getView().getTopInventory().getHolder() instanceof Menu menu)) return;
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player p) || !p.hasPermission("asmp.admin")) return;
        if (e.getClickedInventory() != menu.inventory) return;
        int slot = e.getSlot();
        // Reopen on the next tick: inventories must not be swapped inside the click event.
        Runnable next;
        if (menu.module == null) {
            int index = slot - 10;
            if (index < 0 || index >= menu.keys.size()) return;
            String id = menu.keys.get(index);
            next = () -> openModule(p, id);
        } else if (menu.module.startsWith("commands:")) {
            String id = menu.module.substring("commands:".length());
            if (slot == 49) {
                next = () -> openModule(p, id);
            } else {
                int index = (slot - 20) / 2;
                if (slot < 20 || slot % 2 != 0 || index >= menu.keys.size()) return;
                String command = menu.keys.get(index);
                plugin.getConfig().set("modules." + id + ".commands." + command,
                        !plugin.commandEnabled(id, command));
                plugin.saveConfig();
                next = () -> openCommands(p, id);
            }
        } else if (slot == 49) {
            next = () -> openMain(p);
        } else if (slot == 47) {
            next = () -> openCommands(p, menu.module);
        } else {
            String path = "modules." + menu.module + ".";
            if (slot == 51) {
                Material held = p.getInventory().getItemInMainHand().getType();
                if (held.isAir()) {
                    plugin.msg(p, "Hold an item in your hand first, then tap this button.");
                    return;
                }
                plugin.getConfig().set(path + "icon", held.name());
                plugin.msg(p, "Icon updated to <white>" + held.name());
            } else if (slot == 4) {
                boolean now = !plugin.enabled(menu.module);
                plugin.getConfig().set(path + "enabled", now);
                plugin.msg(p, menu.module + " is now <white>" + (now ? "ENABLED" : "DISABLED"));
            } else {
                int index = slot / 9 - 1;
                int column = slot % 9;
                if (index < 0 || index >= menu.keys.size()) return;
                if (column != 2 && column != 6) {
                    plugin.msg(p, "Tap the red block (-1) or the green block (+1) next to the value.");
                    return;
                }
                String key = path + menu.keys.get(index);
                Object value = plugin.getConfig().get(key);
                if (value instanceof Boolean b) {
                    if (column != 6) return;
                    plugin.getConfig().set(key, !b);
                    plugin.msg(p, menu.keys.get(index) + " is now <white>" + !b);
                } else {
                    int before = plugin.getConfig().getInt(key);
                    int changed = before + (column == 6 ? 1 : -1);
                    if (!key.endsWith("min-strength")) changed = Math.max(0, changed);
                    else changed = Math.min(0, changed);
                    plugin.getConfig().set(key, changed);
                    if (changed == before) {
                        plugin.msg(p, menu.keys.get(index) + " is already at its limit (<white>" + changed + "</white>).");
                    } else {
                        plugin.msg(p, menu.keys.get(index) + " is now <white>" + changed);
                    }
                }
            }
            plugin.saveConfig();
            next = () -> openModule(p, menu.module);
        }
        plugin.getServer().getScheduler().runTask(plugin, next);
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getView().getTopInventory().getHolder() instanceof Menu) e.setCancelled(true);
    }
}
