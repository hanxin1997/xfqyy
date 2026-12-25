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
    fun onlyNotificationAndBootPermissions() {
        assertEquals(
            setOf("android.permission.RECEIVE_BOOT_COMPLETED", "android.permission.POST_NOTIFICATIONS"),
            root.names("uses-permission")
        )
        assertEquals(0, root.getElementsByTagName("service").length)
        assertEquals(setOf(".MainActivity"), root.names("activity"))
    }

    @Test
    fun systemBroadcastsRestoreNotification() {
        assertEquals(setOf(".receiver.StartupReceiver"), root.names("receiver"))
        val receiver = root.getElementsByTagName("receiver").item(0) as Element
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
