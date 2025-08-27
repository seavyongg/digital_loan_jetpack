package com.app.jetpack.utils


import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun AlertDialogRequest(
    onDismissRequest: () -> Unit,
    onConfirmation : () -> Unit,
    dialogTitle : String,
    dialogText: String,
    icon: ImageVector,
){
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = dialogTitle, textAlign = TextAlign.Center)
        },
        text = {
            Text(text = dialogText, textAlign = TextAlign.Center)
        },
        confirmButton = {
            Button(onClick = {
                onConfirmation()
                onDismissRequest()
            },
              modifier = Modifier.width(100.dp)
            ) {
                Text("OK", textAlign = TextAlign.Center)
            }
        },
        dismissButton = {
            Button(onClick = onDismissRequest) {
                Text("Cancel", textAlign = TextAlign.Center)
            }
        },
        icon = {
            Icon(imageVector = icon, contentDescription = null)
        }
    )
}

