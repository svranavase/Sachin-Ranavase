package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PriorityLevel
import com.example.data.Task
import com.example.data.TaskStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: TaskViewModel) {
    val tasks by viewModel.allTasks.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFDF8FD))) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFEADDFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Analytics, contentDescription = null, tint = Color(0xFF21005D))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("BD Ops Assistant", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D1B20))
                    val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
                    Text(dateFormat.format(Date()), fontSize = 12.sp, color = Color(0xFF49454F))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { }) {
                    Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color(0xFF49454F))
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(Color(0xFF6750A4), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("JD", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Quick Stats
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickStatCard(
                title = "P1 CRITICAL",
                count = tasks.count { it.priority == PriorityLevel.P1_CRITICAL }.toString().padStart(2, '0'),
                titleColor = Color(0xFFB3261E),
                modifier = Modifier.weight(1f)
            )
            QuickStatCard(
                title = "REVIEW",
                count = tasks.count { it.status == TaskStatus.UNDER_REVIEW }.toString().padStart(2, '0'),
                titleColor = Color(0xFF6750A4),
                modifier = Modifier.weight(1f)
            )
            QuickStatCard(
                title = "BLOCKED",
                count = tasks.count { it.status == TaskStatus.BLOCKED }.toString().padStart(2, '0'),
                titleColor = Color(0xFF49454F),
                modifier = Modifier.weight(1f)
            )
        }

        // Dashboard List Title
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ACTIVE DASHBOARD", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF49454F), letterSpacing = 1.sp)
            Text("VIEW ALL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
        }

        if (tasks.isEmpty()) {
            Text(
                text = "No active tasks. Create one using the + button.",
                modifier = Modifier.padding(16.dp),
                color = Color(0xFF49454F)
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                val tasksByOwner = tasks.groupBy { it.taskOwner }
                tasksByOwner.forEach { (owner, ownerTasks) ->
                    item {
                        Text(
                            text = "Owner: $owner",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6750A4),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(ownerTasks, key = { it.id }) { task ->
                        TaskCard(task = task)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickStatCard(title: String, count: String, titleColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = titleColor, letterSpacing = 0.5.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(count, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D1B20))
        }
    }
}

