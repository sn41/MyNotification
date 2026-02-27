package kz.misal.mynotification

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import kz.misal.mynotification.ui.theme.MyNotificationTheme

class Activity2 : ComponentActivity() {

    var  receivedMessage = "-ничего-"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // todo 3: Получаем текст из уведомления

//        val message = this.intent?.getStringExtra("EXTRA_MESSAGE")
//
//        if (message != null) {
//            receivedMessage = message
//        }

        enableEdgeToEdge()
        setContent {
            // LaunchedEffect сработает при запуске или изменении интента
//            LaunchedEffect(Unit) {
//                val message = activity?.intent?.getStringExtra("EXTRA_MESSAGE")
//                if (message != null) {
//                    receivedMessage = "Получено из уведомления: $message"
//                }
//            }
           Box(Modifier.fillMaxSize().background(Color.Green), contentAlignment = Alignment.Center){
               Column(){
                   Text(text = "Second Activity ")
                   Text(text = "\"Получено из уведомления:  $receivedMessage")
               }

           }
        }
    }
}