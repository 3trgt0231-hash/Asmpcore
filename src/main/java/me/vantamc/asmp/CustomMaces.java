package me.vantamc.asmp;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public final class CustomMaces implements Listener {

    private final AsmpCore plugin;
    private final NamespacedKey tag;

    private record MaceType(String id, String displayName, List<String> lore) {}

    private static final List<MaceType> TYPES = List.of(
            new MaceType("inferno", "<gradient:#ff4d00:#ffae00><bold>Inferno Mace",
                    List.of("<gray>Sets your target ablaze", "<gray>and scorches those nearby.")),
            new MaceType("frost", "<gradient:#7fdbff:#ffffff><bold>Frost Mace",
                    List.of("<gray>Freezes your target in place", "<gray>with a chilling blow.")),
            new MaceType("storm", "<gradient:#9b5de5:#f1c40f><bold>Storm Mace",
                    List.of("<gray>Calls down lightning", "<gray>and hurls foes skyward.")),
            new MaceType("venom", "<gradient:#2ecc71:#145a32><bold>Venom Mace",
                    List.of("<gray>Poisons your target", "<gray>with every strike."))
    );

    public CustomMaces(AsmpCore plugin) {
        this.plugin = plugin;
        tag = new NamespacedKey(plugin, "custom_mace");
    }

    public void command(Player p, String name, String[] args) {
        if (!p.hasPermission("asmp.admin")) { plugin.msg(p, "No permission."); return; }
        if (args.length < 1) {
            plugin.msg(p, "Usage: /mace <inferno|frost|storm|venom> [player]");
            return;
        }
        String id = args[0].toLowerCase();
        MaceType type = null;
        for (MaceType t : TYPES) if (t.id().equals(id)) { type = t; break; }
        if (type == null) {
            plugin.msg(p, "Unknown mace. Choose: inferno, frost, storm, venom.");
            return;
        }
        Player target = args.length > 1 ? plugin.getServer().getPlayerExact(args[1]) : p;
        if (target == null) { plugin.msg(p, "That player is not online."); return; }
        ItemStack mace = new ItemStack(Material.MACE);
        ItemMeta meta = mace.getItemMeta();
        meta.displayName(AsmpCore.text(type.displayName()));
        meta.lore(type.lore().stream().map(AsmpCore::text).toList());
        meta.getPersistentDataContainer().set(tag, PersistentDataType.STRING, type.id());
        mace.setItemMeta(meta);
        target.getInventory().addItem(mace).values()
                .forEach(left -> target.getWorld().dropItemNaturally(target.getLocation(), left));
        plugin.msg(p, "Gave " + target.getName() + " the " + type.id() + " mace.");
    }

    @EventHandler(ignoreCancelled = true)
    public void onHit(EntityDamageByEntityEvent e) {
        if (!plugin.enabled("custom-maces")) return;
        if (!(e.getDamager() instanceof Player p) || !(e.getEntity() instanceof LivingEntity victim)) return;
        ItemStack hand = p.getInventory().getItemInMainHand();
        if (hand.getType() != Material.MACE || !hand.hasItemMeta()) return;
        String id = hand.getItemMeta().getPersistentDataContainer().get(tag, PersistentDataType.STRING);
        if (id == null) return;
        switch (id) {
            case "inferno" -> {
                victim.setFireTicks(100);
                for (var nearby : victim.getNearbyEntities(2, 2, 2)) {
                    if (nearby instanceof LivingEntity l) l.setFireTicks(60);
                }
            }
            case "frost" -> victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 3));
            case "storm" -> {
                victim.getWorld().strikeLightningEffect(victim.getLocation());
                victim.setVelocity(victim.getVelocity().add(new Vector(0, 0.8, 0)));
            }
            case "venom" -> victim.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1));
        }
    }
}
