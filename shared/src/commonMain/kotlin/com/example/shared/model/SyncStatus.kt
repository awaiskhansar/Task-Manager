package com.example.shared.model

data class SyncStatus(
    val connected: Boolean,
    val pendingCount: Int,
    val lastSyncMessage: String,
    val platformInfo: String
) {
    fun getFormattedStatus(): String {
        return "[$platformInfo] ${if (connected) "Sockets Online" else "Offline Replica"} - $pendingCount Pending"
    }

    val requiresSynchronization: Boolean
        get() = pendingCount > 0
}
