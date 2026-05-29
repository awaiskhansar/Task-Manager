package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.SyncLog
import com.example.data.Task
import com.example.data.TaskRepository
import com.example.util.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository
    private val notificationHelper: NotificationHelper

    // Flows from Repository
    val tasks: StateFlow<List<Task>>
    val syncLogs: StateFlow<List<SyncLog>>

    // UI State variables
    private val _selectedTab = MutableStateFlow(0) // 0: Tasks, 1: Activity Feed, 2: Sync Console
    val selectedTab = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _syncStatus = MutableStateFlow("Synced") // "Synced", "Syncing", "Local Only", "Error"
    val syncStatus = _syncStatus.asStateFlow()

    private val _syncProgress = MutableStateFlow(1f) // Range: 0.0 to 1.0
    val syncProgress = _syncProgress.asStateFlow()

    private val _autoSyncEnabled = MutableStateFlow(true)
    val autoSyncEnabled = _autoSyncEnabled.asStateFlow()

    private val _inAppNotification = MutableStateFlow<Pair<String, String>?>(null)
    val inAppNotification = _inAppNotification.asStateFlow()

    // Mock Remotes pool
    private val remoteAuthors = listOf("Sarah K.", "David L.", "Alex M. (PM)", "System Cloud")
    private val mockTitles = listOf(
        "Refactor API JSON Models" to ("Work" to "High"),
        "Validate Android Proguard configuration" to ("Work" to "Medium"),
        "Design responsive tablet side-panel layout" to ("Design" to "High"),
        "Compile production release build for QA" to ("Urgent" to "Critical"),
        "Draft marketing slides for launch" to ("Personal" to "Low"),
        "Update repository documentation" to ("Team" to "Medium"),
        "Clean up dead database entries" to ("Team" to "Low")
    )

    private var autoSyncJob: Job? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao())
        notificationHelper = NotificationHelper(application)

        // Bind repository flows to Viewmodel state
        tasks = repository.allTasks
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        syncLogs = repository.allSyncLogs
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        // Prepopulate tasks if empty
        viewModelScope.launch {
            tasks.first { true } // Wait for initial flow load
            if (tasks.value.isEmpty()) {
                prepopulateDatabase()
            }
        }

        // Initialize AutoSync loop
        startAutoSyncLoop()
    }

    private suspend fun prepopulateDatabase() {
        val defaultTasks = listOf(
            Task(
                title = "Design beautiful Android M3 interface",
                description = "Build a highly responsive dark/light visual style with custom cards, priority tags, and edge-to-edge support.",
                category = "Design",
                priority = "Critical",
                dueDate = System.currentTimeMillis() + 86400000 * 2,
                isCompleted = false,
                lastSyncTime = System.currentTimeMillis() - 60000,
                assignedTo = "Me"
            ),
            Task(
                title = "Integrate local Room sqlite storage",
                description = "Persist tasks and sync operation logs locally using KSP compiler and Kotlin Coroutines flow channels.",
                category = "Work",
                priority = "High",
                dueDate = System.currentTimeMillis() - 86400000,
                isCompleted = true,
                lastSyncTime = System.currentTimeMillis() - 360000,
                assignedTo = "Me"
            ),
            Task(
                title = "Verify real-time sync simulation logs",
                description = "Check status updates in the Activity Feed and observe database logs flowing in from other devices.",
                category = "Team",
                priority = "Medium",
                dueDate = System.currentTimeMillis() + 86400000,
                isCompleted = false,
                assignedTo = "Me"
            ),
            Task(
                title = "Draft release report for the PM",
                description = "Include benchmark numbers, screenshot tests and local storage synchronization benchmarks.",
                category = "Work",
                priority = "Low",
                dueDate = System.currentTimeMillis() + 86400000 * 5,
                isCompleted = false,
                assignedTo = "Sarah K."
            )
        )
        repository.insertAll(defaultTasks)
        repository.logSyncEvent(
            eventType = "SYNC_COMPLETED",
            actorName = "Cloud Sync",
            details = "Provisioned 4 starter tasks successfully from corporate server."
        )
    }

    // Setters for UI
    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleAutoSync(enabled: Boolean) {
        _autoSyncEnabled.value = enabled
        if (enabled) {
            startAutoSyncLoop()
            viewModelScope.launch {
                repository.logSyncEvent("SYNC_STARTED", "Me", "Enabled auto-sync. Sockets connected.")
            }
        } else {
            autoSyncJob?.cancel()
            _syncStatus.value = "Local Only"
            viewModelScope.launch {
                repository.logSyncEvent("SYNC_COMPLETED", "Me", "Disabled auto-sync. Sockets paused.")
            }
        }
    }

    fun clearInAppNotification() {
        _inAppNotification.value = null
    }

    // Task Actions
    fun addTask(title: String, description: String, category: String, priority: String, dueDate: Long, assignedTo: String) {
        viewModelScope.launch {
            val task = Task(
                title = title,
                description = description,
                category = category,
                priority = priority,
                dueDate = dueDate,
                assignedTo = assignedTo,
                isDirty = true
            )
            repository.insert(task)
            repository.logSyncEvent("TASK_UPDATED", "Me", "Created task: '$title'")
            triggerSyncNow()
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.update(task.copy(isDirty = true, lastSyncTime = 0L))
            repository.logSyncEvent("TASK_UPDATED", "Me", "Modified task: '${task.title}'")
            triggerSyncNow()
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val updated = task.copy(
                isCompleted = !task.isCompleted,
                isDirty = true
            )
            repository.update(updated)
            val action = if (updated.isCompleted) "Completed" else "Reopened"
            repository.logSyncEvent("TASK_UPDATED", "Me", "$action task: '${task.title}'")
            triggerSyncNow()
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.delete(task)
            repository.logSyncEvent("TASK_UPDATED", "Me", "Removed task: '${task.title}'")
            triggerSyncNow()
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
        }
    }

    // Sync Actions
    fun triggerSyncNow() {
        viewModelScope.launch {
            performSyncCycle()
        }
    }

    private fun startAutoSyncLoop() {
        autoSyncJob?.cancel()
        autoSyncJob = viewModelScope.launch {
            while (true) {
                delay(12000) // Simulate automatic sync sweep every 12 seconds
                if (syncStatus.value != "Syncing") {
                    performSyncCycle()
                }
            }
        }
    }

    private suspend fun performSyncCycle() {
        _syncStatus.value = "Syncing"
        _syncProgress.value = 0.1f
        
        // Beautiful step-by-step progress simulation to show the real-time syncing mechanism clearly
        delay(400)
        _syncProgress.value = 0.4f
        
        // Find modified local tasks and mark them clean
        val localTasks = tasks.value
        val dirtyTasks = localTasks.filter { it.isDirty }
        if (dirtyTasks.isNotEmpty()) {
            delay(300)
            dirtyTasks.forEach { task ->
                repository.update(task.copy(isDirty = false, lastSyncTime = System.currentTimeMillis()))
            }
            repository.logSyncEvent(
                eventType = "SYNC_COMPLETED",
                actorName = "Cloud Sync",
                details = "Uploaded ${dirtyTasks.size} local modifications securely."
            )
        }
        
        _syncProgress.value = 0.8f
        delay(300)
        _syncProgress.value = 1.0f
        _syncStatus.value = "Synced"
        
        // Hold Synced banner status momentarily
        delay(2000)
        if (autoSyncEnabled.value) {
            _syncStatus.value = "Synced"
        } else {
            _syncStatus.value = "Local Only"
        }
    }

    // Simulated Peer Push Notifications
    fun simulateRemotePushNotification() {
        viewModelScope.launch {
            // Pick a random mock teammate and task
            val author = remoteAuthors.random()
            val (mockTaskDetails, meta) = mockTitles.random()
            val (categ, prioritize) = meta

            // Random action: edit/create or peer completions
            val randomChance = (0..2).random()
            when (randomChance) {
                0 -> {
                    // Teammate adds a new task in-cloud
                    val title = "[$author] $mockTaskDetails"
                    val newTask = Task(
                        title = title,
                        description = "This remote task was automatically dispatched by $author. Requires synchronization verification.",
                        category = categ,
                        priority = prioritize,
                        dueDate = System.currentTimeMillis() + 86400000 * 3,
                        assignedTo = author,
                        isDirty = false,
                        lastSyncTime = System.currentTimeMillis()
                    )
                    repository.insert(newTask)
                    val details = "Dispatched and synchronized task: '$title'"
                    repository.logSyncEvent("PUSH_RECEIVED", author, details)

                    // Trigger alert
                    fireAlert(
                        title = "Team Sync Order",
                        msg = "$author added '$title'"
                    )
                }
                1 -> {
                    // Teammate completes an existing task of theirs (or one was complete, let's toggle)
                    val targetCandidates = tasks.value.filter { !it.isCompleted }
                    if (targetCandidates.isNotEmpty()) {
                        val target = targetCandidates.random()
                        val updated = target.copy(
                            isCompleted = true,
                            lastSyncTime = System.currentTimeMillis(),
                            isDirty = false
                        )
                        repository.update(updated)
                        val details = "Remote teammate finished task: '${target.title}'"
                        repository.logSyncEvent("REMOTE_UPDATE", author, details)

                        fireAlert(
                            title = "Task Synchronized",
                            msg = "$author marked '${target.title}' as COMPLETED."
                        )
                    } else {
                        // Standard generic backup
                        val details = "Performed deep schema sweep. Local replicas match Cloud Master."
                        repository.logSyncEvent("SYNC_COMPLETED", "Cloud Server", details)
                        fireAlert(title = "Cloud Verification Complete", msg = details)
                    }
                }
                2 -> {
                    // Simulates an system update or workspace notice
                    val details = "Database replica verified with Server Cluster #20. Latency: 42ms."
                    repository.logSyncEvent("SYNC_COMPLETED", "Cloud Server", details)
                    fireAlert(title = "Live Sockets Stable", msg = "Performance: 42ms ping, 0 pending conflicts")
                }
            }
        }
    }

    private fun fireAlert(title: String, msg: String) {
        // 1. Android Notification Center
        notificationHelper.showNotification(title, msg)
        
        // 2. Clear previous active banner and set new in-app banner immediately
        _inAppNotification.value = null
        _inAppNotification.value = title to msg
    }
}
