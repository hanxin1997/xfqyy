package com.xfqiu.floatball.core

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

class StartupManifestTest {
    private val manifest = listOf(
        File("src/main/AndroidManifest.xml"),
        File("app/src/main/AndroidManifest.xml")
    ).first { it.isFile }
    private val root = DocumentBuilderFactory.newInstance()
        .newDocumentBuilder().parse(manifest).documentElement

    @Test
    fun declaresOnlyNotificationAndBootPermissions() {
        assertEquals(
            setOf("android.permission.RECEIVE_BOOT_COMPLETED", "android.permission.POST_NOTIFICATIONS"),
            root.names("uses-permission")
        )
        assertEquals(setOf(".MainActivity", ".BackActionActivity"), root.names("activity"))
        assertEquals(setOf(".BackAccessibilityService"), root.names("service"))
    }

    @Test
    fun backServiceIsProtectedAndHasNoWindowContentAccess() {
        val service = root.getElementsByTagName("service").item(0) as Element
        assertEquals("true", service.getAttribute("android:exported"))
        assertEquals(
            "android.permission.BIND_ACCESSIBILITY_SERVICE",
            service.getAttribute("android:permission")
        )
        assertEquals(
            "@xml/back_accessibility_config",
            (service.getElementsByTagName("meta-data").item(0) as Element)
                .getAttribute("android:resource")
        )

        val config = listOf(
            File("src/main/res/xml/back_accessibility_config.xml"),
            File("app/src/main/res/xml/back_accessibility_config.xml")
        ).first { it.isFile }
        val configRoot = DocumentBuilderFactory.newInstance()
            .newDocumentBuilder().parse(config).documentElement
        assertEquals("false", configRoot.getAttribute("android:canRetrieveWindowContent"))
        assertEquals(
            "typeWindowStateChanged",
            configRoot.getAttribute("android:accessibilityEventTypes")
        )
    }

    @Test
    fun systemBroadcastsRestoreNotification() {
        assertEquals(
            setOf(".receiver.StartupReceiver", ".BackActionReceiver"),
            root.names("receiver")
        )
        val receiver = (0 until root.getElementsByTagName("receiver").length)
            .map { root.getElementsByTagName("receiver").item(it) as Element }
            .first { it.getAttribute("android:name") == ".receiver.StartupReceiver" }
        assertEquals("false", receiver.getAttribute("android:exported"))
        assertEquals(
            setOf("android.intent.action.BOOT_COMPLETED", "android.intent.action.MY_PACKAGE_REPLACED"),
            receiver.names("action")
        )
    }

    private fun Element.names(tag: String): Set<String> {
        val nodes = getElementsByTagName(tag)
        return (0 until nodes.length).map {
            (nodes.item(it) as Element).getAttribute("android:name")
        }.toSet()
    }
}
