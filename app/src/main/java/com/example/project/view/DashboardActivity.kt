package com.example.project.view


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.R

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DashboardScreen()
        }
    }
}

@Composable
fun DashboardScreen() {
    var selectedIcon by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Main Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 100.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Welcome!",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF00B4DB)
            )
        }

        // Bottom Icons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .padding(horizontal = 60.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Icon
            IconButton(
                onClick = { selectedIcon = 0 },
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = if (selectedIcon == 0) Color(0xFF00B4DB) else Color.Transparent,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_home_24),
                    contentDescription = "Home",
                    tint = if (selectedIcon == 0) Color.White else Color.Gray,
                    modifier = Modifier.size(30.dp)
                )
            }

            // Notification Icon
            IconButton(
                onClick = { selectedIcon = 1 },
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = if (selectedIcon == 1) Color(0xFF00B4DB) else Color.Transparent,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_notifications_24),
                    contentDescription = "Notification",
                    tint = if (selectedIcon == 1) Color.White else Color.Gray,
                    modifier = Modifier.size(30.dp)
                )
            }

            // Profile Icon
            IconButton(
                onClick = { selectedIcon = 2 },
                modifier = Modifier
                    .size(60.dp)
                    .background(
                        color = if (selectedIcon == 2) Color(0xFF00B4DB) else Color.Transparent,
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(R.drawable.baseline_person_24),
                    contentDescription = "Profile",
                    tint = if (selectedIcon == 2) Color.White else Color.Gray,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    DashboardScreen()
}