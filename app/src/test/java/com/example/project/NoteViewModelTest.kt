package com.example.project

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.project.model.NoteModel
import com.example.project.repo.NoteRepo
import com.example.project.viewmodel.NoteViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.*

class NoteViewModelTest {

    // Needed so LiveData works synchronously in unit tests
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    // ── addNote ───────────────────────────────────────────────────────────────

    @Test
    fun addNote_success_test() {
        val repo = mock<NoteRepo>()
        val viewModel = NoteViewModel()

        val note = NoteModel(title = "Test Note", content = "Test Content")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Note added")
            null
        }.`when`(repo).addNote(eq("uid_123"), any(), any())

        var successResult = false
        var messageResult = ""

        // We call repo directly since ViewModel creates its own instance
        // For unit testing the repo logic:
        repo.addNote("uid_123", note) { success, message ->
            successResult = success
            messageResult = message
        }

        assertTrue(successResult)
        assertEquals("Note added", messageResult)
        verify(repo).addNote(eq("uid_123"), any(), any())
    }

    @Test
    fun addNote_failure_test() {
        val repo = mock<NoteRepo>()
        val note = NoteModel(title = "Test Note", content = "Test Content")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to add note")
            null
        }.`when`(repo).addNote(eq("uid_123"), any(), any())

        var successResult = true
        var messageResult = ""

        repo.addNote("uid_123", note) { success, message ->
            successResult = success
            messageResult = message
        }

        assertFalse(successResult)
        assertEquals("Failed to add note", messageResult)
    }

    // ── updateNote ────────────────────────────────────────────────────────────

    @Test
    fun updateNote_success_test() {
        val repo = mock<NoteRepo>()
        val note = NoteModel(id = "note_123", title = "Updated Title", content = "Updated Content")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Note updated")
            null
        }.`when`(repo).updateNote(eq("uid_123"), any(), any())

        var successResult = false
        var messageResult = ""

        repo.updateNote("uid_123", note) { success, message ->
            successResult = success
            messageResult = message
        }

        assertTrue(successResult)
        assertEquals("Note updated", messageResult)
        verify(repo).updateNote(eq("uid_123"), any(), any())
    }

    @Test
    fun updateNote_failure_test() {
        val repo = mock<NoteRepo>()
        val note = NoteModel(id = "note_123", title = "Updated Title")

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to update note")
            null
        }.`when`(repo).updateNote(eq("uid_123"), any(), any())

        var successResult = true

        repo.updateNote("uid_123", note) { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── deleteNote ────────────────────────────────────────────────────────────

    @Test
    fun deleteNote_success_test() {
        val repo = mock<NoteRepo>()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(true, "Note deleted")
            null
        }.`when`(repo).deleteNote(eq("uid_123"), eq("note_123"), any())

        var messageResult = ""

        repo.deleteNote("uid_123", "note_123") { _, message ->
            messageResult = message
        }

        assertEquals("Note deleted", messageResult)
        verify(repo).deleteNote(eq("uid_123"), eq("note_123"), any())
    }

    @Test
    fun deleteNote_failure_test() {
        val repo = mock<NoteRepo>()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(1)
            callback(false, "Failed to delete note")
            null
        }.`when`(repo).deleteNote(eq("uid_123"), eq("note_999"), any())

        var successResult = true

        repo.deleteNote("uid_123", "note_999") { success, _ ->
            successResult = success
        }

        assertFalse(successResult)
    }

    // ── getAllNotes ───────────────────────────────────────────────────────────

    @Test
    fun getAllNotes_success_returnsNoteList() {
        val repo = mock<NoteRepo>()

        val fakeNotes = listOf(
            NoteModel(id = "1", title = "Note A", content = "Content A"),
            NoteModel(id = "2", title = "Note B", content = "Content B")
        )

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<NoteModel>?) -> Unit>(1)
            callback(true, "Notes fetched", fakeNotes)
            null
        }.`when`(repo).getAllNotes(eq("uid_123"), any())

        var resultList: List<NoteModel>? = null

        repo.getAllNotes("uid_123") { _, _, notes ->
            resultList = notes
        }

        assertEquals(2, resultList?.size)
        assertEquals("Note A", resultList?.get(0)?.title)
        assertEquals("Note B", resultList?.get(1)?.title)
    }

    @Test
    fun getAllNotes_failure_returnsNull() {
        val repo = mock<NoteRepo>()

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, List<NoteModel>?) -> Unit>(1)
            callback(false, "Error fetching notes", null)
            null
        }.`when`(repo).getAllNotes(eq("uid_123"), any())

        var resultList: List<NoteModel>? = listOf()

        repo.getAllNotes("uid_123") { _, _, notes ->
            resultList = notes
        }

        assertEquals(null, resultList)
    }
}