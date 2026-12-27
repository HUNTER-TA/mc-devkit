package __PACKAGE_NAME__;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;

class __DISPLAY_NAME__PluginTest {

    @Test
    void logsInitializationMessage(@TempDir Path tempDir) {
        ProxyServer server = mock(ProxyServer.class);
        Logger logger = mock(Logger.class);
        __DISPLAY_NAME__Plugin plugin = new __DISPLAY_NAME__Plugin(server, logger, tempDir);

        plugin.onProxyInitialization(new ProxyInitializeEvent());

        assertEquals(tempDir, plugin.getDataDirectory());
        verify(logger).info(contains("__DISPLAY_NAME__ initialized"), any(Object.class));
    }
}
