package __PACKAGE_NAME__

import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.plugin.java.JavaPlugin

open class __DISPLAY_NAME__Plugin : JavaPlugin() {

    private val miniMessage = MiniMessage.miniMessage()

    override fun onEnable() {
        saveDefaultConfig()
        logger.info("__DISPLAY_NAME__ enabled (version ${pluginMeta.version})")
    }

    override fun onDisable() {
        logger.info("__DISPLAY_NAME__ disabled.")
    }

    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>,
    ): Boolean {
        if (!command.name.equals("__PLUGIN_ID__", ignoreCase = true)) {
            return false
        }
        val prefix = config.getString("message.prefix", "<gray>[<aqua>__DISPLAY_NAME__</aqua>]</gray> ") ?: ""
        val status = config.getString("message.status", "<green>Running version <white><version></white>.</green>") ?: ""
        sender.sendMessage(
            miniMessage.deserialize(
                prefix + status,
                Placeholder.unparsed("version", pluginMeta.version),
            ),
        )
        return true
    }
}
