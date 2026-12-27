package __PACKAGE_NAME__

import com.velocitypowered.api.event.proxy.ProxyInitializeEvent
import com.velocitypowered.api.proxy.ProxyServer
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.contains
import org.mockito.Mockito.mock
import org.mockito.Mockito.verify
import org.slf4j.Logger

class __DISPLAY_NAME__PluginTest {

    @Test
    fun logsInitializationMessage(@TempDir tempDir: Path) {
        val server = mock(ProxyServer::class.java)
        val logger = mock(Logger::class.java)
        val plugin = __DISPLAY_NAME__Plugin(server, logger, tempDir)

        plugin.onProxyInitialization(ProxyInitializeEvent())

        assertEquals(tempDir, plugin.dataDirectory)
        verify(logger).info(contains("__DISPLAY_NAME__ initialized"), any(Object::class.java))
    }
}
