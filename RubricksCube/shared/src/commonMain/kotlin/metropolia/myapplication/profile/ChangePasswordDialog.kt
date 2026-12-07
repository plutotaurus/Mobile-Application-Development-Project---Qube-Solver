package metropolia.myapplication.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import metropolia.myapplication.data.local.UserDao
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun  ChangePasswordDialog(dao: UserDao, username: String, onDismissRequest: () -> Unit, scope: CoroutineScope) {

    var newPassword by remember { mutableStateOf("") }

    var currentPassword by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf(true) }

    LaunchedEffect(username) {
        // Initialize the new password to an empty string
        newPassword = ""

        currentPassword = ""

        errorMessage = false
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = { TextButton(enabled = true, onClick = {
                // Change the password
                scope.launch {
                    try {
                        if (dao.changePassword(username, currentPassword, newPassword)) {
                            onDismissRequest()
                        } else {
                            errorMessage = true
                        }
                    } catch (e: Exception) {
                        // Handle password change failure (e.g., show an error message)
                        errorMessage = true
                    }
            }
            onDismissRequest()
        }) { Text("Change Password") } },
        dismissButton = { TextButton(enabled = true, onClick = { onDismissRequest() }) { Text("Cancel") } },
        title = { Text("Cancel") },
        text = {
            Column() {
                    Text(username, style = MaterialTheme.typography.titleMedium)
                Text("Enter your current password and a new password to change your account password.", style = MaterialTheme.typography.bodyMedium)
                if (errorMessage) {
                    Text("Invalid password or user", style = MaterialTheme.typography.bodySmall)
                }
                        OutlinedTextField(
                            currentPassword, { currentPassword = it }, enabled = true,
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            label = { Text("Current password") })
                        OutlinedTextField(
                            newPassword, { newPassword = it }, enabled = true,
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            label = { Text("New password") })
                }
        }
    )
}