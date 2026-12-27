package __PACKAGE_NAME__;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class __DISPLAY_NAME__Plugin extends JavaPlugin {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("__DISPLAY_NAME__ enabled (version " + getPluginMeta().getVersion() + ")");
    }

    @Override
    public void onDisable() {
        getLogger().info("__DISPLAY_NAME__ disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("__PLUGIN_ID__")) {
            return false;
        }
        String prefix = getConfig().getString("message.prefix", "<gray>[<aqua>__DISPLAY_NAME__</aqua>]</gray> ");
        String status = getConfig().getString("message.status", "<green>Running version <white><version></white>.</green>");
        sender.sendMessage(MINI_MESSAGE.deserialize(
                prefix + status,
                Placeholder.unparsed("version", getPluginMeta().getVersion())
        ));
        return true;
    }
}
