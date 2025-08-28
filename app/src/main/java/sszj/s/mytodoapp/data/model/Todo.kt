package sszj.s.mytodoapp.data.model

import java.util.UUID

data class Todo(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val description: String = "",
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val dueAt: Long? = null,
    val userId: String = "",
    val reminderOnOrOff: Boolean = false,
    val timestamp: String = "",
    val channel_id: String = "due_reminders"
)