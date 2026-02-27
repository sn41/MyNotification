package kz.misal.mynotification

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

@Composable
fun NotificationScreen(context: Context) {
    val notificationHelper = remember { NotificationHelper(context) }

    //todo 1: Добавь состояние для хранения текста из поля ввода
//    var userText by remember { mutableStateOf("") }

    // Launcher для запроса разрешения (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // todo 1: Поменять вызов функции для передачи текста
            //  заменить  notificationHelper.sendNotification() на notificationHelper.sendNotification(userText)
            notificationHelper.sendNotification()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // todo 1: Добавь поле ввода текста
//        OutlinedTextField(
//            value = userText,
//            onValueChange = { userText = it }, // Обновляем состояние при вводе
//            label = { Text("Введите текст уведомления") },
//            modifier = Modifier.fillMaxWidth(),
//            singleLine = true
//        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            // todo 1: Добавь переменную для передаваемого текста
//            val textToSend = if (userText.isBlank()) "Пустое сообщение" else userText

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Проверяем, дано ли разрешение
                val isGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

                if (isGranted) {
                    // todo 1: Поменять вызов функции для передачи текста
                    //  заменить  notificationHelper.sendNotification() на notificationHelper.sendNotification(textToSend)
                    notificationHelper.sendNotification()
                } else {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                // Для старых версий разрешение не требуется в рантайме
                // todo 1: Поменять вызов функции для передачи текста
                //  заменить  notificationHelper.sendNotification() на notificationHelper.sendNotification(textToSend)
                notificationHelper.sendNotification()
            }
        }) {
            Text("Отправить уведомление")
        }
    }
}