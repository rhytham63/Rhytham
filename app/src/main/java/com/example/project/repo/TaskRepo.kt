package com.example.project.repo

import com.example.project.model.TaskModel

interface TaskRepo {
    fun getAllTasks(userId: String, callback: (Boolean, String, List<TaskModel>?) -> Unit)
    fun addTask(userId: String, task: TaskModel, callback: (Boolean, String) -> Unit)
    fun updateTask(userId: String, task: TaskModel, callback: (Boolean, String) -> Unit)
    fun deleteTask(userId: String, taskId: String, callback: (Boolean, String) -> Unit)
}