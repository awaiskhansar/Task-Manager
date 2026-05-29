package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.shared.getPlatform
import com.example.shared.model.SyncStatus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    autoSyncEnabled: Boolean,
    onAutoSyncToggle: (Boolean) -> Unit,
    syncStatus: String,
    onSyncNow: () -> Unit,
    onSimulatePush: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("sync_settings_root")
    ) {
        // Bold Typography Major Headline
        Text(
            text = "Sync\nConsole.",
            style = MaterialTheme.typography.displayLarge,
            color = Color(0xFF21005D),
            modifier = Modifier.padding(bottom = 16.dp, start = 4.dp)
        )

        // 1. Core Sync Status Indicator Widget
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                val platform = remember { getPlatform() }
                val kmpStatus = remember(autoSyncEnabled, syncStatus) {
                    SyncStatus(
                        connected = autoSyncEnabled,
                        pendingCount = 12, // simulated active changes in the session
                        lastSyncMessage = syncStatus,
                        platformInfo = platform.name
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(
                                when (syncStatus) {
                                    "Synced", "Idle" -> Color(0xFF4CAF50) // Connected Green
                                    "Syncing" -> Color(0xFF2196F3) // Sync Blue
                                    else -> Color(0xFFFF9800) // Pause/Warning Orange
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SYNC DAEMON STATUS: $syncStatus",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("KMP Core: Active", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            labelColor = Color(0xFF6750A4)
                        ),
                        border = BorderStroke(0.5.dp, Color(0xFFCAC4D0))
                    )
                    SuggestionChip(
                        onClick = {},
                        label = { Text(kmpStatus.platformInfo, fontSize = 10.sp, fontWeight = FontWeight.SemiBold) },
                        border = BorderStroke(0.5.dp, Color(0xFFCAC4D0))
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Live Sync Protocol: WebSocket WebRTC Mesh enabled. Remote servers are listening on cluster standard sockets. Full background mesh coverage active.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = onSyncNow,
                        enabled = syncStatus != "Syncing",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("settings_sync_now_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = "Sync database replication",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sync Now", fontSize = 12.sp)
                    }

                    FilledTonalButton(
                        onClick = onSimulatePush,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("settings_trigger_push_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationAdd,
                            contentDescription = "Send mock sync payload instruction",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simulate Push", fontSize = 12.sp)
                    }
                }
            }
        }

        // 2. Replication daemon settings header
        Text(
            text = "FIBER REPLICATION ENGINE",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column {
                // Auto Sync Toggle Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onAutoSyncToggle(!autoSyncEnabled) }
                        .padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.AllInclusive,
                            contentDescription = "Real time socket sync",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Real-Time WebSocket Sync",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Constant duplex background socket sweep loops every 12 seconds.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoSyncEnabled,
                        onCheckedChange = onAutoSyncToggle,
                        modifier = Modifier.testTag("toggle_auto_sync_switch")
                    )
                }

                Divider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                // Push Notification simulator Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onSimulatePush() }
                        .padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.RingVolume,
                            contentDescription = "System message channel tester",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Trigger Core Notification",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Inject a remote database modification event from coworkers. Triggers push system.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onSimulatePush) {
                        Icon(
                            imageVector = Icons.Default.NavigateNext,
                            contentDescription = "Test dispatch channel"
                        )
                    }
                }
            }
        }

        // 3. Cluster topology list header
        Text(
            text = "SYNCHRONIZED DEPLOYED TOPOGRAPHY",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.2.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(6.dp)) {
                // Device 1: This client
                DeviceRow(
                    deviceName = "ME-Pixel9 Emulator",
                    role = "Primary Client (This Android Handset)",
                    isOnline = true,
                    lastSeen = "Active Now",
                    iconVector = Icons.Default.Smartphone
                )
                
                Divider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                
                // Device 2: Sarah's Client
                DeviceRow(
                    deviceName = "macOS-Workstation-S",
                    role = "Worker Replica (Sarah K. - Office HQ)",
                    isOnline = true,
                    lastSeen = "Synced 2 mins ago",
                    iconVector = Icons.Default.LaptopMac
                )

                Divider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)

                // Device 3: David's Slate
                DeviceRow(
                    deviceName = "PixelTablet-X",
                    role = "Idling Replica (David L. - Onsite Field)",
                    isOnline = false,
                    lastSeen = "Logged off 3 hrs ago",
                    iconVector = Icons.Default.TabletAndroid
                )
            }
        }
    }
}

@Composable
fun DeviceRow(
    deviceName: String,
    role: String,
    isOnline: Boolean,
    lastSeen: String,
    isX: Int = 1,
    iconVector: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = deviceName,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = deviceName,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = role,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (isOnline) Color(0xFF4CAF50) else Color(0xFF9E9E9E))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isOnline) "ONLINE" else "IDLE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isOnline) Color(0xFF4CAF50) else Color(0xFF9E9E9E)
                )
            }
            Text(
                text = lastSeen,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
