package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.Icons
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PriorityLevel
import com.example.data.Task
import com.example.data.TaskStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TaskCard(
    task: Task,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    val isAlert = isTaskAlert(task)
    
    val borderColor = when (task.priority) {
        PriorityLevel.P1_CRITICAL -> Color(0xFFB3261E)
        PriorityLevel.P2_HIGH -> Color(0xFF6750A4)
        PriorityLevel.P3_MEDIUM -> Color(0xFF0061A4)
        PriorityLevel.P4_LOW -> Color(0xFF2E7D32)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .drawBehind {
                val strokeWidth = 4.dp.toPx()
                drawLine(
                    color = borderColor,
                    start = Offset(0f, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = strokeWidth * 2 // x2 because center drawn
                )
            },
        colors = CardDefaults.cardColors(containerColor = if (isAlert) Color(0xFFFFF1F0) else Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = task.taskName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D1B20),
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                PriorityBadge(task.priority)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE8DEF8), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = task.department,
                        fontSize = 11.sp,
                        color = Color(0xFF21005D)
                    )
                }
                
                val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                val tdcStr = dateFormat.format(Date(task.tentativeDateOfCompletion))
                
                if (isAlert) {
                    val timeDiff = task.tentativeDateOfCompletion - System.currentTimeMillis()
                    val hours = kotlin.math.max(0, timeDiff / (60 * 60 * 1000L))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Icon(
                            Icons.Filled.Timer,
                            contentDescription = "Timer",
                            modifier = Modifier.size(14.dp),
                            tint = Color(0xFFB3261E)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Due in ${hours}h",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB3261E)
                        )
                    }
                } else {
                    Text(
                        text = "TDC: $tdcStr",
                        fontSize = 11.sp,
                        color = Color(0xFF49454F)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFFF1F5F9)) // slate-100
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(24.dp).background(Color(0xFFE2E8F0), CircleShape))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (task.status == TaskStatus.UNDER_REVIEW) "Approver: ${task.reviewer}" else "Owner: ${task.taskOwner}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF49454F)
                    )
                }
                StatusBadge(task.status)
            }
            if (task.completionRating != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "⭐ ${task.completionRating}/5",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF6750A4)
                    )
                }
            }
            content()
        }
    }
}

@Composable
fun PriorityBadge(priority: PriorityLevel) {
    val bgColor: Color
    val textColor: Color
    val text: String
    when (priority) {
        PriorityLevel.P1_CRITICAL -> {
            bgColor = Color(0xFFF9DEDC)
            textColor = Color(0xFF410E0B)
            text = "🔴 P1"
        }
        PriorityLevel.P2_HIGH -> {
            bgColor = Color(0xFFE8DEF8)
            textColor = Color(0xFF21005D)
            text = "🟡 P2"
        }
        PriorityLevel.P3_MEDIUM -> {
            bgColor = Color(0xFFD1E4FF)
            textColor = Color(0xFF001D36)
            text = "🔵 P3"
        }
        PriorityLevel.P4_LOW -> {
            bgColor = Color(0xFFC8E6C9)
            textColor = Color(0xFF1B5E20)
            text = "🟢 P4"
        }
    }
    
    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            fontSize = 9.sp,
            fontWeight = FontWeight.Black,
            color = textColor,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun StatusBadge(status: TaskStatus) {
    when (status) {
        TaskStatus.IN_PROGRESS -> {
            Box(
                modifier = Modifier
                    .background(Color(0xFFF3EDF7), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("In Progress", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
            }
        }
        TaskStatus.UNDER_REVIEW -> {
            Box(
                modifier = Modifier
                    .background(Color.Transparent, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Under Review", 
                    fontSize = 11.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = Color(0xFF6750A4),
                    modifier = Modifier.drawBehind {
                        drawRoundRect(
                            color = Color(0xFF6750A4),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                        )
                    }.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        TaskStatus.BLOCKED -> {
            Text("Blocked", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB3261E))
        }
        TaskStatus.COMPLETED -> {
            Box(
                modifier = Modifier
                    .background(Color(0xFFE6F4EA), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text("Completed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF137333))
            }
        }
        TaskStatus.NOT_STARTED -> {
            Text("Not Started", fontSize = 11.sp, color = Color(0xFF49454F))
        }
    }
}

fun isTaskAlert(task: Task): Boolean {
    if (task.status == TaskStatus.COMPLETED || task.status == TaskStatus.UNDER_REVIEW) return false
    val now = System.currentTimeMillis()
    val timeDiff = task.tentativeDateOfCompletion - now
    val hours24 = 24 * 60 * 60 * 1000L
    // If TDC is in the past, or within 24 hours
    return timeDiff <= hours24
}

fun getPriorityEmoji(priority: PriorityLevel): String {
    return when (priority) {
        PriorityLevel.P1_CRITICAL -> "🔴 P1"
        PriorityLevel.P2_HIGH -> "🟡 P2"
        PriorityLevel.P3_MEDIUM -> "🔵 P3"
        PriorityLevel.P4_LOW -> "🟢 P4"
    }
}

fun getStatusEmoji(status: TaskStatus): String {
    return when (status) {
        TaskStatus.NOT_STARTED -> "⬜"
        TaskStatus.IN_PROGRESS -> "⏳"
        TaskStatus.UNDER_REVIEW -> "👀"
        TaskStatus.COMPLETED -> "✅"
        TaskStatus.BLOCKED -> "🛑"
    }
}

