package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.SyncLog
import com.example.data.Task
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SyncFeedScreen
import com.example.ui.screens.TaskScreen
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class FeaturesScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun taskDashboard_rendersCorrectly_screenshot() {
    val dummyTasks = listOf(
        Task(
            id = 1,
            title = "Refactor JSON KMP Data Models",
            description = "Clean up annotations and coordinate model sharing interfaces with shared commonMain code.",
            category = "Code",
            priority = "High",
            dueDate = System.currentTimeMillis() + 86400000,
            isCompleted = false,
            assignedTo = "Me",
            isDirty = true
        ),
        Task(
            id = 2,
            title = "Design Remote Sync Engine Architecture",
            description = "Draft WebSocket duplex background replication schemes using clean Kotlin Flows.",
            category = "Design",
            priority = "Medium",
            dueDate = System.currentTimeMillis() - 43200000,
            isCompleted = true,
            assignedTo = "Sarah K.",
            isDirty = false
        ),
        Task(
            id = 3,
            title = "Integrate Room Offline Cache DB",
            description = "Wire TaskDao entities to repository layer to support seamless offline task reading.",
            category = "Code",
            priority = "High",
            dueDate = System.currentTimeMillis() + 172800000,
            isCompleted = false,
            assignedTo = "Me",
            isDirty = false
        ),
        Task(
            id = 4,
            title = "Coffee Chat & Standup Sync",
            description = "Check in with the onsite field team to gather system audit logging requirements.",
            category = "Meeting",
            priority = "Low",
            dueDate = System.currentTimeMillis(),
            isCompleted = false,
            assignedTo = "David L.",
            isDirty = false
        )
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        TaskScreen(
          tasks = dummyTasks,
          searchQuery = "",
          onSearchChange = {},
          selectedCategory = "All",
          onCategoryChange = {},
          onToggleComplete = {},
          onEditTask = {},
          onDeleteTask = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/task_dashboard.png")
  }

  @Test
  fun syncConsole_rendersCorrectly_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        SettingsScreen(
          autoSyncEnabled = true,
          onAutoSyncToggle = {},
          syncStatus = "Idle",
          onSyncNow = {},
          onSimulatePush = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/sync_console.png")
  }

  @Test
  fun syncAuditLogs_rendersCorrectly_screenshot() {
    val currentTime = System.currentTimeMillis()
    val dummyLogs = listOf(
        SyncLog(
            id = 1,
            timestamp = currentTime - 300000,
            eventType = "SYNC_STARTED",
            actorName = "Cloud Sync",
            details = "Automatic duplex background mesh cache validation initiated successfully."
        ),
        SyncLog(
            id = 2,
            timestamp = currentTime - 240000,
            eventType = "REMOTE_UPDATE",
            actorName = "Sarah K.",
            details = "Sarah K. completed 'Refactor JSON KMP Data Models' remotely on workstation."
        ),
        SyncLog(
            id = 3,
            timestamp = currentTime - 180000,
            eventType = "PUSH_RECEIVED",
            actorName = "Cloud Sync",
            details = "Push metadata instruction successfully processed: Trigger local database sync."
        ),
        SyncLog(
            id = 4,
            timestamp = currentTime - 60000,
            eventType = "SYNC_COMPLETED",
            actorName = "Me",
            details = "Duplex client database replication finalized. 1 entry pulled, 0 modified files pushed."
        )
    )

    composeTestRule.setContent {
      MyApplicationTheme {
        SyncFeedScreen(
          logs = dummyLogs,
          onClearLogs = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/sync_audit_logs.png")
  }
}
