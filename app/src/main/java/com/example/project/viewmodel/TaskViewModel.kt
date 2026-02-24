package com.example.project.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.project.model.TaskModel
import com.example.project.repo.TaskRepoImpl

class TaskViewModel : ViewModel() {

    private val repo = TaskRepoImpl()

    private val _tasks = MutableLiveData<List<TaskModel>?>()
    val tasks: MutableLiveData<List<TaskModel>?> get() = _tasks

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: MutableLiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: MutableLiveData<String?> get() = _error

    fun getAllTasks(userId: String) {
        _isLoading.postValue(true)
        repo.getAllTasks(userId) { success, message, taskList ->
            _isLoading.postValue(false)
            if (success) {
                _tasks.postValue(taskList)
            } else {
                _error.postValue(message)
            }
        }
    }

    fun addTask(userId: String, task: TaskModel, callback: (Boolean, String) -> Unit) {
        _isLoading.postValue(true)
        repo.addTask(userId, task) { success, message ->
            _isLoading.postValue(false)
            callback(success, message)
        }
    }

    fun updateTask(userId: String, task: TaskModel, callback: (Boolean, String) -> Unit) {
        _isLoading.postValue(true)
        repo.updateTask(userId, task) { success, message ->
            _isLoading.postValue(false)
            callback(success, message)
        }
    }

    fun deleteTask(userId: String, taskId: String, callback: (Boolean, String) -> Unit) {
        _isLoading.postValue(true)
        repo.deleteTask(userId, taskId) { success, message ->
            _isLoading.postValue(false)
            callback(success, message)
        }
    }
}