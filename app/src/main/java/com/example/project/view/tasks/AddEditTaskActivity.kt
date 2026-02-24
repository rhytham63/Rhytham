package com.example.project.view.tasks

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.project.R
import com.example.project.model.TaskModel
import com.example.project.viewmodel.TaskViewModel
import com.google.firebase.auth.FirebaseAuth

class AddEditTaskActivity : ComponentActivity() {

    private lateinit var taskViewModel: TaskViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        taskViewModel = ViewModelProvider(this)[TaskViewModel::class.java]
        val existingTask = intent.getParcelableExtra<TaskModel>("task")

        setContent {
            AddEditTaskScreen(
                taskViewModel = taskViewModel,
                existingTask = existingTask,
                onDone = { finish() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskScreen(
    taskViewModel: TaskViewModel,
    existingTask: TaskModel?,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

    val isEditMode = existingTask != null
    var title by remember { mutableStateOf(existingTask?.title ?: "") }

    val isLoading by taskViewModel.isLoading.observeAsState(false)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (isEditMode) "Edit Task" else "New Task",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_arrow_back_24),
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF00B4DB),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFFF5F8F8)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Task Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00B4DB),
                    focusedLabelColor = Color(0xFF00B4DB),
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                ),
                singleLine = true,
                enabled = !isLoading
            )

            Spacer(Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    if (title.isBlank()) {
                        Toast.makeText(context, "Task title cannot be empty", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val task = TaskModel(
                        id = existingTask?.id ?: "",
                        title = title.trim(),
                        isCompleted = existingTask?.isCompleted ?: false,
                        timestamp = System.currentTimeMillis()
                    )
                    if (isEditMode) {
                        taskViewModel.updateTask(uid, task) { success, message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            if (success) onDone()
                        }
                    } else {
                        taskViewModel.addTask(uid, task) { success, message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            if (success) onDone()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B4DB)),
                shape = RoundedCornerShape(26.dp),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        if (isEditMode) "UPDATE TASK" else "SAVE TASK",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Delete Button (edit mode only)
            if (isEditMode) {
                OutlinedButton(
                    onClick = {
                        taskViewModel.deleteTask(uid, existingTask!!.id) { success, message ->
                            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                            if (success) onDone()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    enabled = !isLoading
                ) {
                    Text("DELETE TASK", fontWeight = FontWeight.Bold, color = Color.Red)
                }
            }
        }
    }
}