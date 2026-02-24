package com.example.project.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class NoteModel(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val category: String = "General",
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable