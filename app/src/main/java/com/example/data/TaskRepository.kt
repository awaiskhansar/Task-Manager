package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {

    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val allSyncLogs: Flow<List<SyncLog>> = taskDao.getAllSyncLogs()

    suspend fun getTaskById(id: Int): Task? {
        return taskDao.getTaskById(id)
    }

    suspend fun insert(task: Task): Long {
        return taskDao.insertTask(task)
    }

    suspend fun insertAll(tasks: List<Task>) {
        taskDao.insertTasks(tasks)
    }

    suspend fun update(task: Task) {
        taskDao.updateTask(task)
    }

    suspend fun delete(task: Task) {
        taskDao.deleteTask(task)
    }

    suspend fun deleteById(id: Int) {
        taskDao.deleteTaskById(id)
    }

    suspend fun logSyncEvent(eventType: String, actorName: String, details: String) {
        val log = SyncLog(
            eventType = eventType,
            actorName = actorName,
            details = details
        )
        taskDao.insertSyncLog(log)
    }

    suspend fun clearLogs() {
        taskDao.clearAllSyncLogs()
    }
}
