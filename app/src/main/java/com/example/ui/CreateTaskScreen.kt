package com.example.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PriorityLevel
import com.example.data.Task
import com.example.data.TaskStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskScreen(
    onTaskCreated: (Task) -> Unit,
    onCancel: () -> Unit
) {
    var taskName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var taskOwner by remember { mutableStateOf("") }
    var reviewer by remember { mutableStateOf("") }
    
    var priority by remember { mutableStateOf(PriorityLevel.P3_MEDIUM) }
    var priorityExpanded by remember { mutableStateOf(false) }
    
    var status by remember { mutableStateOf(TaskStatus.NOT_STARTED) }
    var statusExpanded by remember { mutableStateOf(false) }
    
    // Quick Date entry as MM/dd/yyyy for simplicity
    val defaultDate = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(Date(System.currentTimeMillis() + 86400000))
    var dateStr by remember { mutableStateOf(defaultDate) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Create New Task",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        OutlinedTextField(
            value = taskName,
            onValueChange = { taskName = it },
            label = { Text("Task Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Department Dropdown
        val departments = listOf(
            "Business Development", "Retail Credit", "Corporate Credit",
            "Operation Banking", "Advertising", "Social Media Dept.",
            "Insurance", "Mutual Fund", "Deposit Section", "Legal"
        )
        var departmentExpanded by remember { mutableStateOf(false) }

        ExposedDropdownMenuBox(
            expanded = departmentExpanded,
            onExpandedChange = { departmentExpanded = !departmentExpanded }
        ) {
            OutlinedTextField(
                value = department,
                onValueChange = {},
                readOnly = true,
                label = { Text("Department") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = departmentExpanded) },
                modifier = Modifier.menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = departmentExpanded,
                onDismissRequest = { departmentExpanded = false }
            ) {
                departments.forEach { dept ->
                    DropdownMenuItem(
                        text = { Text(dept) },
                        onClick = {
                            department = dept
                            departmentExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = taskOwner,
            onValueChange = { taskOwner = it },
            label = { Text("Task Owner") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = reviewer,
            onValueChange = { reviewer = it },
            label = { Text("Reviewer / Approver") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Priority Dropdown
        ExposedDropdownMenuBox(
            expanded = priorityExpanded,
            onExpandedChange = { priorityExpanded = !priorityExpanded }
        ) {
            OutlinedTextField(
                value = getPriorityEmoji(priority),
                onValueChange = {},
                readOnly = true,
                label = { Text("Priority Level") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priorityExpanded) },
                modifier = Modifier.menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = priorityExpanded,
                onDismissRequest = { priorityExpanded = false }
            ) {
                PriorityLevel.values().forEach { level ->
                    DropdownMenuItem(
                        text = { Text(getPriorityEmoji(level)) },
                        onClick = {
                            priority = level
                            priorityExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Status Dropdown
        ExposedDropdownMenuBox(
            expanded = statusExpanded,
            onExpandedChange = { statusExpanded = !statusExpanded }
        ) {
            OutlinedTextField(
                value = getStatusEmoji(status) + " " + status.name,
                onValueChange = {},
                readOnly = true,
                label = { Text("Status") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusExpanded) },
                modifier = Modifier.menuAnchor(androidx.compose.material3.MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = statusExpanded,
                onDismissRequest = { statusExpanded = false }
            ) {
                TaskStatus.values().forEach { stat ->
                    DropdownMenuItem(
                        text = { Text(getStatusEmoji(stat) + " " + stat.name) },
                        onClick = {
                            status = stat
                            statusExpanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = dateStr,
            onValueChange = { dateStr = it },
            label = { Text("Tentative Date of Completion (MM/dd/yyyy)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val tdc = try {
                    SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).parse(dateStr)?.time ?: System.currentTimeMillis()
                } catch (e: Exception) {
                    System.currentTimeMillis()
                }
                
                val newTask = Task(
                    taskName = taskName,
                    department = department,
                    taskOwner = taskOwner,
                    reviewer = reviewer,
                    priority = priority,
                    status = status,
                    tentativeDateOfCompletion = tdc
                )
                onTaskCreated(newTask)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Task")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}
