package me.vantamc.asmp;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class Teams {

    private final AsmpCore plugin;

    public Teams(AsmpCore plugin) { this.plugin = plugin; }

    private String teamOf(Player p) {
        ConfigurationSection teams = plugin.getConfig().getConfigurationSection("teams");
        if (teams == null) return null;
        for (String teamName : teams.getKeys(false)) {
            if (teams.getStringList(teamName + ".members").contains(p.getUniqueId().toString())) return teamName;
        }
        return null;
    }

    public void command(Player p, String[] args) {
        if (args.length == 0) {
            plugin.msg(p, "Usage: /team <create|join|leave|list|who> [name]");
            return;
        }
        switch (args[0].toLowerCase()) {
            case "create" -> {
                if (args.length < 2) { plugin.msg(p, "Usage: /team create <name>"); return; }
                String teamName = args[1].toLowerCase();
                if (teamOf(p) != null) { plugin.msg(p, "Leave your current team first."); return; }
                if (plugin.getConfig().contains("teams." + teamName)) { plugin.msg(p, "That team name is taken."); return; }
                List<String> members = new ArrayList<>();
                members.add(p.getUniqueId().toString());
                plugin.getConfig().set("teams." + teamName + ".members", members);
                plugin.saveConfig();
                plugin.msg(p, "Team <white>" + teamName + "</white> created.");
            }
            case "join" -> {
                if (args.length < 2) { plugin.msg(p, "Usage: /team join <name>"); return; }
                String teamName = args[1].toLowerCase();
                if (!plugin.getConfig().contains("teams." + teamName)) { plugin.msg(p, "That team doesn't exist."); return; }
                if (teamOf(p) != null) { plugin.msg(p, "Leave your current team first."); return; }
                List<String> members = new ArrayList<>(plugin.getConfig().getStringList("teams." + teamName + ".members"));
                members.add(p.getUniqueId().toString());
                plugin.getConfig().set("teams." + teamName + ".members", members);
                plugin.saveConfig();
                plugin.msg(p, "Joined team <white>" + teamName + "</white>.");
            }
            case "leave" -> {
                String teamName = teamOf(p);
                if (teamName == null) { plugin.msg(p, "You are not in a team."); return; }
                List<String> members = new ArrayList<>(plugin.getConfig().getStringList("teams." + teamName + ".members"));
                members.remove(p.getUniqueId().toString());
                if (members.isEmpty()) plugin.getConfig().set("teams." + teamName, null);
                else plugin.getConfig().set("teams." + teamName + ".members", members);
                plugin.saveConfig();
                plugin.msg(p, "Left your team.");
            }
            case "list" -> {
                ConfigurationSection teams = plugin.getConfig().getConfigurationSection("teams");
                if (teams == null || teams.getKeys(false).isEmpty()) { plugin.msg(p, "No teams exist yet."); return; }
                plugin.msg(p, "Teams: <white>" + String.join(", ", teams.getKeys(false)));
            }
            case "who" -> {
                String teamName = args.length > 1 ? args[1].toLowerCase() : teamOf(p);
                if (teamName == null || !plugin.getConfig().contains("teams." + teamName)) { plugin.msg(p, "Team not found."); return; }
                List<String> names = new ArrayList<>();
                for (String id : plugin.getConfig().getStringList("teams." + teamName + ".members")) {
                    var offline = plugin.getServer().getOfflinePlayer(UUID.fromString(id));
                    names.add(offline.getName() == null ? id : offline.getName());
                }
                plugin.msg(p, teamName + ": <white>" + String.join(", ", names));
            }
            default -> plugin.msg(p, "Usage: /team <create|join|leave|list|who> [name]");
        }
    }
}
