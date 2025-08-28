package sszj.s.mytodoapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.AndroidEntryPoint
import sszj.s.mytodoapp.screen.AddEditTodoScreen
import sszj.s.mytodoapp.screen.LoginScreen
import sszj.s.mytodoapp.screen.TodoListScreen
import sszj.s.mytodoapp.ui.theme.MyTODOAppTheme
import sszj.s.mytodoapp.ui.viewmodel.TodoViewModel

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createNotificationChannel()

        setContent {
            MyTODOAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val viewModel: TodoViewModel = hiltViewModel()

                    val startDestination = remember {
                        if (FirebaseAuth.getInstance().currentUser != null) {
                            "todos"
                        } else {
                            "login"
                        }
                    }

                    // Handles the navigation from a notification click
                    LaunchedEffect(Unit) {
                        val initialTodoId = intent.getStringExtra("TODO_ID_FROM_NOTIFICATION")
                        if (initialTodoId != null) {
                            // Navigate to the list screen first to establish the back stack
                            navController.navigate("todos") {
                                popUpTo("todos") { inclusive = true }
                            }
                            // Then, navigate to the edit screen
                            navController.navigate("add_edit_todo?todoId=$initialTodoId")
                        }
                    }

                    NavHost(navController, startDestination = startDestination) {
                        composable("login") {
                            LoginScreen(
                                onLoginSuccess = {
                                    navController.navigate("todos") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                },
                                viewModel = viewModel
                            )
                        }
                        composable("todos") {
                            val isUserLoggedIn = remember { FirebaseAuth.getInstance().currentUser != null }
                            if (isUserLoggedIn) {
                                LaunchedEffect(Unit) {
                                    viewModel.loadTodos()
                                }
                            }
                            TodoListScreen(
                                onAddTodo = { navController.navigate("add_edit_todo") },
                                onEditTodo = { todoId ->
                                    navController.navigate("add_edit_todo?todoId=$todoId")
                                },
                                viewModel = viewModel
                            )
                        }
                        composable("add_edit_todo?todoId={todoId}") { backStackEntry ->
                            val todoId = backStackEntry.arguments?.getString("todoId")
                            AddEditTodoScreen(
                                todoId = todoId,
                                onSave = { navController.popBackStack() },
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Task Reminders"
            val descriptionText = "Notifications for due tasks"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("due_reminders", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}