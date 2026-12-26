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

    @Override
    public void onEnable() {
        saveDefaultConfig();
        gui = new Gui(this);
        strength = new Strength(this);
        teleports = new Teleports(this);
        getServer().getPluginManager().registerEvents(gui, this);
        getServer().getPluginManager().registerEvents(strength, this);
        getServer().getPluginManager().registerEvents(teleports, this);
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

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            msg(sender, "Players only.");
            return true;
        }
        String name = command.getName();
        if (name.equals("asmp")) {
            if (!p.hasPermission("asmp.admin")) msg(p, "No permission.");
            else gui.openMain(p);
            return true;
        }
        String module = switch (name) {
            case "strength", "withdraw" -> "strength";
            case "spawn", "setspawn" -> "spawn";
            case "home", "sethome" -> "homes";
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
        if (module.equals("strength")) strength.command(p, name);
        else teleports.command(p, name, args);
        return true;
    }
}
