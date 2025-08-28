package sszj.s.mytodoapp.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Done
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import sszj.s.mytodoapp.data.model.Todo
import sszj.s.mytodoapp.ui.viewmodel.TodoViewModel
import java.util.Date
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTodoScreen(
    todoId: String?,
    onSave: () -> Unit,
    viewModel: TodoViewModel
) {
    val context = LocalContext.current

    val currentTodo by viewModel.currentTodo.collectAsState()

    LaunchedEffect(todoId) {
        viewModel.loadSingleTodo(todoId)
    }
    var title by remember(currentTodo) { mutableStateOf(currentTodo?.title ?: "") }
    var description by remember(currentTodo) { mutableStateOf(currentTodo?.description ?: "") }
    var isDone by remember(currentTodo) { mutableStateOf(currentTodo?.isDone ?: false) }
    var dueAt by remember(currentTodo) { mutableStateOf(currentTodo?.dueAt) }
    var reminderOnOrOff by remember(currentTodo) {
        mutableStateOf(
            currentTodo?.reminderOnOrOff ?: false
        )
    }

    val datePickerState = rememberDatePickerState()
    val timePickerState = rememberTimePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    if (todoId != null && currentTodo == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(if (todoId == null) "Add To-Do" else "Edit To-Do") },
                    navigationIcon = {
                        IconButton(onClick = onSave) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = {
                            val updatedTodo = Todo(
                                id = currentTodo?.id ?: "",
                                title = title,
                                description = description,
                                isDone = isDone,
                                createdAt = currentTodo?.createdAt ?: System.currentTimeMillis(),
                                updatedAt = System.currentTimeMillis(),
                                dueAt = if (reminderOnOrOff) dueAt else null,
                                userId = currentTodo?.userId ?: "",
                                reminderOnOrOff = reminderOnOrOff
                            )
                            if (todoId == null) {
                                viewModel.addTodo(updatedTodo)
                            } else {
                                viewModel.updateTodo(updatedTodo)
                            }
                            onSave()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Save"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(24.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mark as Done", style = MaterialTheme.typography.bodyLarge)

                    Checkbox(
                        checked = isDone || (currentTodo?.dueAt?.let { it < System.currentTimeMillis() }
                            ?: false),
                        onCheckedChange = { isDone = it }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Set Reminder", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = reminderOnOrOff,
                        onCheckedChange = { reminderOnOrOff = it }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                if (reminderOnOrOff) {
                    OutlinedTextField(
                        value = if (dueAt != null) {
                            SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(
                                Date(
                                    dueAt!!
                                )
                            )
                        } else {
                            "Select date and time"
                        },
                        onValueChange = {},
                        label = { Text("Due Date and Time") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Select Date"
                                )
                            }
                        }
                    )
                }
            }
        }
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let {
                            dueAt = it
                            showDatePicker = false
                            showTimePicker = true
                        }
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
        if (showTimePicker) {
            AlertDialog(
                onDismissRequest = { showTimePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        val selectedHour = timePickerState.hour
                        val selectedMinute = timePickerState.minute
                        val calendar = Calendar.getInstance().apply {
                            timeInMillis = dueAt ?: System.currentTimeMillis()
                            set(Calendar.HOUR_OF_DAY, selectedHour)
                            set(Calendar.MINUTE, selectedMinute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        dueAt = calendar.timeInMillis
                        showTimePicker = false
                    }) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTimePicker = false }) {
                        Text("Cancel")
                    }
                },
                title = { Text("Select Time") },
                text = { TimePicker(state = timePickerState) }
            )
        }
    }
}