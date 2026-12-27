package __PACKAGE_NAME__

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockbukkit.mockbukkit.MockBukkit
import org.mockbukkit.mockbukkit.ServerMock

class __DISPLAY_NAME__PluginTest {

    private lateinit var server: ServerMock
    private lateinit var plugin: __DISPLAY_NAME__Plugin

    @BeforeEach
    fun setUp() {
        server = MockBukkit.mock()
        plugin = MockBukkit.load(__DISPLAY_NAME__Plugin::class.java)
    }

    @AfterEach
    fun tearDown() {
        MockBukkit.unmock()
    }

    @Test
    fun pluginEnablesAndLoadsDefaultConfig() {
        assertNotNull(plugin)
        assertTrue(plugin.isEnabled)
        assertNotNull(plugin.config.getString("message.status"))
    }
}
