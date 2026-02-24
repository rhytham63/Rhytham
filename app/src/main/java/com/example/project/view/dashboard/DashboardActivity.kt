package com.example.project.view.dashboard

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import coil.compose.AsyncImage
import com.example.project.R
import com.example.project.model.NoteModel
import com.example.project.model.TaskModel
import com.example.project.view.notes.AddEditNoteActivity
import com.example.project.view.notes.NotesActivity
import com.example.project.view.tasks.AddEditTaskActivity
import com.example.project.view.tasks.TasksActivity
import com.example.project.viewmodel.NoteViewModel
import com.example.project.viewmodel.TaskViewModel
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.*

// ─── Brand Colors ────────────────────────────────────────────────────────────
val Primary      = Color(0xFF00B2D6)
val BgLight      = Color(0xFFF5F8F8)
val CardWhite    = Color.White
val TextDark     = Color(0xFF0F2023)
val TextGray     = Color(0xFF64748B)
val TextLtGray   = Color(0xFF94A3B8)
val BorderLight  = Color(0xFFF1F5F9)
val BorderDark   = Color(0xFF1E293B)

class DashboardActivity : ComponentActivity() {

    private lateinit var noteViewModel: NoteViewModel
    private lateinit var taskViewModel: TaskViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        noteViewModel = ViewModelProvider(this)[NoteViewModel::class.java]
        taskViewModel = ViewModelProvider(this)[TaskViewModel::class.java]

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: run {
            finish(); return
        }

        noteViewModel.getAllNotes(uid)
        taskViewModel.getAllTasks(uid)

        setContent {
            DashboardScreen(
                noteViewModel = noteViewModel,
                taskViewModel = taskViewModel,
                uid = uid
            )
        }
    }
}

// ─── Root Screen ─────────────────────────────────────────────────────────────
@Composable
fun DashboardScreen(
    noteViewModel: NoteViewModel,
    taskViewModel: TaskViewModel,
    uid: String
) {
    val context = LocalContext.current

    val notes by noteViewModel.notes.observeAsState(emptyList())
    val tasks  by taskViewModel.tasks.observeAsState(emptyList())

    // Selected bottom-nav tab: 0=Home,1=Notes,2=Tasks,3=Settings
    var selectedTab by remember { mutableIntStateOf(0) }

    // Current user display name from Firebase
    val user = FirebaseAuth.getInstance().currentUser
    val displayName = user?.displayName?.ifBlank { "there" } ?: "there"
    val photoUrl    = user?.photoUrl?.toString()

    // Today's date string
    val todayStr = remember {
        SimpleDateFormat("EEEE, MMM dd", Locale.getDefault()).format(Date())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ── Top Header ──────────────────────────────────────────────────
            DashboardHeader(
                displayName = displayName,
                photoUrl    = photoUrl,
                todayStr    = todayStr
            )

            // ── Scrollable Body ─────────────────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 80.dp) // space for bottom nav
            ) {
                // Stats Row
                StatsRow(
                    taskCount = tasks?.count { !it.isCompleted } ?: 0,
                    noteCount = notes?.size ?: 0
                )

                Spacer(Modifier.height(8.dp))

                // ── Tasks Section ────────────────────────────────────────────
                SectionHeader(
                    title    = "My Tasks",
                    btnLabel = "Task",
                    btnIcon  = R.drawable.baseline_add_24,
                    btnColor = Primary,
                    onBtnClick = {
                        context.startActivity(Intent(context, AddEditTaskActivity::class.java))
                    },
                    onTitleClick = {
                        context.startActivity(Intent(context, TasksActivity::class.java))
                    }
                )

                Spacer(Modifier.height(8.dp))

                if (tasks.isNullOrEmpty()) {
                    EmptyHint(
                        icon    = R.drawable.baseline_check_circle_24,
                        message = "No tasks yet — tap + to add one"
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Show max 3 on dashboard for overview
                        tasks!!.take(3).forEach { task ->
                            DashboardTaskRow(
                                task = task,
                                onToggle = {
                                    val updated = task.copy(isCompleted = !task.isCompleted)
                                    taskViewModel.updateTask(uid, updated) { _, _ -> }
                                },
                                onEdit = {
                                    val intent = Intent(context, AddEditTaskActivity::class.java)
                                    intent.putExtra("task", task)
                                    context.startActivity(intent)
                                },
                                onDelete = {
                                    taskViewModel.deleteTask(uid, task.id) { success, msg ->
                                        if (!success) Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                        if ((tasks?.size ?: 0) > 3) {
                            Text(
                                text = "View all ${tasks!!.size} tasks →",
                                color = Primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(top = 4.dp, start = 4.dp)
                                    .clickable {
                                        context.startActivity(Intent(context, TasksActivity::class.java))
                                    }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ── Notes Section ────────────────────────────────────────────
                SectionHeader(
                    title    = "My Notes",
                    btnLabel = "Note",
                    btnIcon  = R.drawable.baseline_edit_24,
                    btnColor = TextDark,
                    onBtnClick = {
                        context.startActivity(Intent(context, AddEditNoteActivity::class.java))
                    },
                    onTitleClick = {
                        context.startActivity(Intent(context, NotesActivity::class.java))
                    }
                )

                Spacer(Modifier.height(8.dp))

                if (notes.isNullOrEmpty()) {
                    EmptyHint(
                        icon    = R.drawable.baseline_description_24,
                        message = "No notes yet — tap Note to add one"
                    )
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        notes!!.take(3).forEach { note ->
                            DashboardNoteCard(
                                note = note,
                                onView = {
                                    val intent = Intent(context, AddEditNoteActivity::class.java)
                                    intent.putExtra("note", note)
                                    context.startActivity(intent)
                                },
                                onEdit = {
                                    val intent = Intent(context, AddEditNoteActivity::class.java)
                                    intent.putExtra("note", note)
                                    context.startActivity(intent)
                                }
                            )
                        }
                        if ((notes?.size ?: 0) > 3) {
                            Text(
                                text = "View all ${notes!!.size} notes →",
                                color = Primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .padding(top = 4.dp, start = 4.dp)
                                    .clickable {
                                        context.startActivity(Intent(context, NotesActivity::class.java))
                                    }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }

        // ── Bottom Navigation Bar ────────────────────────────────────────────
        BottomNavBar(
            selectedTab = selectedTab,
            modifier    = Modifier.align(Alignment.BottomCenter),
            onTabSelected = { tab ->
                selectedTab = tab
                when (tab) {
                    1 -> context.startActivity(Intent(context, NotesActivity::class.java))
                    2 -> context.startActivity(Intent(context, TasksActivity::class.java))
                    3 -> Toast.makeText(context, "Settings coming soon", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}

// ─── Header ──────────────────────────────────────────────────────────────────
@Composable
fun DashboardHeader(displayName: String, photoUrl: String?, todayStr: String) {
    Surface(
        color     = CardWhite,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile picture
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .border(2.dp, Primary.copy(alpha = 0.25f), CircleShape)
                    .background(Primary.copy(alpha = 0.1f))
            ) {
                if (!photoUrl.isNullOrBlank()) {
                    AsyncImage(
                        model              = photoUrl,
                        contentDescription = "Profile",
                        contentScale       = ContentScale.Crop,
                        modifier           = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        painter           = painterResource(R.drawable.baseline_person_24),
                        contentDescription = "Profile",
                        tint              = Primary,
                        modifier          = Modifier
                            .align(Alignment.Center)
                            .size(26.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Greeting
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = "Hello, $displayName!",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 17.sp,
                    color      = TextDark
                )
                Text(
                    text     = todayStr,
                    fontSize = 12.sp,
                    color    = TextGray
                )
            }

            // Notification bell
            IconButton(onClick = { }) {
                Icon(
                    painter           = painterResource(R.drawable.baseline_notifications_24),
                    contentDescription = "Notifications",
                    tint              = TextGray
                )
            }
        }
    }
}

// ─── Stats Row ────────────────────────────────────────────────────────────────
@Composable
fun StatsRow(taskCount: Int, noteCount: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tasks stat
        StatCard(
            modifier    = Modifier.weight(1f),
            label       = "TASKS",
            count       = taskCount,
            subLabel    = "Active today",
            iconRes     = R.drawable.baseline_check_circle_24,
            accentColor = Primary,
            bgColor     = Primary.copy(alpha = 0.08f),
            borderColor = Primary.copy(alpha = 0.18f)
        )
        // Notes stat
        StatCard(
            modifier    = Modifier.weight(1f),
            label       = "NOTES",
            count       = noteCount,
            subLabel    = "New entries",
            iconRes     = R.drawable.baseline_description_24,
            accentColor = TextGray,
            bgColor     = Color(0xFFF8FAFC),
            borderColor = BorderLight
        )
    }
}

@Composable
fun StatCard(
    modifier    : Modifier,
    label       : String,
    count       : Int,
    subLabel    : String,
    iconRes     : Int,
    accentColor : Color,
    bgColor     : Color,
    borderColor : Color
) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = bgColor),
        border    = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter           = painterResource(iconRes),
                    contentDescription = null,
                    tint              = accentColor,
                    modifier          = Modifier.size(16.dp)
                )
                Text(
                    text       = label,
                    color      = accentColor,
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text       = count.toString(),
                color      = TextDark,
                fontSize   = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text     = subLabel,
                color    = TextLtGray,
                fontSize = 11.sp
            )
        }
    }
}

// ─── Section Header ───────────────────────────────────────────────────────────
@Composable
fun SectionHeader(
    title      : String,
    btnLabel   : String,
    btnIcon    : Int,
    btnColor   : Color,
    onBtnClick : () -> Unit,
    onTitleClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(
            text      = title,
            fontSize  = 19.sp,
            fontWeight = FontWeight.Bold,
            color     = TextDark,
            modifier  = Modifier.clickable { onTitleClick() }
        )
        Button(
            onClick = onBtnClick,
            colors  = ButtonDefaults.buttonColors(containerColor = btnColor),
            shape   = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.height(34.dp)
        ) {
            Icon(
                painter           = painterResource(btnIcon),
                contentDescription = null,
                modifier          = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(btnLabel, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// ─── Task Row (matches Figma exactly) ────────────────────────────────────────
@Composable
fun DashboardTaskRow(
    task    : TaskModel,
    onToggle: () -> Unit,
    onEdit  : () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(14.dp),
        colors    = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        border    = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            Checkbox(
                checked    = task.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor   = Primary,
                    uncheckedColor = TextLtGray
                ),
                modifier = Modifier.size(20.dp)
            )

            Spacer(Modifier.width(10.dp))

            // Title
            Text(
                text           = task.title,
                fontSize       = 14.sp,
                fontWeight     = FontWeight.Medium,
                color          = if (task.isCompleted) TextLtGray else Color(0xFF334155),
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                maxLines       = 1,
                overflow       = TextOverflow.Ellipsis,
                modifier       = Modifier.weight(1f)
            )

            // Edit icon
            IconButton(
                onClick  = onEdit,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painter           = painterResource(R.drawable.baseline_edit_24),
                    contentDescription = "Edit",
                    tint              = TextLtGray,
                    modifier          = Modifier.size(17.dp)
                )
            }

            // Delete icon
            IconButton(
                onClick  = onDelete,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    painter           = painterResource(R.drawable.baseline_delete_24),
                    contentDescription = "Delete",
                    tint              = TextLtGray,
                    modifier          = Modifier.size(17.dp)
                )
            }
        }
    }
}

// ─── Note Card (matches Figma exactly) ───────────────────────────────────────
@Composable
fun DashboardNoteCard(
    note  : NoteModel,
    onView: () -> Unit,
    onEdit: () -> Unit
) {
    val timeAgoStr = remember(note.timestamp) { timeAgo(note.timestamp) }
    val (categoryColor, categoryBg) = when (note.category.lowercase()) {
        "work"     -> Pair(Primary,            Primary.copy(alpha = 0.10f))
        "personal" -> Pair(Color(0xFFF59E0B),  Color(0xFFF59E0B).copy(alpha = 0.10f))
        else       -> Pair(Color(0xFF8B5CF6),  Color(0xFF8B5CF6).copy(alpha = 0.10f))
    }

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = CardWhite),
        border    = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Title row + action icons
            Row(
                modifier          = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text       = note.title,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    color      = TextDark,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis,
                    modifier   = Modifier.weight(1f)
                )
                Row {
                    // View icon
                    IconButton(
                        onClick  = onView,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            painter           = painterResource(R.drawable.baseline_visibility_24),
                            contentDescription = "View",
                            tint              = TextLtGray,
                            modifier          = Modifier.size(18.dp)
                        )
                    }
                    // Edit icon
                    IconButton(
                        onClick  = onEdit,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            painter           = painterResource(R.drawable.baseline_edit_24),
                            contentDescription = "Edit",
                            tint              = TextLtGray,
                            modifier          = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Content preview
            Text(
                text     = note.content,
                fontSize = 13.sp,
                color    = TextGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
            Spacer(Modifier.height(8.dp))

            // Category badge + timestamp
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = note.category.uppercase(),
                    fontSize   = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color      = categoryColor,
                    letterSpacing = 0.8.sp,
                    modifier   = Modifier
                        .background(categoryBg, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
                Text(
                    text      = "Updated $timeAgoStr",
                    fontSize  = 10.sp,
                    color     = TextLtGray,
                    fontStyle = FontStyle.Italic
                )
            }
        }
    }
}

// ─── Empty Hint ───────────────────────────────────────────────────────────────
@Composable
fun EmptyHint(icon: Int, message: String) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            painter           = painterResource(icon),
            contentDescription = null,
            tint              = TextLtGray,
            modifier          = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(message, color = TextLtGray, fontSize = 13.sp)
    }
}

// ─── Bottom Navigation Bar ────────────────────────────────────────────────────
@Composable
fun BottomNavBar(
    selectedTab  : Int,
    modifier     : Modifier = Modifier,
    onTabSelected: (Int) -> Unit
) {
    val tabs = listOf(
        Triple("Home",     R.drawable.baseline_home_24,         0),
        Triple("Notes",    R.drawable.baseline_description_24,  1),
        Triple("Tasks",    R.drawable.baseline_check_circle_24, 2),
        Triple("Settings", R.drawable.baseline_settings_24,     3)
    )

    Surface(
        modifier        = modifier.fillMaxWidth(),
        color           = CardWhite.copy(alpha = 0.97f),
        shadowElevation = 16.dp,
        tonalElevation  = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            tabs.forEach { (label, iconRes, index) ->
                val isSelected = selectedTab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(index) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        painter           = painterResource(iconRes),
                        contentDescription = label,
                        tint              = if (isSelected) Primary else TextLtGray,
                        modifier          = Modifier.size(24.dp)
                    )
                    Text(
                        text       = label,
                        fontSize   = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        color      = if (isSelected) Primary else TextLtGray
                    )
                }
            }
        }
    }
}

// ─── Helper: time ago string ──────────────────────────────────────────────────
fun timeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val minutes = diff / 60_000
    val hours   = minutes / 60
    val days    = hours / 24
    return when {
        minutes < 1  -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours   < 24 -> "${hours}h ago"
        days    < 7  -> "${days}d ago"
        else         -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date(timestamp))
    }
}