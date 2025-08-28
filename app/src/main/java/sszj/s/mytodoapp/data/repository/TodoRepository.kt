package sszj.s.mytodoapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import sszj.s.mytodoapp.data.model.Todo
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class TodoRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val root: DatabaseReference
) {
    private fun userTodosRef() =
        root.child("users").child(requireNotNull(auth.currentUser).uid).child("todos")


    suspend fun ensureSignedIn(email: String, password: String) {
        if (auth.currentUser != null) return
        try {
            auth.signInWithEmailAndPassword(email, password).await()
        } catch (e: Exception) {
            auth.createUserWithEmailAndPassword(email, password).await()
        }
    }


    suspend fun googleSignIn(idToken: String) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).await()
    }


    fun observeTodos(): Flow<List<Todo>> = callbackFlow {
        val listener = userTodosRef().orderByChild("updatedAt").getRef()
            .addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    val list = snapshot.children.mapNotNull { it.getValue(Todo::class.java) }
                        .sortedByDescending { it.updatedAt }
                    trySend(list)
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {}
            })
        awaitClose { userTodosRef().removeEventListener(listener) }
    }

    suspend fun getTodoById(todoId: String): Todo? {
        return try {
            val snapshot = userTodosRef().child(todoId).get().await()
            snapshot.getValue(Todo::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun add(todo: Todo): String {
        val key = userTodosRef().push().key!!
        val now = System.currentTimeMillis()
        val t = todo.copy(
            id = key,
            createdAt = now,
            updatedAt = now,
            userId = auth.currentUser!!.uid,
            dueAt = if (todo.reminderOnOrOff) todo.dueAt else null
        )
        userTodosRef().child(key).setValue(t).await()
        return key
    }


    suspend fun update(todo: Todo) {
        val t = todo.copy(
            updatedAt = System.currentTimeMillis(),
            dueAt = if (todo.reminderOnOrOff) todo.dueAt else null
        )
        userTodosRef().child(todo.id).setValue(t).await()
    }


    suspend fun delete(id: String) {
        userTodosRef().child(id).removeValue().await()
    }
}