package sszj.s.mytodoapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth // Make sure you have this import
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import sszj.s.mytodoapp.alarm.AlarmScheduler
import sszj.s.mytodoapp.data.model.Todo
import sszj.s.mytodoapp.data.repository.TodoRepository
import javax.inject.Inject

@HiltViewModel
class TodoViewModel @Inject constructor(
    private val repository: TodoRepository,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _todos = MutableStateFlow<List<Todo>>(emptyList())
    val todos: StateFlow<List<Todo>> = _todos

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _currentTodo = MutableStateFlow<Todo?>(null)
    val currentTodo: StateFlow<Todo?> = _currentTodo

    init {
        loadTodos()
    }

    fun loadTodos() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.observeTodos().collect {
                    _todos.value = it
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadSingleTodo(todoId: String?) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (FirebaseAuth.getInstance().currentUser == null) {

                    _currentTodo.value = null
                    return@launch
                }

                if (todoId == null) {
                    _currentTodo.value = null
                } else {
                    _currentTodo.value = repository.getTodoById(todoId)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addTodo(todo: Todo) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val todoId = repository.add(todo)
                if (todo.reminderOnOrOff && todo.dueAt != null) {
                    alarmScheduler.schedule(todo.copy(id = todoId))
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateTodo(todo: Todo) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.update(todo)
                if (todo.reminderOnOrOff && todo.dueAt != null) {
                    alarmScheduler.schedule(todo)
                } else {
                    alarmScheduler.cancel(todo)
                }
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.delete(todo.id)
                alarmScheduler.cancel(todo)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun toggleDone(todo: Todo) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.update(todo.copy(isDone = !todo.isDone))
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signIn(email: String, password: String, onSignInComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.ensureSignedIn(email, password)
                onSignInComplete()
                loadTodos()
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signInWithGoogle(idToken: String, onSignInComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.googleSignIn(idToken)
                onSignInComplete()
                loadTodos()
            } catch (e: Exception) {
            } finally {
                _isLoading.value = false
            }
        }
    }
}