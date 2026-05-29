package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.Task
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskDialog(
    taskToEdit: Task?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, category: String, priority: String, dueDate: Long, assignedTo: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember { mutableStateOf(taskToEdit?.description ?: "") }
    var category by remember { mutableStateOf(taskToEdit?.category ?: "Work") }
    var priority by remember { mutableStateOf(taskToEdit?.priority ?: "Medium") }
    var assignedTo by remember { mutableStateOf(taskToEdit?.assignedTo ?: "Me") }
    
    // Quick Date Options
    val todayMs = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 17)
            set(Calendar.MINUTE, 0)
        }.timeInMillis
    }
    val tomorrowMs = todayMs + 86400000
    val threeDaysMs = todayMs + 86400000 * 3
    val nextWeekMs = todayMs + 86400000 * 7

    var selectedDateMs by remember {
        mutableStateOf(taskToEdit?.dueDate ?: tomorrowMs)
    }

    val categories = listOf("Work", "Personal", "Design", "Code", "Meeting")
    val priorities = listOf("Low", "Medium", "High", "Critical")
    val assignees = listOf("Me", "Sarah K.", "David L.")

    var showValidationError by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
            modifier = modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
                .padding(vertical = 16.dp)
                .testTag("add_edit_task_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (taskToEdit == null) "Create Sync Task" else "Edit Core Replica",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("dialog_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss configuration"
                        )
                    }
                }

                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { 
                        title = it
                        if (it.isNotBlank()) showValidationError = false
                    },
                    label = { Text("Task Title *") },
                    placeholder = { Text("Enter task description name") },
                    singleLine = true,
                    isError = showValidationError && title.isBlank(),
                    supportingText = {
                        if (showValidationError && title.isBlank()) {
                            Text("Title cannot be empty", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_title")
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Detail Notes") },
                    placeholder = { Text("Add specific sub-steps or logs...") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_task_desc")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Priority Segment
                Text(
                    text = "Priority Level",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    priorities.forEach { level ->
                        val isSelected = priority == level
                        val levelColor = when (level) {
                            "Critical" -> Color(0xFFE53935)
                            "High" -> Color(0xFFFB8C00)
                            "Medium" -> Color(0xFFFDD835)
                            else -> Color(0xFF1E88E5)
                        }
                        
                        FilterChip(
                            selected = isSelected,
                            onClick = { priority = level },
                            label = { Text(level, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = levelColor.copy(alpha = 0.15f),
                                selectedLabelColor = levelColor,
                                selectedLeadingIconColor = levelColor
                            ),
                            border = if (isSelected) {
                                BorderStroke(1.5.dp, levelColor)
                            } else {
                                BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            },
                            modifier = Modifier.testTag("chip_priority_$level")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Category Row Select
                Text(
                    text = "Category Scope",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 2.dp)
                ) {
                    categories.take(4).forEach { cat ->
                        val isSelected = category == cat
                        ElevatedAssistChip(
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 12.sp) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                labelColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = if (isSelected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                BorderStroke(0.dp, Color.Transparent)
                            },
                            modifier = Modifier.testTag("chip_category_$cat")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Target Assignee Row Select
                Text(
                    text = "Teammate Assignee",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    assignees.forEach { pm ->
                        val isSelected = assignedTo == pm
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(
                                        alpha = 0.4f
                                    )
                                )
                                .clickable { assignedTo = pm }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (pm == "Me") "Assign Me" else pm,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Due Frame Options
                Text(
                    text = "Target Deadline",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val dateOptions = listOf(
                        "Today" to todayMs,
                        "Tomorrow" to tomorrowMs,
                        "In 3 Days" to threeDaysMs,
                        "Next Week" to nextWeekMs
                    )

                    dateOptions.forEach { (label, timestamp) ->
                        val isSelected = selectedDateMs == timestamp
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent
                                )
                                .clickable { selectedDateMs = timestamp }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dialog_cancel_btn")
                    ) {
                        Text("Cancel")
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            if (title.isBlank()) {
                                showValidationError = true
                            } else {
                                onSave(title, description, category, priority, selectedDateMs, assignedTo)
                            }
                        },
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("dialog_save_btn")
                    ) {
                        Text(if (taskToEdit == null) "Launch Sync" else "Accept Edits")
                    }
                }
            }
        }
    }
}
