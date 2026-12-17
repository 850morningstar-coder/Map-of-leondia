package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MiamiCyan
import com.example.ui.theme.MidnightOcean
import com.example.ui.theme.ViceCoral
import com.example.viewmodel.PendingPinLocation

@Composable
fun CustomPinDialog(
    pending: PendingPinLocation,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember(pending) { mutableStateOf("") }
    var note by remember(pending) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepObsidian,
        icon = {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = null,
                tint = ViceCoral
            )
        },
        title = {
            Text(
                text = stringResource(R.string.custom_pin_title).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${pending.nearestRegion.name} • Sector ${pending.sector}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MiamiCyan
                    )
                }
                Text(
                    text = pending.gpsLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.custom_pin_name_label)) },
                    placeholder = { Text("e.g. Secret Boat Ramp") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_pin_title_input")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.custom_pin_note_label)) },
                    placeholder = { Text("Add route intel or spawn notes…") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_pin_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, note) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ViceCoral,
                    contentColor = MidnightOcean
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("custom_pin_save_button")
            ) {
                Text(stringResource(R.string.custom_pin_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("custom_pin_cancel_button")
            ) {
                Text(stringResource(R.string.custom_pin_cancel))
            }
        }
    )
}
