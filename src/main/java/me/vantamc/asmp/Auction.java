package me.vantamc.asmp;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Instant-buy listings, not live bidding. Listings live only in memory. */
public final class Auction {

    private record Listing(int id, UUID seller, String sellerName, ItemStack item, double price) {}

    private final AsmpCore plugin;
    private final Economy economy;
    private final List<Listing> listings = new ArrayList<>();
    private final AtomicInteger nextId = new AtomicInteger(1);

    public Auction(AsmpCore plugin, Economy economy) {
        this.plugin = plugin;
        this.economy = economy;
    }

    public void command(Player p, String name, String[] args) {
        if (args.length == 0) {
            plugin.msg(p, "Usage: /auction <sell|buy|list|orders> ...");
            return;
        }
        switch (args[0].toLowerCase()) {
            case "sell" -> {
                if (args.length < 2) { plugin.msg(p, "Usage: /auction sell <price>"); return; }
                ItemStack hand = p.getInventory().getItemInMainHand();
                if (hand.getType().isAir()) { plugin.msg(p, "Hold the item you want to list."); return; }
                double price;
                try { price = Double.parseDouble(args[1]); } catch (NumberFormatException e) { plugin.msg(p, "Not a valid price."); return; }
                if (price <= 0) { plugin.msg(p, "Price must be greater than 0."); return; }
                int id = nextId.getAndIncrement();
                listings.add(new Listing(id, p.getUniqueId(), p.getName(), hand.clone(), price));
                p.getInventory().setItemInMainHand(null);
                plugin.msg(p, "Listed as auction #" + id + " for <white>" + price + "</white>.");
            }
            case "buy" -> {
                if (args.length < 2) { plugin.msg(p, "Usage: /auction buy <id>"); return; }
                int id;
                try { id = Integer.parseInt(args[1]); } catch (NumberFormatException e) { plugin.msg(p, "Not a valid id."); return; }
                Listing found = null;
                for (Listing l : listings) if (l.id() == id) { found = l; break; }
                if (found == null) { plugin.msg(p, "That listing doesn't exist."); return; }
                if (found.seller().equals(p.getUniqueId())) { plugin.msg(p, "You can't buy your own listing."); return; }
                if (!economy.charge(p, found.price())) { plugin.msg(p, "You don't have enough money."); return; }
                p.getInventory().addItem(found.item().clone()).values()
                        .forEach(left -> p.getWorld().dropItemNaturally(p.getLocation(), left));
                listings.remove(found);
                Player seller = plugin.getServer().getPlayer(found.seller());
                if (seller != null) {
                    economy.add(seller, found.price());
                    plugin.msg(seller, "Your auction #" + id + " sold for <white>" + found.price() + "</white>.");
                } else {
                    economy.payLater(found.seller(), found.price());
                }
                plugin.msg(p, "Bought listing #" + id + ".");
            }
            case "list" -> {
                if (listings.isEmpty()) { plugin.msg(p, "No active listings."); return; }
                for (Listing l : listings) {
                    plugin.msg(p, "#" + l.id() + " " + l.item().getType() + " x" + l.item().getAmount()
                            + " - <white>" + l.price() + "</white> (" + l.sellerName() + ")");
                }
            }
            case "orders" -> {
                boolean any = false;
                for (Listing l : listings) {
                    if (l.seller().equals(p.getUniqueId())) {
                        plugin.msg(p, "#" + l.id() + " " + l.item().getType() + " x" + l.item().getAmount()
                                + " - <white>" + l.price() + "</white>");
                        any = true;
                    }
                }
                if (!any) plugin.msg(p, "You have no active listings.");
            }
            default -> plugin.msg(p, "Usage: /auction <sell|buy|list|orders> ...");
        }
    }
}
