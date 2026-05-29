package com.example.shared.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SyncStatusTest {

    @Test
    fun testFormattedStatusWhenConnected() {
        val status = SyncStatus(
            connected = true,
            pendingCount = 5,
            lastSyncMessage = "Idle",
            platformInfo = "JVM Platform"
        )
        
        val formatted = status.getFormattedStatus()
        assertEquals("[JVM Platform] Sockets Online - 5 Pending", formatted)
    }

    @Test
    fun testFormattedStatusWhenDisconnected() {
        val status = SyncStatus(
            connected = false,
            pendingCount = 12,
            lastSyncMessage = "Disconnected",
            platformInfo = "Android SDK 35"
        )
        
        val formatted = status.getFormattedStatus()
        assertEquals("[Android SDK 35] Offline Replica - 12 Pending", formatted)
    }

    @Test
    fun testRequiresSynchronization() {
        val statusWithPending = SyncStatus(
            connected = true,
            pendingCount = 3,
            lastSyncMessage = "Syncing",
            platformInfo = "Android"
        )
        assertTrue(statusWithPending.requiresSynchronization)

        val statusWithoutPending = SyncStatus(
            connected = true,
            pendingCount = 0,
            lastSyncMessage = "Synced",
            platformInfo = "Android"
        )
        assertFalse(statusWithoutPending.requiresSynchronization)
    }
}
