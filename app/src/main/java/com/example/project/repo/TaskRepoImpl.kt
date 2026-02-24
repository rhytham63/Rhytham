package com.example.project.repo

import com.example.project.model.TaskModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class TaskRepoImpl : TaskRepo {

    private val db = FirebaseFirestore.getInstance()

    private fun tasksRef(userId: String) =
        db.collection("users").document(userId).collection("tasks")

    override fun getAllTasks(
        userId: String,
        callback: (Boolean, String, List<TaskModel>?) -> Unit
    ) {
        tasksRef(userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    callback(false, error.message ?: "Unknown error", null)
                    return@addSnapshotListener
                }
                val tasks = snapshot?.documents?.mapNotNull {
                    it.toObject(TaskModel::class.java)
                } ?: emptyList()
                callback(true, "Tasks fetched", tasks)
            }
    }

    override fun addTask(
        userId: String,
        task: TaskModel,
        callback: (Boolean, String) -> Unit
    ) {
        val ref = tasksRef(userId).document()
        val newTask = task.copy(id = ref.id)
        ref.set(newTask)
            .addOnSuccessListener { callback(true, "Task added") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to add task") }
    }

    override fun updateTask(
        userId: String,
        task: TaskModel,
        callback: (Boolean, String) -> Unit
    ) {
        tasksRef(userId).document(task.id).set(task)
            .addOnSuccessListener { callback(true, "Task updated") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to update task") }
    }

    override fun deleteTask(
        userId: String,
        taskId: String,
        callback: (Boolean, String) -> Unit
    ) {
        tasksRef(userId).document(taskId).delete()
            .addOnSuccessListener { callback(true, "Task deleted") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to delete task") }
    }
}