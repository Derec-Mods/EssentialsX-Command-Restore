package io.github.derexxd.essentialsxcommandrestore;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.tree.RootCommandNode;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.lang.reflect.Field;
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

        Bukkit.getLogger().info("");
        Bukkit.getServer().getConsoleSender().sendMessage(ChatColor.GREEN + "  |_________|");
        Bukkit.getServer().getConsoleSender().sendMessage(ChatColor.GREEN + "  | DerexXD |     EssentialsX Command Restore v" + getDescription().getVersion());
        Bukkit.getServer().getConsoleSender().sendMessage(ChatColor.GREEN + "  |_________|     Running on " + Bukkit.getName() + " - " + Bukkit.getVersion());
        Bukkit.getLogger().info("");
    }

    @EventHandler
    public void onServerLoad(ServerLoadEvent event) {
        Bukkit.getScheduler().runTaskLater(this, this::restoreCommands, 2L);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void restoreCommands() {
        if (commands.isEmpty()) {
            return;
        }
        Map<String, Command> knownCommands = Bukkit.getCommandMap().getKnownCommands();
        RootCommandNode root = getBrigadierRoot();
        if (root == null) {
            return;
        }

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
            CommandNode vanillaNode = getVanillaNode(vanilla, root, label);
            if (vanillaNode == null) {
                getLogger().warning("No Brigadier node found for minecraft:" + label);
                continue;
            }

            CommandNode replacement = vanillaNode.getName().equals(label) ? vanillaNode : cloneNode(label, vanillaNode);
            if (!removeCommand(root, label)) {
                continue;
            }
            root.addChild(replacement);
            getLogger().info("Restored /" + label + " to vanilla Brigadier node");
        }
        syncCommands();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private CommandNode cloneNode(String label, CommandNode source) {
        LiteralCommandNode clone = new LiteralCommandNode(
                label,
                source.getCommand(),
                source.getRequirement(),
                source.getRedirect(),
                source.getRedirectModifier(),
                source.isFork()
        );
        for (Object child : source.getChildren()) {
            clone.addChild((CommandNode) child);
        }
        return clone;
    }

    private RootCommandNode getBrigadierRoot() {
        try {
            Object handle = Bukkit.getServer().getClass().getMethod("getHandle").invoke(Bukkit.getServer());
            Object mcServer = handle.getClass().getMethod("getServer").invoke(handle);
            Object mcCommands = mcServer.getClass().getMethod("getCommands").invoke(mcServer);
            CommandDispatcher<?> dispatcher = (CommandDispatcher<?>) mcCommands.getClass().getMethod("getDispatcher").invoke(mcCommands);
            return dispatcher.getRoot();
        } catch (ReflectiveOperationException e) {
            getLogger().warning("Failed to get Brigadier root: " + e.getMessage());
            return null;
        }
    }

    private CommandNode getVanillaNode(Command vanilla, RootCommandNode root, String label) {
        CommandNode node = root.getChild("minecraft:" + label);
        if (node == null) {
            try {
                Field field = vanilla.getClass().getField("vanillaCommand");
                if (field.get(vanilla) instanceof CommandNode cmdNode) {
                    node = cmdNode;
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }
        if (node != null && node.getClass().getSimpleName().equals("ShadowBrigNode")) {
            try {
                Field handleField = node.getClass().getDeclaredField("handle");
                handleField.setAccessible(true);
                if (handleField.get(node) instanceof CommandNode unwrapped) {
                    return unwrapped;
                }
            } catch (ReflectiveOperationException e) {
                getLogger().warning("Failed to unwrap ShadowBrigNode for minecraft:" + label + ": " + e.getMessage());
                return null;
            }
        }
        return node;
    }

    private boolean removeCommand(RootCommandNode root, String label) {
        try {
            Method method = root.getClass().getMethod("removeCommand", String.class);
            method.invoke(root, label);
            return true;
        } catch (ReflectiveOperationException e) {
            getLogger().warning("Failed to remove Brigadier node /" + label + ": " + e.getMessage());
            return false;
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
