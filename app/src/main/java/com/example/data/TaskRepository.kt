package com.example.data

import kotlinx.coroutines.flow.Flow

class TaskRepository(private val taskDao: TaskDao) {
    val allTasks: Flow<List<Task>> = taskDao.getAllTasks()
    val reviewTasks: Flow<List<Task>> = taskDao.getTasksByStatus(TaskStatus.UNDER_REVIEW)
    val crossDeptTasks: Flow<List<Task>> = taskDao.getCrossDeptTasks()

    suspend fun getTaskById(taskId: Int): Task? = taskDao.getTaskById(taskId)
    suspend fun insert(task: Task) = taskDao.insertTask(task)
    suspend fun update(task: Task) = taskDao.updateTask(task)
    suspend fun deleteById(id: Int) = taskDao.deleteTaskById(id)
}
