package com.example.project

import com.example.project.model.NoteModel
import com.example.project.model.TaskModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelTest {

    // ── NoteModel ─────────────────────────────────────────────────────────────

    @Test
    fun noteModel_defaultValues_areCorrect() {
        val note = NoteModel()
        assertEquals("", note.id)
        assertEquals("", note.title)
        assertEquals("", note.content)
        assertEquals("General", note.category)
        assertTrue(note.timestamp > 0)
    }

    @Test
    fun noteModel_customValues_areSetCorrectly() {
        val note = NoteModel(
            id        = "note_001",
            title     = "Project Ideas",
            content   = "AI features for next release",
            category  = "Work",
            timestamp = 1700000000000L
        )
        assertEquals("note_001",                    note.id)
        assertEquals("Project Ideas",               note.title)
        assertEquals("AI features for next release",note.content)
        assertEquals("Work",                        note.category)
        assertEquals(1700000000000L,                note.timestamp)
    }

    @Test
    fun noteModel_copy_updatesCorrectly() {
        val original = NoteModel(id = "n1", title = "Old Title", content = "Old Content")
        val updated  = original.copy(title = "New Title")

        assertEquals("n1",         updated.id)
        assertEquals("New Title",  updated.title)
        assertEquals("Old Content",updated.content)
    }

    @Test
    fun noteModel_equality_sameValues_areEqual() {
        val note1 = NoteModel(id = "n1", title = "A", content = "B", category = "Work", timestamp = 100L)
        val note2 = NoteModel(id = "n1", title = "A", content = "B", category = "Work", timestamp = 100L)
        assertEquals(note1, note2)
    }

    @Test
    fun noteModel_equality_differentValues_areNotEqual() {
        val note1 = NoteModel(id = "n1", title = "A")
        val note2 = NoteModel(id = "n2", title = "B")
        assertNotEquals(note1, note2)
    }

    @Test
    fun noteModel_categoryDefault_isGeneral() {
        val note = NoteModel(id = "n1", title = "Test")
        assertEquals("General", note.category)
    }

    // ── TaskModel ─────────────────────────────────────────────────────────────

    @Test
    fun taskModel_defaultValues_areCorrect() {
        val task = TaskModel()
        assertEquals("", task.id)
        assertEquals("", task.title)
        assertFalse(task.isCompleted)
        assertTrue(task.timestamp > 0)
    }

    @Test
    fun taskModel_customValues_areSetCorrectly() {
        val task = TaskModel(
            id          = "task_001",
            title       = "Buy groceries",
            isCompleted = false,
            timestamp   = 1700000000000L
        )
        assertEquals("task_001",        task.id)
        assertEquals("Buy groceries",   task.title)
        assertFalse(task.isCompleted)
        assertEquals(1700000000000L,    task.timestamp)
    }

    @Test
    fun taskModel_toggleComplete_copy_works() {
        val task    = TaskModel(id = "t1", title = "Call bank", isCompleted = false)
        val toggled = task.copy(isCompleted = true)

        assertFalse(task.isCompleted)    // original unchanged
        assertTrue(toggled.isCompleted)  // copy updated
        assertEquals(task.id,    toggled.id)
        assertEquals(task.title, toggled.title)
    }

    @Test
    fun taskModel_equality_sameValues_areEqual() {
        val task1 = TaskModel(id = "t1", title = "A", isCompleted = false, timestamp = 100L)
        val task2 = TaskModel(id = "t1", title = "A", isCompleted = false, timestamp = 100L)
        assertEquals(task1, task2)
    }

    @Test
    fun taskModel_equality_differentCompletion_areNotEqual() {
        val task1 = TaskModel(id = "t1", title = "A", isCompleted = false)
        val task2 = TaskModel(id = "t1", title = "A", isCompleted = true)
        assertNotEquals(task1, task2)
    }

    @Test
    fun taskModel_completedTask_isCompletedTrue() {
        val task = TaskModel(id = "t2", title = "Review design", isCompleted = true)
        assertTrue(task.isCompleted)
    }
}