package __PACKAGE_NAME__

import com.google.inject.Inject
import com.velocitypowered.api.event.Subscribe
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent
import com.velocitypowered.api.plugin.annotation.DataDirectory
import com.velocitypowered.api.proxy.ProxyServer
import java.nio.file.Path
import org.slf4j.Logger

class __DISPLAY_NAME__Plugin @Inject constructor(
    val server: ProxyServer,
    private val logger: Logger,
    @DataDirectory val dataDirectory: Path,
) {

    @Subscribe
    fun onProxyInitialization(event: ProxyInitializeEvent) {
        logger.info("__DISPLAY_NAME__ initialized (dataDirectory={})", dataDirectory)
    }
}
