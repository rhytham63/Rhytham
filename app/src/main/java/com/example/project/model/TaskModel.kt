package com.example.project.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class TaskModel(
    val id: String = "",
    val title: String = "",
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable