package com.memories.widget.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PinHelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Добавить вручную") },
        text = {
            Column {
                Text("Автоматическое добавление недоступно на этом устройстве или лаунчере.")
                Spacer(Modifier.height(12.dp))
                Text("1. Долго нажмите на свободное место рабочего стола.")
                Spacer(Modifier.height(6.dp))
                Text("2. Выберите «Виджеты».")
                Spacer(Modifier.height(6.dp))
                Text("3. Найдите «Воспоминания» и перетащите виджет на экран.")
                Spacer(Modifier.height(6.dp))
                Text("4. Растяните виджет до нужного размера — он перерисуется под сетку.")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Понятно") }
        }
    )
}
