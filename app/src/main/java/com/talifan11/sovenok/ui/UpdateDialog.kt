package com.talifan11.sovenok.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.update.UpdateInfo

@Composable
fun UpdateDialog(info: UpdateInfo, onDismiss: () -> Unit, onInstall: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Paper.card,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Новая версия", style = Txt.title.copy(fontSize = 20.sp)) },
        text = {
            Column {
                Text(
                    "Доступна ${info.version}",
                    style = Txt.body.copy(fontWeight = FontWeight.ExtraBold)
                )
                if (info.notes.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(info.notes, style = Txt.small.copy(lineHeight = 15.sp))
                }
                Spacer(Modifier.height(6.dp))
                Text("Установка займёт меньше минуты.", style = Txt.micro)
            }
        },
        confirmButton = {
            PrimaryButton("Обновить", Modifier.width(148.dp)) { onInstall() }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Позже", style = Txt.small.copy(color = Paper.muted))
            }
        }
    )
}
