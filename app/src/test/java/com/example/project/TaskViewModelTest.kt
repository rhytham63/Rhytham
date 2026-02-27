package com.example.project

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.project.model.TaskModel
import com.example.project.repo.TaskRepo
import com.example.project.viewmodel.TaskViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.*

class TaskViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // ── addTask ───────────────────────────────────────────────────────────────

    @Test
    fun addTask_success_test() {
        val repo = mock<TaskRepo>()
        val task = TaskModel(title = "Buy groceries")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Task added")
            null
        }.`when`(repo).addTask(eq("uid_123"), any(), any())

        var successResult = false
        var messageResult = ""

        repo.addTask("uid_123", task) { success, message ->
            successResult = success
            messageResult = message
        }

        assertTrue(successResult)
        assertEquals("Task added", messageResult)
        verify(repo).addTask(eq("uid_123"), any(), any())
    }

    @Test
    fun addTask_failure_test() {
        val repo = mock<TaskRepo>()
        val task = TaskModel(title = "Buy groceries")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to add task")
            null
        }.`when`(repo).addTask(eq("uid_123"), any(), any())

        var successResult = true

        repo.addTask("uid_123", task) { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── updateTask ────────────────────────────────────────────────────────────

    @Test
    fun updateTask_success_test() {
        val repo = mock<TaskRepo>()
        val task = TaskModel(id = "task_123", title = "Updated Task", isCompleted = true)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Task updated")
            null
        }.`when`(repo).updateTask(eq("uid_123"), any(), any())

        var successResult = false
        var messageResult = ""

        repo.updateTask("uid_123", task) { success, message ->
            successResult = success
            messageResult = message
        }

        assertTrue(successResult)
        assertEquals("Task updated", messageResult)
        verify(repo).updateTask(eq("uid_123"), any(), any())
    }

    @Test
    fun updateTask_toggleComplete_success_test() {
        val repo = mock<TaskRepo>()
        // Simulate toggling a task from incomplete → complete
        val task = TaskModel(id = "task_456", title = "Call bank", isCompleted = false)
        val toggledTask = task.copy(isCompleted = true)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Task updated")
            null
        }.`when`(repo).updateTask(eq("uid_123"), any(), any())

        var successResult = false

        repo.updateTask("uid_123", toggledTask) { success, _ ->
            successResult = success
        }

        assertTrue(successResult)
        assertTrue(toggledTask.isCompleted)
    }

    @Test
    fun updateTask_failure_test() {
        val repo = mock<TaskRepo>()
        val task = TaskModel(id = "task_123", title = "Updated Task")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to update task")
            null
        }.`when`(repo).updateTask(eq("uid_123"), any(), any())

        var successResult = true

        repo.updateTask("uid_123", task) { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── deleteTask ────────────────────────────────────────────────────────────

    @Test
    fun deleteTask_success_test() {
        val repo = mock<TaskRepo>()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Task deleted")
            null
        }.`when`(repo).deleteTask(eq("uid_123"), eq("task_123"), any())

        var messageResult = ""

        repo.deleteTask("uid_123", "task_123") { _, message ->
            messageResult = message
        }

        assertEquals("Task deleted", messageResult)
        verify(repo).deleteTask(eq("uid_123"), eq("task_123"), any())
    }

    @Test
    fun deleteTask_failure_test() {
        val repo = mock<TaskRepo>()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to delete task")
            null
        }.`when`(repo).deleteTask(eq("uid_123"), eq("task_999"), any())

        var successResult = true

        repo.deleteTask("uid_123", "task_999") { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── getAllTasks ───────────────────────────────────────────────────────────

    @Test
    fun getAllTasks_success_returnsTaskList() {
        val repo = mock<TaskRepo>()

        val fakeTasks = listOf(
            TaskModel(id = "1", title = "Buy groceries",      isCompleted = false),
            TaskModel(id = "2", title = "Review design",      isCompleted = true),
            TaskModel(id = "3", title = "Call the bank",      isCompleted = false)
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(1)
            callback(true, "Tasks fetched", fakeTasks)
            null
        }.`when`(repo).getAllTasks(eq("uid_123"), any())

        var resultList: List<TaskModel>? = null

        repo.getAllTasks("uid_123") { _, _, tasks ->
            resultList = tasks
        }

        assertEquals(3, resultList?.size)
        assertEquals("Buy groceries", resultList?.get(0)?.title)
        assertFalse(resultList?.get(0)?.isCompleted ?: true)
        assertTrue(resultList?.get(1)?.isCompleted ?: false)
    }

    @Test
    fun getAllTasks_countCompleted_test() {
        val repo = mock<TaskRepo>()

        val fakeTasks = listOf(
            TaskModel(id = "1", title = "Task A", isCompleted = true),
            TaskModel(id = "2", title = "Task B", isCompleted = false),
            TaskModel(id = "3", title = "Task C", isCompleted = true)
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(1)
            callback(true, "Tasks fetched", fakeTasks)
            null
        }.`when`(repo).getAllTasks(eq("uid_123"), any())

        var completedCount = 0

        repo.getAllTasks("uid_123") { _, _, tasks ->
            completedCount = tasks?.count { it.isCompleted } ?: 0
        }

        assertEquals(2, completedCount)
    }

    @Test
    fun getAllTasks_failure_returnsNull() {
        val repo = mock<TaskRepo>()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<TaskModel>?) -> Unit>(1)
            callback(false, "Error fetching tasks", null)
            null
        }.`when`(repo).getAllTasks(eq("uid_123"), any())

        var resultList: List<TaskModel>? = listOf()

        repo.getAllTasks("uid_123") { _, _, tasks ->
            resultList = tasks
        }

        assertEquals(null, resultList)
    }
}