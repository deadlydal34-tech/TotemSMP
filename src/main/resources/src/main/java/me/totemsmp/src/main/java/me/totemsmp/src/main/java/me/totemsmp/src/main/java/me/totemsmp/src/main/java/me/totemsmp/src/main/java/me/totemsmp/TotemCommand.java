package me.totemsmp;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TotemCommand implements CommandExecutor {

    private final TotemManager manager;

    public TotemCommand(TotemManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("totemsmp.admin")) {
            sender.sendMessage("Sirf admin ke liye.");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("list")) {
            for (TotemData d : manager.all()) {
                sender.sendMessage(d.type.title + " - " + Bukkit.getOfflinePlayer(d.owner).getName()
                        + " (" + d.cracks.size() + "/" + d.type.maxCracks() + ")");
            }
            return true;
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage("Player online nahi hai.");
                return true;
            }
            try {
                TotemType type = TotemType.valueOf(args[2].toUpperCase());
                manager.give(target, type);
                sender.sendMessage(target.getName() + " ko " + type.title + " diya.");
            } catch (IllegalArgumentException ex) {
                sender.sendMessage("Types: debt, revenge, secret, clone, last_breath, gamble, "
                        + "mirror, thief, phantom, speed, heart, god");
            }
            return true;
        }
        return false;
    }
}
