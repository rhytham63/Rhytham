package com.example.project.repo

import com.example.project.model.NoteModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class NoteRepoImpl : NoteRepo {

    private val db = FirebaseFirestore.getInstance()

    private fun notesRef(userId: String) =
        db.collection("users").document(userId).collection("notes")

    override fun getAllNotes(
        userId: String,
        callback: (Boolean, String, List<NoteModel>?) -> Unit
    ) {
        notesRef(userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    callback(false, error.message ?: "Unknown error", null)
                    return@addSnapshotListener
                }
                val notes = snapshot?.documents?.mapNotNull {
                    it.toObject(NoteModel::class.java)
                } ?: emptyList()
                callback(true, "Notes fetched", notes)
            }
    }

    override fun addNote(
        userId: String,
        note: NoteModel,
        callback: (Boolean, String) -> Unit
    ) {
        val ref = notesRef(userId).document()
        val newNote = note.copy(id = ref.id)
        ref.set(newNote)
            .addOnSuccessListener { callback(true, "Note added") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to add note") }
    }

    override fun updateNote(
        userId: String,
        note: NoteModel,
        callback: (Boolean, String) -> Unit
    ) {
        notesRef(userId).document(note.id).set(note)
            .addOnSuccessListener { callback(true, "Note updated") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to update note") }
    }

    override fun deleteNote(
        userId: String,
        noteId: String,
        callback: (Boolean, String) -> Unit
    ) {
        notesRef(userId).document(noteId).delete()
            .addOnSuccessListener { callback(true, "Note deleted") }
            .addOnFailureListener { callback(false, it.message ?: "Failed to delete note") }
    }
}
