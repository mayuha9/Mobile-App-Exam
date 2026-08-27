package com.example.courses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.courses.model.DayPlan
import com.example.courses.ui.theme.CoursesTheme
import com.example.courses.ui.theme.DeadlockAmber
import com.example.courses.ui.theme.DeadlockBackground
import com.example.courses.ui.theme.DeadlockGreen
import com.example.courses.ui.theme.DeadlockNeon
import com.example.courses.ui.theme.DeadlockSanguine
import com.example.courses.ui.theme.DeadlockSurface

enum class FilterStatus { ALL, COMPLETE, INCOMPLETE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CoursesTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var dayPlans by remember {
                        mutableStateOf(List(30) { DayPlan(it + 1) })
                    }
                    var activeDayPlanId by rememberSaveable { mutableStateOf<Int?>(null) }
                    var searchQuery by rememberSaveable { mutableStateOf("") }
                    var filterStatus by rememberSaveable { mutableStateOf(FilterStatus.ALL) }
                    var editingDayPlan by remember { mutableStateOf<DayPlan?>(null) }
                    
                    val activeDayPlan = dayPlans.find { it.dayNumber == activeDayPlanId }
                    val filteredDayPlans = dayPlans.filter { dayPlan ->
                        val matchesSearch = dayPlan.dayNumber.toString().contains(searchQuery, ignoreCase = true)
                        val matchesFilter = when (filterStatus) {
                            FilterStatus.ALL -> true
                            FilterStatus.COMPLETE -> dayPlan.isCompleted
                            FilterStatus.INCOMPLETE -> !dayPlan.isCompleted
                        }
                        matchesSearch && matchesFilter
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        DeadlockBackground,
                                        DeadlockSurface,
                                        DeadlockBackground
                                    )
                                )
                            )
                    ) {
                        // Top Half: Active Task
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            if (activeDayPlan != null) {
                                ActiveTaskView(
                                    dayPlan = activeDayPlan,
                                    onCollapse = { activeDayPlanId = null },
                                    onComplete = {
                                        dayPlans = dayPlans.map { 
                                            if (it.dayNumber == activeDayPlan.dayNumber) it.copy(isCompleted = !it.isCompleted) else it
                                        }
                                        activeDayPlanId = null
                                    },
                                    onEdit = { editingDayPlan = activeDayPlan }
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Select a task to view details",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Bottom Half: Task List with Progress and Search/Filter at bottom
                        Column(modifier = Modifier.weight(1f)) {
                            ProgressSummary(dayPlans = dayPlans)
                            DayPlanList(
                                dayPlans = filteredDayPlans,
                                onTaskClick = { dayPlan ->
                                    activeDayPlanId = dayPlan.dayNumber
                                },
                                onToggleComplete = { dayPlan ->
                                    dayPlans = dayPlans.map {
                                        if (it.dayNumber == dayPlan.dayNumber) it.copy(isCompleted = !it.isCompleted) else it
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            )
                            
                            // Search and Filter Bar at the very bottom
                            SearchAndFilterBar(
                                searchQuery = searchQuery,
                                onSearchQueryChange = { searchQuery = it },
                                filterStatus = filterStatus,
                                onFilterStatusChange = { filterStatus = it }
                            )
                        }
                    }

                    if (editingDayPlan != null) {
                        EditTaskDialog(
                            dayPlan = editingDayPlan!!,
                            onDismiss = { editingDayPlan = null },
                            onSave = { newText ->
                                dayPlans = dayPlans.map {
                                    if (it.dayNumber == editingDayPlan!!.dayNumber) it.copy(planText = newText) else it
                                }
                                editingDayPlan = null
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EditTaskDialog(
    dayPlan: DayPlan,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf(dayPlan.planText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "EDIT DAY ${dayPlan.dayNumber}", style = MaterialTheme.typography.titleLarge, color = DeadlockAmber) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("TASK DESCRIPTION", color = DeadlockNeon.copy(alpha = 0.7f)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeadlockAmber,
                    unfocusedBorderColor = DeadlockNeon.copy(alpha = 0.3f),
                    focusedTextColor = DeadlockNeon,
                    unfocusedTextColor = DeadlockNeon
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(text) }) {
                Text("SAVE", color = DeadlockAmber)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = DeadlockNeon.copy(alpha = 0.7f))
            }
        },
        containerColor = DeadlockSurface,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun SearchAndFilterBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    filterStatus: FilterStatus,
    onFilterStatusChange: (FilterStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        tonalElevation = 8.dp,
        modifier = modifier.fillMaxWidth(),
        color = DeadlockSurface.copy(alpha = 0.9f)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("SEARCH DAY...", color = DeadlockNeon.copy(alpha = 0.5f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DeadlockAmber) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DeadlockAmber,
                    unfocusedBorderColor = DeadlockNeon.copy(alpha = 0.3f),
                    focusedTextColor = DeadlockNeon,
                    unfocusedTextColor = DeadlockNeon
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = filterStatus == FilterStatus.ALL,
                    onClick = { onFilterStatusChange(FilterStatus.ALL) },
                    label = { Text("ALL") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeadlockAmber,
                        selectedLabelColor = DeadlockBackground,
                        labelColor = DeadlockNeon
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = DeadlockNeon.copy(alpha = 0.3f),
                        enabled = true,
                        selected = filterStatus == FilterStatus.ALL,
                        selectedBorderColor = DeadlockAmber
                    )
                )
                FilterChip(
                    selected = filterStatus == FilterStatus.COMPLETE,
                    onClick = { onFilterStatusChange(FilterStatus.COMPLETE) },
                    label = { Text("COMPLETE") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeadlockAmber,
                        selectedLabelColor = DeadlockBackground,
                        labelColor = DeadlockNeon
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = DeadlockNeon.copy(alpha = 0.3f),
                        enabled = true,
                        selected = filterStatus == FilterStatus.COMPLETE,
                        selectedBorderColor = DeadlockAmber
                    )
                )
                FilterChip(
                    selected = filterStatus == FilterStatus.INCOMPLETE,
                    onClick = { onFilterStatusChange(FilterStatus.INCOMPLETE) },
                    label = { Text("INCOMPLETE") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeadlockAmber,
                        selectedLabelColor = DeadlockBackground,
                        labelColor = DeadlockNeon
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        borderColor = DeadlockNeon.copy(alpha = 0.3f),
                        enabled = true,
                        selected = filterStatus == FilterStatus.INCOMPLETE,
                        selectedBorderColor = DeadlockAmber
                    )
                )
            }
        }
    }
}

@Composable
fun ProgressSummary(dayPlans: List<DayPlan>, modifier: Modifier = Modifier) {
    val completedCount = dayPlans.count { it.isCompleted }
    val totalCount = dayPlans.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Progress: $completedCount / $totalCount Completed",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun ActiveTaskView(
    dayPlan: DayPlan,
    onCollapse: () -> Unit,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize()
            .shadow(12.dp, RoundedCornerShape(16.dp), ambientColor = DeadlockAmber, spotColor = DeadlockAmber),
        colors = CardDefaults.cardColors(
            containerColor = DeadlockSurface.copy(alpha = 0.8f)
        ),
        border = BorderStroke(1.dp, DeadlockAmber.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "THE SANGUINE ORACLE",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeadlockAmber,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = DeadlockNeon)
                }
                IconButton(onClick = onCollapse) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Collapse", tint = DeadlockNeon)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "DATE: DAY ${dayPlan.dayNumber}",
                style = MaterialTheme.typography.headlineLarge.copy(
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = DeadlockNeon.copy(alpha = 0.5f),
                        blurRadius = 8f
                    )
                ),
                color = DeadlockNeon
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = dayPlan.planText.uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = DeadlockAmber
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            val buttonColor = if (dayPlan.isCompleted) DeadlockSanguine else DeadlockGreen
            val buttonText = if (dayPlan.isCompleted) "UNCOMPLETE TASK" else "COMPLETE TASK"
            
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(8.dp, CircleShape, ambientColor = buttonColor, spotColor = buttonColor),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor
                )
            ) {
                Text(
                    text = buttonText, 
                    style = MaterialTheme.typography.titleLarge,
                    color = if (dayPlan.isCompleted) DeadlockNeon else DeadlockBackground
                )
            }
        }
    }
}

@Composable
fun DayPlanList(
    dayPlans: List<DayPlan>,
    onTaskClick: (DayPlan) -> Unit,
    onToggleComplete: (DayPlan) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        items(dayPlans) { dayPlan ->
            DayPlanCard(
                dayPlan = dayPlan,
                onToggleComplete = { onToggleComplete(dayPlan) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clickable { onTaskClick(dayPlan) }
            )
        }
    }
}

@Composable
fun DayPlanCard(
    dayPlan: DayPlan,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(8.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(
            containerColor = DeadlockSurface.copy(alpha = 0.6f)
        ),
        border = BorderStroke(1.dp, DeadlockNeon.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "DAY ${dayPlan.dayNumber}",
                style = MaterialTheme.typography.titleLarge,
                color = if (dayPlan.isCompleted) DeadlockGreen else DeadlockAmber
            )
            Checkbox(
                checked = dayPlan.isCompleted,
                onCheckedChange = { onToggleComplete() },
                colors = CheckboxDefaults.colors(
                    checkedColor = DeadlockGreen,
                    uncheckedColor = DeadlockNeon.copy(alpha = 0.5f),
                    checkmarkColor = DeadlockBackground
                )
            )
        }
    }
}

