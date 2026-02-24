package com.example.project.repo

import com.example.project.model.NoteModel

interface NoteRepo {
    fun getAllNotes(userId: String, callback: (Boolean, String, List<NoteModel>?) -> Unit)
    fun addNote(userId: String, note: NoteModel, callback: (Boolean, String) -> Unit)
    fun updateNote(userId: String, note: NoteModel, callback: (Boolean, String) -> Unit)
    fun deleteNote(userId: String, noteId: String, callback: (Boolean, String) -> Unit)
}