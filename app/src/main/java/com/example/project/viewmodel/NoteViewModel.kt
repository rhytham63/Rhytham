package com.example.project.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.project.model.NoteModel
import com.example.project.repo.NoteRepoImpl

class NoteViewModel : ViewModel() {

    private val repo = NoteRepoImpl()

    private val _notes = MutableLiveData<List<NoteModel>?>()
    val notes: MutableLiveData<List<NoteModel>?> get() = _notes

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: MutableLiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: MutableLiveData<String?> get() = _error

    fun getAllNotes(userId: String) {
        _isLoading.postValue(true)
        repo.getAllNotes(userId) { success, message, noteList ->
            _isLoading.postValue(false)
            if (success) {
                _notes.postValue(noteList)
            } else {
                _error.postValue(message)
            }
        }
    }

    fun addNote(userId: String, note: NoteModel, callback: (Boolean, String) -> Unit) {
        _isLoading.postValue(true)
        repo.addNote(userId, note) { success, message ->
            _isLoading.postValue(false)
            callback(success, message)
        }
    }

    fun updateNote(userId: String, note: NoteModel, callback: (Boolean, String) -> Unit) {
        _isLoading.postValue(true)
        repo.updateNote(userId, note) { success, message ->
            _isLoading.postValue(false)
            callback(success, message)
        }
    }

    fun deleteNote(userId: String, noteId: String, callback: (Boolean, String) -> Unit) {
        _isLoading.postValue(true)
        repo.deleteNote(userId, noteId) { success, message ->
            _isLoading.postValue(false)
            callback(success, message)
        }
    }
}