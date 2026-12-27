package me.vantamc.asmp;

import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class AsmpCore extends JavaPlugin {

    private Gui gui;
    private Strength strength;
    private Teleports teleports;
    private Economy economy;
    private Kits kits;
    private Warps warps;
    private Afk afk;
    private Vanish vanish;
    private Invsee invsee;
    private ItemLimits itemLimits;
    private AnchorCap anchorCap;
    private JoinKit joinKit;
    private EndToggle endToggle;
    private Moderation moderation;
    private DeathBan deathBan;
    private InvRollback invRollback;
    private ItemBan itemBan;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        gui = new Gui(this);
        strength = new Strength(this);
        teleports = new Teleports(this);
        economy = new Economy(this);
        kits = new Kits(this);
        warps = new Warps(this, teleports);
        afk = new Afk(this);
        vanish = new Vanish(this);
        invsee = new Invsee(this);
        itemLimits = new ItemLimits(this);
        anchorCap = new AnchorCap(this);
        joinKit = new JoinKit(this);
        endToggle = new EndToggle(this);
        moderation = new Moderation(this);
        deathBan = new DeathBan(this);
        invRollback = new InvRollback(this);
        itemBan = new ItemBan(this);
        getServer().getPluginManager().registerEvents(gui, this);
        getServer().getPluginManager().registerEvents(strength, this);
        getServer().getPluginManager().registerEvents(teleports, this);
        getServer().getPluginManager().registerEvents(afk, this);
        getServer().getPluginManager().registerEvents(vanish, this);
        getServer().getPluginManager().registerEvents(anchorCap, this);
        getServer().getPluginManager().registerEvents(joinKit, this);
        getServer().getPluginManager().registerEvents(endToggle, this);
        getServer().getPluginManager().registerEvents(moderation, this);
        getServer().getPluginManager().registerEvents(deathBan, this);
        getServer().getPluginManager().registerEvents(itemBan, this);
    }

    public boolean enabled(String module) {
        return getConfig().getBoolean("modules." + module + ".enabled");
    }

    public static List<String> commandsOf(String module) {
        return switch (module) {
            case "strength" -> List.of("strength", "withdraw");
            case "spawn" -> List.of("spawn", "setspawn");
            case "homes" -> List.of("home", "sethome");
            case "tpa" -> List.of("tpa", "tpaccept");
            case "economy" -> List.of("balance", "pay");
            case "kits" -> List.of("kit");
            case "warps" -> List.of("warp", "setwarp");
            case "afk" -> List.of("afk");
            case "vanish" -> List.of("vanish");
            case "invsee" -> List.of("invsee");
            case "moderation" -> List.of("mute", "unmute", "freeze", "jail", "unjail", "setjail");
            case "deathban" -> List.of("pardon");
            case "inv-rollback" -> List.of("invrollback");
            case "item-ban" -> List.of("itemban", "itemunban");
            default -> List.of();
        };
    }

    public boolean commandEnabled(String module, String command) {
        return getConfig().getBoolean("modules." + module + ".commands." + command, true);
    }

    public int setting(String module, String key) {
        return getConfig().getInt("modules." + module + "." + key);
    }

    public static Component text(String mini) {
        return MiniMessage.miniMessage().deserialize("<!italic>" + mini);
    }

    public void msg(CommandSender to, String mini) {
        to.sendMessage(text("<dark_purple><bold>VantaMc</bold></dark_purple> <gray>» <light_purple>" + mini));
    }

    private static boolean adminOnly(String command) {
        return switch (command) {
            case "setspawn", "setwarp", "vanish", "invsee",
                 "mute", "unmute", "freeze", "jail", "unjail", "setjail",
                 "pardon", "invrollback", "itemban", "itemunban" -> true;
            default -> false;
        };
    }

    private static String describe(String command) {
        return switch (command) {
            case "strength" -> "See your current strength";
            case "withdraw" -> "Turn 1 strength into a tradeable item";
            case "spawn" -> "Teleport to spawn";
            case "setspawn" -> "Set the spawn point";
            case "home" -> "Teleport to your home";
            case "sethome" -> "Set your home here";
            case "tpa" -> "Ask to teleport to a player";
            case "tpaccept" -> "Accept a teleport request";
            case "balance" -> "Check your money";
            case "pay" -> "Send money to a player";
            case "kit" -> "Claim the starter kit";
            case "warp" -> "Teleport to a warp";
            case "setwarp" -> "Create a warp here";
            case "afk" -> "Mark yourself as away";
            case "vanish" -> "Hide yourself from players";
            case "invsee" -> "Open a player's inventory";
            case "mute" -> "Stop a player from chatting";
            case "unmute" -> "Let a player chat again";
            case "freeze" -> "Stop a player from moving";
            case "jail" -> "Send a player to jail";
            case "unjail" -> "Release a player from jail";
            case "setjail" -> "Set the jail location here";
            case "pardon" -> "Remove a death-ban";
            case "invrollback" -> "Restore a player's old inventory";
            case "itemban" -> "Ban an item (no craft, use or pickup)";
            case "itemunban" -> "Allow a banned item again";
            default -> "";
        };
    }

    private void sendHelp(Player p) {
        msg(p, "<bold>Commands you can use:</bold>");
        boolean any = false;
        for (String id : getConfig().getConfigurationSection("modules").getKeys(false)) {
            if (!enabled(id)) continue;
            for (String c : commandsOf(id)) {
                if (!commandEnabled(id, c)) continue;
                if (adminOnly(c) && !p.hasPermission("asmp.admin")) continue;
                any = true;
                p.sendMessage(text("<light_purple>/" + c + "</light_purple> <gray>- " + describe(c)));
            }
        }
        if (!any) msg(p, "Nothing is available to you right now.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            msg(sender, "Players only.");
            return true;
        }
        String name = command.getName();
        if (name.equals("asmp")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("help")) {
                sendHelp(p);
            } else if (!p.hasPermission("asmp.admin")) {
                msg(p, "No permission. Try <white>/asmp help</white> to see what you can use.");
            } else {
                gui.openMain(p);
            }
            return true;
        }
        String module = switch (name) {
            case "strength", "withdraw" -> "strength";
            case "spawn", "setspawn" -> "spawn";
            case "home", "sethome" -> "homes";
            case "balance", "pay" -> "economy";
            case "kit" -> "kits";
            case "warp", "setwarp" -> "warps";
            case "afk" -> "afk";
            case "vanish" -> "vanish";
            case "invsee" -> "invsee";
            case "mute", "unmute", "freeze", "jail", "unjail", "setjail" -> "moderation";
            case "pardon" -> "deathban";
            case "invrollback" -> "inv-rollback";
            case "itemban", "itemunban" -> "item-ban";
            default -> "tpa";
        };
        if (!enabled(module)) {
            msg(p, "This feature is disabled.");
            return true;
        }
        if (!commandEnabled(module, name)) {
            msg(p, "This command is disabled.");
            return true;
        }
        switch (module) {
            case "strength" -> strength.command(p, name);
            case "economy" -> economy.command(p, name, args);
            case "kits" -> kits.command(p, name);
            case "warps" -> warps.command(p, name, args);
            case "afk" -> afk.command(p, name);
            case "vanish" -> vanish.command(p, name);
            case "invsee" -> invsee.command(p, args);
            case "moderation" -> moderation.command(p, name, args);
            case "deathban" -> deathBan.command(p, name, args);
            case "inv-rollback" -> invRollback.command(p, name, args);
            case "item-ban" -> itemBan.command(p, name, args);
            default -> teleports.command(p, name, args);
        }
        return true;
    }
}
