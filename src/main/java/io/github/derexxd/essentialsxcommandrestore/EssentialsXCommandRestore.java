package io.github.derexxd.essentialsxcommandrestore;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class EssentialsXCommandRestore extends JavaPlugin implements Listener {

    private List<String> commands;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        commands = getConfig().getStringList("commands");
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        Bukkit.getScheduler().runTaskLater(this, this::restoreCommands, 2L);
    }

    private void restoreCommands() {
        Map<String, Command> knownCommands = Bukkit.getCommandMap().getKnownCommands();
        boolean changed = false;

        for (String raw : commands) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String label = raw.trim().toLowerCase(Locale.ROOT);
            Command vanilla = knownCommands.get("minecraft:" + label);
            if (vanilla == null) {
                getLogger().warning("No vanilla command found for minecraft:" + label);
                continue;
            }

            Command current = knownCommands.get(label);
            if (current != vanilla) {
                knownCommands.remove(label);
                knownCommands.put(label, vanilla);
                changed = true;
                getLogger().info("Restored /" + label + " to vanilla minecraft:" + label);
            }
        }

        if (changed) {
            syncCommands();
        }
    }

    private void syncCommands() {
        try {
            Method method = Bukkit.getServer().getClass().getMethod("syncCommands");
            method.invoke(Bukkit.getServer());
        } catch (ReflectiveOperationException e) {
            getLogger().warning("Failed to invoke syncCommands(): " + e.getMessage());
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.updateCommands();
        }
    }
}
