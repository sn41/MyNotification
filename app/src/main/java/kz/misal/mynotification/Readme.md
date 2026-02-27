Разберите материал, добавьте передачу строки в уведомлении, выполнив пункты todo


## Работа с уведомлениями через NotificationManager

Уведомления — это мощный инструмент для связи с пользователем, когда приложение не активно. В современном Android работа с ними строго регламентирована для защиты приватности и экономии заряда.

---

### 1. Основные компоненты

Чтобы отправить уведомление, нам нужны три составляющие:

1. **NotificationChannel (Канал):** Начиная с Android 8.0 (API 26), все уведомления должны быть привязаны к каналу. Это позволяет пользователю отключать конкретные типы уведомлений (например, «Акции»), оставляя важные (например, «Статус заказа»).
2. **NotificationCompat.Builder:** Объект-конструктор, в котором мы задаем иконку, заголовок, текст и приоритет.
3. **NotificationManager:** Системный сервис, который непосредственно «публикует» уведомление в статус-баре.

### 2. Жизненный цикл создания уведомления

Процесс выглядит так:

* **Создание канала** (выполняется один раз при запуске приложения).
* **Создание Intent и PendingIntent** (чтобы приложение открылось при нажатии на уведомление).
* **Сборка уведомления** через Builder.
* **Вызов метода `notify()**`.

### 3. Важные нюансы

* **Разрешения:** Начиная с Android 13 (API 33), необходимо запрашивать разрешение `POST_NOTIFICATIONS` в манифесте и в runtime.
* **Уникальный ID:** Каждое уведомление имеет `notificationId`. Если отправить новое уведомление с тем же ID, старое обновится.

---

## Лабораторная работа: «Мое первое уведомление»

**Цель:** Создать приложение с кнопкой, которая при нажатии отправляет уведомление, открывающее `MainActivity`.

### Шаг 1: Настройка Manifest

Добавьте разрешение в `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

```

### Шаг 2: Вспомогательный класс для уведомлений
В Compose лучше выносить логику уведомлений в отдельный класс или функцию-расширение, чтобы не загромождать UI.

```kotlin
class NotificationHelper(private val context: Context) {
    private val CHANNEL_ID = "main_channel"
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Основной канал",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Для учебных уведомлений"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendNotification() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE // Обязательно для Android 12+
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Стандартная иконка
            .setContentTitle("Compose Оповещение")
            .setContentText("Это уведомление вызвано из Jetpack Compose!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        notificationManager.notify(1, builder.build())
    }
}

```

### Шаг 3:  UI на Jetpack Compose с проверкой разрешений
Для работы с разрешениями в Compose удобно использовать библиотеку Accompanist или стандартный RememberLauncherForActivityResult.

```kotlin
@Composable
fun NotificationScreen(context: Context) {
    val notificationHelper = remember { NotificationHelper(context) }

    // Launcher для запроса разрешения (Android 13+)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            notificationHelper.sendNotification()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(onClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Проверяем, дано ли разрешение
                val isGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

                if (isGranted) {
                    notificationHelper.sendNotification()
                } else {
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                // Для старых версий разрешение не требуется в рантайме
                notificationHelper.sendNotification()
            }
        }) {
            Text("Отправить уведомление")
        }
    }
}

```

### Шаг 4. Создаём активити, которое будет открываться при нажатии на уведомление

```kotlin
class Activity2 : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val message = this.intent?.getStringExtra("EXTRA_MESSAGE")

        var  receivedMessage = ""

        if (message != null) {
            receivedMessage = message
        }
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
```

### Шаг 5. Регистритуем активити в манифесте

```xml
   <activity
            android:name=".Activity2"
            android:exported="true"
            android:label="@string/app_name"
            android:theme="@style/Theme.MyNotification">
        </activity>
```
---

### В чем разница между `PendingIntent` и обычным `Intent`?:


Разница между ними фундаментальна: если обычный **Intent** — это «приказ», который выполняется прямо сейчас, то **PendingIntent** — это «доверенность» на выполнение этого приказа в будущем.

---

## ### 1. Суть и владение (Ownership)

* **Intent:** Это объект, который содержит описание операции (запуск Activity, Service или Broadcast). Он живет внутри вашего приложения и выполняется от имени вашего процесса.
* **PendingIntent:** Это обертка вокруг `Intent`. Главная особенность в том, что вы передаете этот объект **другому приложению** (например, `NotificationManager` или `AlarmManager`).
> Когда внешняя система активирует `PendingIntent`, она выполняет вложенный в него `Intent` **от имени вашего приложения**, с теми же правами и полномочиями, даже если ваше приложение в этот момент уже закрыто.



---

## ### 2. Ключевые отличия в таблице

| Характеристика | Intent | PendingIntent |
| --- | --- | --- |
| **Когда выполняется** | Немедленно (через `startActivity` и т.д.) | Позже, по событию (клик на пуш, таймер) |
| **Кто выполняет** | Ваше приложение | Система или другое приложение |
| **Жизненный цикл** | Исчезает после выполнения | Сохраняется в системе, пока не будет отменен или использован |
| **Права доступа** | Ограничены текущим состоянием процесса | Позволяет другому процессу действовать от вашего имени |

---

## ### 3. Флаги и безопасность (Важно для Android 12+)

Начиная с Android 12, вы **обязаны** указывать изменяемость (mutability) при создании `PendingIntent`. Это сделано для безопасности, чтобы другое приложение не могло подменить данные внутри вашего намерения.

* **`PendingIntent.FLAG_IMMUTABLE`:** (Рекомендуется) Вложенный `Intent` нельзя изменить. Система просто выполнит то, что вы упаковали.
* **`PendingIntent.FLAG_MUTABLE`:** Позволяет системе или другому приложению заполнить пустые поля в `Intent` (например, добавить координаты в ответ на запрос геолокации).

---

## ### 4. Простая аналогия

Представьте, что вы — директор компании.

* **Intent:** Вы лично идете в архив и берете папку. Вы делаете это сами и сейчас.
* **PendingIntent:** Вы выписываете **доверенность** курьеру. Курьер сможет прийти в архив через неделю, показать вашу доверенность и получить папку так, будто это пришли вы сами. При этом вам не нужно быть рядом или даже быть в офисе в этот момент.

---

### Типичные способы создания

Для разных целей используются разные статические методы:

* `getActivity()` — если нужно открыть экран.
* `getService()` — если нужно запустить фоновую службу.
* `getBroadcast()` — если нужно отправить широковещательное сообщение.
