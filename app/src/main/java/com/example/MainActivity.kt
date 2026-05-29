package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Task
import com.example.ui.TaskViewModel
import com.example.ui.components.AddEditTaskDialog
import com.example.ui.components.NotificationBanner
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SyncFeedScreen
import com.example.ui.screens.TaskScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    // ViewModel initialized using viewModels delegate
    private val viewModel: TaskViewModel by viewModels()

    // Standarized request launcher for notification channels in Android 13+
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        // Permission evaluated (fallback in-app alerts handle missing states gracefully)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Ask for permissions on startup if Android 13+ (POST_NOTIFICATIONS check)
        checkAndRequestNotificationPermission()

        setContent {
            MyApplicationTheme {
                // Read Live states from ViewModel
                val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
                val tasksList by viewModel.tasks.collectAsStateWithLifecycle()
                val syncLogsList by viewModel.syncLogs.collectAsStateWithLifecycle()
                
                // Filtering views state
                val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

                // Sync details State
                val syncStatus by viewModel.syncStatus.collectAsStateWithLifecycle()
                val syncProgress by viewModel.syncProgress.collectAsStateWithLifecycle()
                val autoSyncEnabled by viewModel.autoSyncEnabled.collectAsStateWithLifecycle()
                val activeInAppBanner by viewModel.inAppNotification.collectAsStateWithLifecycle()

                // Modal state Management
                var showAddEditDialog by remember { mutableStateOf(false) }
                var taskToEdit by remember { mutableStateOf<Task?>(null) }

                Scaffold(
                    topBar = {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Profile Photo / Circle
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(Color(0xFFEADDFF), shape = CircleShape)
                                ) {
                                    Text(
                                        text = "JD",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF21005D)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                // User Account Info & Team Roles
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "PREMIUM ACCOUNT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF6750A4),
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "Julian Dasher",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Interactive Daemon sync indicator action
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    IconButton(
                                        onClick = { viewModel.selectTab(2) }, // Tab 2 sync console
                                        modifier = Modifier.testTag("appbar_settings_btn")
                                    ) {
                                        Icon(
                                            imageVector = when (syncStatus) {
                                                "Synced" -> Icons.Default.CloudDone
                                                "Syncing" -> Icons.Default.CloudSync
                                                else -> Icons.Default.CloudOff
                                            },
                                            contentDescription = "Sync system status",
                                            tint = when (syncStatus) {
                                                "Synced" -> Color(0xFF4CAF50)
                                                "Syncing" -> Color(0xFF2196F3)
                                                else -> Color(0xFFFF9800)
                                            },
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    if (syncStatus == "Syncing") {
                                        CircularProgressIndicator(
                                            progress = { syncProgress },
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.matchParentSize()
                                        )
                                    }
                                }
                            }
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp,
                            modifier = Modifier.testTag("app_bottom_nav_bar")
                        ) {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { viewModel.selectTab(0) },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 0) Icons.Default.FactCheck else Icons.Default.FactCheck,
                                        contentDescription = "My tasks lists"
                                    )
                                },
                                label = { Text("Tasks", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("nav_btn_tasks")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { viewModel.selectTab(1) },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 1) Icons.Default.Grid3x3 else Icons.Default.Analytics,
                                        contentDescription = "Real-time logs feed details"
                                    )
                                },
                                label = { Text("Operational Logs", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("nav_btn_activity")
                            )

                            NavigationBarItem(
                                selected = selectedTab == 2,
                                onClick = { viewModel.selectTab(2) },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == 2) Icons.Default.Dns else Icons.Default.CloudSync,
                                        contentDescription = "Engine settings sync"
                                    )
                                },
                                label = { Text("Sync Console", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("nav_btn_settings")
                            )
                        }
                    },
                    floatingActionButton = {
                        // Display add FAB only on tasks tab
                        AnimatedVisibility(
                            visible = selectedTab == 0,
                            enter = scaleIn() + fadeIn(),
                            exit = scaleOut() + fadeOut()
                        ) {
                            FloatingActionButton(
                                onClick = {
                                    taskToEdit = null
                                    showAddEditDialog = true
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .testTag("add_task_fab")
                                    .padding(bottom = 12.dp, end = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Create new task"
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Main Tab Views Transitioning State
                        AnimatedContent(
                            targetState = selectedTab,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                            },
                            label = "screen_navigation"
                        ) { targetTab ->
                            when (targetTab) {
                                0 -> {
                                    TaskScreen(
                                        tasks = tasksList,
                                        searchQuery = searchQuery,
                                        onSearchChange = { viewModel.setSearchQuery(it) },
                                        selectedCategory = selectedCategory,
                                        onCategoryChange = { viewModel.setCategory(it) },
                                        onToggleComplete = { viewModel.toggleTaskCompletion(it) },
                                        onEditTask = {
                                            taskToEdit = it
                                            showAddEditDialog = true
                                        },
                                        onDeleteTask = { viewModel.deleteTask(it) }
                                    )
                                }
                                1 -> {
                                    SyncFeedScreen(
                                        logs = syncLogsList,
                                        onClearLogs = { viewModel.clearLogs() }
                                    )
                                }
                                2 -> {
                                    SettingsScreen(
                                        autoSyncEnabled = autoSyncEnabled,
                                        onAutoSyncToggle = { viewModel.toggleAutoSync(it) },
                                        syncStatus = syncStatus,
                                        onSyncNow = { viewModel.triggerSyncNow() },
                                        onSimulatePush = { viewModel.simulateRemotePushNotification() }
                                    )
                                }
                            }
                        }

                        // Floating In-App Notice Indicator Banner
                        activeInAppBanner?.let { (bannerTitle, bannerMsg) ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                            ) {
                                AnimatedVisibility(
                                    visible = true,
                                    enter = slideInVertically { -it } + fadeIn(),
                                    exit = slideOutVertically { -it } + fadeOut()
                                ) {
                                    NotificationBanner(
                                        title = bannerTitle,
                                        message = bannerMsg,
                                        onDismiss = { viewModel.clearInAppNotification() }
                                    )
                                }
                            }

                            // Dismiss banner automatically after 4 seconds
                            LaunchedEffect(activeInAppBanner) {
                                kotlinx.coroutines.delay(4000)
                                viewModel.clearInAppNotification()
                            }
                        }
                    }
                }

                // Modal dialog overlays
                if (showAddEditDialog) {
                    AddEditTaskDialog(
                        taskToEdit = taskToEdit,
                        onDismiss = {
                            showAddEditDialog = false
                            taskToEdit = null
                        },
                        onSave = { title, desc, category, priority, date, assigned ->
                            val currentTask = taskToEdit
                            if (currentTask != null) {
                                viewModel.updateTask(
                                    currentTask.copy(
                                        title = title,
                                        description = desc,
                                        category = category,
                                        priority = priority,
                                        dueDate = date,
                                        assignedTo = assigned
                                    )
                                )
                            } else {
                                viewModel.addTask(
                                    title = title,
                                    description = desc,
                                    category = category,
                                    priority = priority,
                                    dueDate = date,
                                    assignedTo = assigned
                                )
                            }
                            showAddEditDialog = false
                            taskToEdit = null
                        }
                    )
                }
            }
        }
    }

    private fun checkAndRequestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            
            if (!hasPerm) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
