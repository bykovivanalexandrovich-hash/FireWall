@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.firewall.app

import android.app.Activity
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource as MIS
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.gestures.detectTransformGestures
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.BiasAlignment
import java.util.Calendar
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.ui.text.style.TextGeometricTransform
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.layout.ContentScale
import java.io.ByteArrayOutputStream
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.core.content.ContextCompat
import java.io.File
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import androidx.compose.ui.window.Popup
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState

object T {
    var dark by mutableStateOf(false)
    var old by mutableStateOf(false)
    var accent by mutableStateOf(0)
    var listMode by mutableStateOf(false)
    var fInput by mutableStateOf(false)
    var fHead by mutableStateOf(false)
    var blurBg by mutableStateOf(false)
    var gBub by mutableStateOf(false)
    val pal = listOf(
        listOf(Color(0xFFE8321F), Color(0xFFFF7A1A), Color(0xFFFFC928)),
        listOf(Color(0xFF4D9BFF), Color(0xFF18B4FF), Color(0xFF7FFAE0)),
        listOf(Color(0xFF3CC47A), Color(0xFF7CD13B), Color(0xFFE6F26B)),
        listOf(Color(0xFFF0447F), Color(0xFFFF5FA2), Color(0xFFFFC2DE)),
        listOf(Color(0xFF9A6BFF), Color(0xFFB06BFF), Color(0xFFFFB6F0))
    )
    val hues = listOf(18f, 205f, 140f, 335f, 265f)
    private fun c(s: Float, l: Float): Color = hslColor(hues[accent], s, l)
    val prim: Color get() = if (dark) c(0.85f, 0.72f) else c(0.78f, 0.40f)
    val onPrim: Color get() = if (dark) c(0.60f, 0.12f) else Color.White
    val primC: Color get() = if (dark) c(0.40f, 0.24f) else c(0.85f, 0.88f)
    val onPrimC: Color get() = if (dark) c(0.85f, 0.90f) else c(0.70f, 0.14f)
    val onFire: Color get() = if (old) Color(0xFF2B140C) else onPrim
    val fire: Brush get() = if (old) Brush.linearGradient(pal[accent]) else SolidColor(prim)
    val a1: Color get() = if (old) pal[accent][1] else prim
    val a2: Color get() = if (old) pal[accent][2] else prim
    val bg: Color get() = if (old) (if (dark) Color(0xFF140C0A) else Color(0xFFFFF8F1)) else (if (dark) c(0.30f, 0.07f) else c(0.55f, 0.975f))
    val ink: Color get() = if (old) (if (dark) Color(0xFF5A4038) else Color(0xFF3A2A25)) else (if (dark) c(0.14f, 0.55f) else c(0.15f, 0.45f))
    val tile: Color get() = if (old) (if (dark) Color(0xFF2A1B16) else Color(0xFFEBD9CD)) else (if (dark) c(0.24f, 0.18f) else c(0.40f, 0.90f))
    val txt: Color get() = if (old) (if (dark) Color(0xFFFFF1E6) else Color(0xFF2B140C)) else (if (dark) c(0.45f, 0.94f) else c(0.50f, 0.10f))
    val muted: Color get() = if (old) (if (dark) Color(0xFFB89888) else Color(0xFF8A6A5C)) else (if (dark) c(0.20f, 0.72f) else c(0.18f, 0.38f))
    val other: Color get() = if (old) (if (dark) Color(0xFF2E1D17) else Color(0xFFF3E4DA)) else (if (dark) c(0.26f, 0.12f) else c(0.42f, 0.94f))
    val dots: Color get() = if (old) (if (dark) Color(0xFF4A3730) else Color(0xFFC9B2A5)) else (if (dark) c(0.18f, 0.30f) else c(0.20f, 0.80f))
    val avaFill: Color get() = if (old) (if (dark) Color(0xFF4A3028) else Color(0xFFFFE0C2)) else primC
    val avaRing: Color get() = if (old) a1 else primC
    val avaFg: Color get() = if (old) (if (dark) Color(0xFFFFD9B8) else Color(0xFF3A2A25)) else onPrimC
    val glass: Color get() = if (dark) Color(0xB3221612) else Color(0xB3FFFFFF)
    val glassLine: Color get() = if (dark) Color(0x33FFFFFF) else Color(0x33000000)
    val wall: Color get() = if (dark) c(0.32f, 0.095f) else c(0.50f, 0.93f)
}

fun Modifier.bdr(w: Dp, shape: Shape): Modifier = if (T.old) border(w, T.ink, shape) else this
fun Modifier.outl(w: Dp, shape: Shape): Modifier = if (T.old) border(w, T.ink, shape) else border(1.5.dp, T.ink.copy(alpha = 0.55f), shape)
fun Modifier.card(): Modifier = if (T.old) clip(RoundedCornerShape(24.dp)).background(T.bg).border(4.dp, T.ink, RoundedCornerShape(24.dp)) else clip(RoundedCornerShape(32.dp)).background(T.tile)
fun Modifier.menuSurface(): Modifier = if (T.old) clip(RoundedCornerShape(20.dp)).background(T.bg).border(4.dp, T.ink, RoundedCornerShape(20.dp)) else clip(RoundedCornerShape(28.dp)).background(T.tile)
fun Modifier.fieldSurface(): Modifier = if (T.old) clip(RoundedCornerShape(22.dp)).border(4.dp, T.ink, RoundedCornerShape(22.dp)) else clip(RoundedCornerShape(28.dp)).background(T.other)
fun Modifier.fabSurface(): Modifier = if (T.old) clip(RoundedCornerShape(16.dp)).background(T.a2).border(6.dp, T.ink, RoundedCornerShape(16.dp)) else shadow(8.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(T.a2)
fun Modifier.capsuleSurface(hz: HazeState): Modifier = if (T.old) hazeChild(state = hz, shape = CircleShape).clip(CircleShape).background(T.glass.copy(alpha = 0.35f)).border(1.dp, T.glassLine, CircleShape) else shadow(10.dp, CircleShape).clip(CircleShape).background(T.tile)
fun Modifier.dotsBox(): Modifier = if (T.old) clip(RoundedCornerShape(20.dp)).background(T.dots).border(4.dp, T.ink, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 8.dp) else padding(horizontal = 12.dp, vertical = 8.dp)
fun btnShape(): Shape = if (T.old) btnShape() else CircleShape
fun bubbleShape(mine: Boolean): Shape = if (T.old) RoundedCornerShape(16.dp) else RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = if (mine) 22.dp else 6.dp, bottomEnd = if (mine) 6.dp else 22.dp)
fun segShape(i: Int, n: Int): Shape {
    if (T.old) return RoundedCornerShape(16.dp)
    val big = 28.dp; val small = 6.dp
    val top = if (i == 0) big else small
    val bot = if (i == n - 1) big else small
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bot, bottomEnd = bot)
}
fun sendBg(active: Boolean): Color = if (T.old) (if (active) T.pal[T.accent][0] else T.a1) else (if (active) T.prim else T.primC)
fun sendFg(active: Boolean): Color = if (T.old) ON_FIRE else (if (active) T.onPrim else T.onPrimC)
@Composable
fun isWide(): Boolean = LocalConfiguration.current.screenWidthDp >= 600

fun hslColor(h: Float, s: Float, l: Float): Color {
    val c = (1f - Math.abs(2f * l - 1f)) * s
    val hp = (h % 360f) / 60f
    val x = c * (1f - Math.abs(hp % 2f - 1f))
    val rgb = when {
        hp < 1f -> Triple(c, x, 0f)
        hp < 2f -> Triple(x, c, 0f)
        hp < 3f -> Triple(0f, c, x)
        hp < 4f -> Triple(0f, x, c)
        hp < 5f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    val m = l - c / 2f
    return Color(rgb.first + m, rgb.second + m, rgb.third + m)
}

fun saveUi(sp: SharedPreferences) {
    sp.edit().putBoolean("fi", T.fInput).putBoolean("fh", T.fHead).putBoolean("bb", T.blurBg).putBoolean("gb", T.gBub).putInt("accent", T.accent).apply()
}
val ON_FIRE: Color get() = T.onFire

const val APP_VERSION = "3.1"

object Lang { var en by mutableStateOf(false) }

val EN: Map<String, String> = mapOf(
    "Такого ника нет" to "No such nickname",
    "Это ваш ник" to "That's your own nickname",
    "Выйти" to "Leave",
    "Ник: минимум 3 символа (буквы, цифры, _)" to "Nickname: at least 3 characters (letters, digits, _)",
    "Пароль: минимум 6 символов" to "Password: at least 6 characters",
    "Заполните firebase-config.js" to "Fill in firebase-config.js",
    "Создаём профиль…" to "Creating profile…",
    "Входим…" to "Signing in…",
    "Этот ник занят, выберите другой" to "This nickname is taken, choose another",
    "Неверный ник или пароль" to "Wrong nickname or password",
    "В Firebase не включён вход по Email/паролю" to "Email/password sign-in is not enabled in Firebase",
    "Не удалось подключиться" to "Could not connect",
    "Регистрация" to "Sign up",
    "Вход" to "Sign in",
    "ник (3–20 символов)" to "nickname (3–20 characters)",
    "пароль (от 6 символов)" to "password (6+ characters)",
    "Создать профиль" to "Create profile",
    "Войти" to "Sign in",
    "Группа" to "Group",
    "Добавить друга" to "Add friend",
    "Создать группу" to "Create group",
    "Ищем…" to "Searching…",
    "Не получилось. Проверьте интернет и правила базы" to "Failed. Check your internet and database rules",
    "Введите ник друга. Свой ник можно посмотреть в профиле: нажми на свою аватарку слева внизу." to "Enter your friend's nickname. You can see your own nickname in your profile: tap your avatar at the bottom left.",
    "ник" to "nickname",
    "Добавить" to "Add",
    "Введите название группы" to "Enter a group name",
    "Выберите хотя бы одного друга" to "Pick at least one friend",
    "Создаём…" to "Creating…",
    "Не получилось. Проверьте правила базы" to "Failed. Check the database rules",
    "Новая группа" to "New group",
    "название группы" to "group name",
    "Участники:" to "Members:",
    "Сначала добавьте друзей кнопкой «+»." to "First add friends with the “+” button.",
    "Персонализация" to "Personalization",
    "Цвет приложения" to "App color",
    "Цвет меняется сразу во всём приложении." to "The color changes everywhere in the app right away.",
    "Типичное расположение контактов" to "Typical contact layout",
    "Контакты списком, как в обычных мессенджерах. Нижняя панель превращается в капсулу с размытием." to "Contacts as a list, like in regular messengers. The bottom bar turns into a blurred capsule.",
    "Логи обновлений" to "Update log",
    "Смена языка приложения: русский и английский" to "App language switch: Russian and English",
    "Кнопка меню чата стоит в правом верхнем углу" to "Chat menu button is in the top right corner",
    "Версия приложения подтягивается автоматически" to "App version is picked up automatically",
    "Вернули время у каждого сообщения" to "Message time is back on every message",
    "Меню чата (три точки): заблокировать, очистить историю, удалить контакт или выйти из группы" to "Chat menu (three dots): block, clear history, delete contact or leave group",
    "Долгое нажатие на сообщение: редактировать, переслать, удалить у себя и у всех" to "Long press on a message: edit, forward, delete for me and for everyone",
    "Отметки о прочтении: одна галочка отправлено, две прочитано" to "Read receipts: one check means sent, two mean read",
    "Даты над сообщениями: Сегодня, Вчера, день недели или дата" to "Dates above messages: Today, Yesterday, weekday or date",
    "Убрано время у каждого сообщения" to "Removed the time from every message",
    "Удаление контакта: кнопка «Удалить» в шапке личного чата" to "Contact deletion: “Delete” button in the private chat header",
    "Убран стеклянный режим чатов" to "Removed the glass mode in chats",
    "Если у профиля есть фото, выбор цвета аватарки скрыт" to "If the profile has a photo, the avatar color choice is hidden",
    "Раздел «Логи обновлений»" to "“Update log” section",
    "Жирный широкий шрифт во всём приложении" to "Bold wide font across the whole app",
    "Убрана подпись под иконкой профиля" to "Removed the label under the profile icon",
    "Своё фото профиля" to "Your own profile photo",
    "Карточка профиля собеседника" to "Profile card of the person you chat with",
    "Значки вместо эмодзи" to "Icons instead of emoji",
    "Голосовые сообщения (до 60 секунд)" to "Voice messages (up to 60 seconds)",
    "Редактирование профиля: имя, «О себе», цвет аватарки" to "Profile editing: name, “About me”, avatar color",
    "Убран цветной фон чата" to "Removed the colored chat background",
    "Размытие под плавающими панелями чата" to "Blur under the floating chat panels",
    "Персонализация: цвет приложения" to "Personalization: app color",
    "Экран «Конфиденциальность»" to "“Privacy” screen",
    "Группы, меню «+», выход из группы" to "Groups, the “+” menu, leaving a group",
    "Постоянная подпись: обновления ставятся поверх" to "Permanent signature: updates install over the old version",
    "Индикатор сети" to "Network indicator",
    "Тёмная тема" to "Dark theme",
    "Регистрация и вход по нику и паролю" to "Sign up and sign in with nickname and password",
    "Приложение переписано на Kotlin и Jetpack Compose" to "The app was rewritten in Kotlin and Jetpack Compose",
    "Сетка друзей, личные чаты, анимации и вибрация" to "Friends grid, private chats, animations and vibration",
    "Первые версии на веб-странице: демо-чат и живая переписка" to "First versions as a web page: demo chat and live messaging",
    "Конфиденциальность" to "Privacy",
    "Аккаунт" to "Account",
    "Мы храним ник и технический идентификатор аккаунта. Пароль обрабатывает сервис Firebase Authentication. Приложение не хранит пароль: на телефоне остаётся только токен входа, он удаляется при выходе из профиля. Ник видят другие пользователи, которые ищут вас по нему. Имя, описание, цвет и фото профиля видят ваши друзья. Фото хранится в сжатом виде в той же базе." to "We store your nickname and a technical account ID. The password is handled by Firebase Authentication. The app does not store your password: only a sign-in token stays on the phone, and it is removed when you sign out. Other users who search for you can see your nickname. Your friends can see your profile name, description, color and photo. The photo is stored in compressed form in the same database.",
    "Переписка" to "Messages",
    "Сообщения, списки друзей и групп хранятся в базе Firebase, подключённой к приложению. Передача идёт по защищённому соединению (HTTPS). Участники чата видят отметку о прочтении сообщений. Читать чат могут только его участники, но сквозного шифрования нет: владелец базы технически имеет к ней доступ. Не пишите в чатах пароли и данные банковских карт." to "Messages and lists of friends and groups are stored in the Firebase database connected to the app. Data is sent over a secure connection (HTTPS). Chat members can see read receipts. Only chat members can read a chat, but there is no end-to-end encryption: the database owner technically has access to it. Do not write passwords or bank card details in chats.",
    "Разрешения" to "Permissions",
    "Приложение использует интернет и микрофон: микрофон работает только пока вы записываете голосовое сообщение. Фото вы выбираете сами через системную галерею, приложение не получает доступ к остальным файлам, контактам, камере и геолокации. Голосовые сообщения и фото хранятся в той же базе, что и чаты." to "The app uses the internet and the microphone: the microphone works only while you are recording a voice message. You choose photos yourself through the system gallery; the app has no access to your other files, contacts, camera or location. Voice messages and photos are stored in the same database as chats.",
    "Реклама и аналитика" to "Ads and analytics",
    "В приложении нет рекламы, трекеров и аналитики." to "The app has no ads, trackers or analytics.",
    "Удаление данных" to "Data deletion",
    "Выход из профиля стирает данные входа с этого телефона. Полное удаление аккаунта и сообщений пока недоступно, оно появится в одном из следующих обновлений." to "Signing out erases the sign-in data from this phone. Full deletion of the account and messages is not available yet and will come in one of the next updates.",
    "Изменения" to "Changes",
    "Этот текст может меняться вместе с приложением. Версия " to "This text may change along with the app. Version ",
    "Загружаем фото…" to "Uploading photo…",
    "Не удалось открыть фото" to "Could not open the photo",
    "Фото обновлено" to "Photo updated",
    "Профиль" to "Profile",
    "Выбрать фото" to "Choose photo",
    "Убрать фото" to "Remove photo",
    "Фото удалено" to "Photo removed",
    "Ник менять нельзя: по нему вас находят друзья." to "The nickname cannot be changed: friends find you by it.",
    "имя (как вас видят друзья)" to "name (how friends see you)",
    "о себе" to "about me",
    "Сохранить" to "Save",
    "Сохраняем…" to "Saving…",
    "Сохранено" to "Saved",
    "Настройки" to "Settings",
    "Что нового (логи обновлений)" to "What's new (update log)",
    "Сообщения хранятся в вашей базе Firebase." to "Messages are stored in your Firebase database.",
    "Выйти из профиля" to "Sign out",
    "После выхода можно войти снова по нику и паролю." to "After signing out you can sign in again with your nickname and password.",
    "Осталось нажатий: " to "Taps left: ",
    "Переслано от " to "Forwarded from ",
    "изменено  " to "edited  ",
    "Выйти из группы" to "Leave group",
    "Удалить контакт" to "Delete contact",
    "Группа пропадёт из вашего списка, вернуться в неё будет нельзя." to "The group will disappear from your list and you will not be able to return.",
    "Контакт пропадёт из вашего списка. Переписка в базе сохранится: если добавить его снова, она вернётся." to "The contact will disappear from your list. The conversation stays in the database: if you add them again, it will come back.",
    "Отмена" to "Cancel",
    "Удалить" to "Delete",
    "Редактировать" to "Edit",
    "Переслать" to "Forward",
    "Удалить у себя" to "Delete for me",
    "Удалить у всех" to "Delete for everyone",
    "Редактировать сообщение" to "Edit message",
    "текст" to "text",
    "Переслать в…" to "Forward to…",
    "Очистить историю?" to "Clear history?",
    "Сообщения исчезнут только у вас. У собеседников всё останется." to "Messages will disappear only for you. Everyone else keeps them.",
    "Очистить" to "Clear",
    "Разблокировать" to "Unblock",
    "Заблокировать" to "Block",
    "Очистить историю" to "Clear history",
    "Запись  %d:%02d" to "Recording  %d:%02d",
    "Сообщение" to "Message",
    "Версия " to "Version ",
    "января" to "January",
    "февраля" to "February",
    "марта" to "March",
    "апреля" to "April",
    "мая" to "May",
    "июня" to "June",
    "июля" to "July",
    "августа" to "August",
    "сентября" to "September",
    "октября" to "October",
    "ноября" to "November",
    "декабря" to "December",
    "Воскресенье" to "Sunday",
    "Понедельник" to "Monday",
    "Вторник" to "Tuesday",
    "Среда" to "Wednesday",
    "Четверг" to "Thursday",
    "Пятница" to "Friday",
    "Суббота" to "Saturday",
    "Сегодня" to "Today",
    "Вчера" to "Yesterday",
    " г." to "",
    "Вы заблокировали этого человека. Его сообщения вам не показываются." to "You blocked this person. Their messages are not shown to you.",
    "Условия использования" to "Terms of Use",
    "Принятие условий" to "Acceptance of terms",
    "Пользуясь FireWall, вы соглашаетесь с этими условиями. Если вы не согласны, не используйте приложение." to "By using FireWall you agree to these terms. If you do not agree, do not use the app.",
    "О приложении" to "About the app",
    "FireWall — частный мессенджер, который развивается как личный проект. Он предоставляется «как есть»: без гарантий бесперебойной работы, сохранности сообщений и отсутствия ошибок." to "FireWall is a private messenger developed as a personal project. It is provided “as is”, with no guarantee of uninterrupted operation, message retention or absence of errors.",
    "Ваш аккаунт" to "Your account",
    "Вы отвечаете за свой ник, пароль и всё, что происходит под вашим аккаунтом. Пароль восстановить нельзя, поэтому храните его сами. Один человек — один аккаунт: выдавать себя за другого нельзя." to "You are responsible for your nickname, your password and everything that happens under your account. The password cannot be recovered, so keep it yourself. One person, one account: do not impersonate anyone.",
    "Правила общения" to "Rules of conduct",
    "Нельзя использовать приложение для спама, угроз, преследования, оскорблений, мошенничества, распространения незаконных материалов и вредоносных файлов, а также для нарушения прав других людей. Вы отвечаете за то, что пишете и отправляете." to "Do not use the app for spam, threats, harassment, insults, fraud, distributing illegal materials or malicious files, or for violating other people's rights. You are responsible for what you write and send.",
    "Ваш контент" to "Your content",
    "Ваши сообщения, голосовые и фото профиля остаются вашими. Отправляя их, вы разрешаете приложению хранить их и доставлять выбранным вами людям, чтобы мессенджер работал." to "Your messages, voice messages and profile photo remain yours. By sending them you allow the app to store them and deliver them to the people you chose, so that the messenger can work.",
    "Блокировка и удаление" to "Blocking and deletion",
    "Вы можете заблокировать человека, очистить свою историю и удалять сообщения. Аккаунт, нарушающий эти условия, может быть ограничен или удалён." to "You can block a person, clear your own history and delete messages. An account that violates these terms may be restricted or deleted.",
    "Ответственность" to "Liability",
    "Приложение не заменяет экстренные службы и не подходит для секретной информации: сквозного шифрования нет. Мы не отвечаем за потерянные сообщения и косвенный ущерб в пределах, допустимых законом." to "The app is not a replacement for emergency services and is not suitable for secret information: there is no end-to-end encryption. We are not liable for lost messages or indirect damage to the extent permitted by law.",
    "Изменение условий" to "Changes to the terms",
    "Условия могут меняться вместе с приложением. Если вы продолжаете пользоваться FireWall после обновления, вы принимаете новую версию." to "The terms may change along with the app. If you keep using FireWall after an update, you accept the new version.",
    "Раздел «Условия использования»" to "“Terms of Use” section",
    "Старый дизайн" to "Old design",
    "Новый дизайн в стиле Material 3 Expressive: тональные поверхности, сегментированные списки, плавающая панель и пружинная анимация" to "New Material 3 Expressive design: tonal surfaces, segmented lists, a floating toolbar and spring animations",
    "Темы красят всё приложение в свой оттенок, а не только акценты" to "Themes now tint the whole app, not just the accents",
    "Обои в чате с узорами в цвет темы" to "Chat wallpaper with patterns in the theme color",
    "Выберите чат" to "Choose a chat",
    "Горизонтальный режим: список слева, чат справа" to "Landscape mode: list on the left, chat on the right",
    "Отправка фото в чатах и группах" to "Sending photos in chats and groups"
)

fun L(s: String): String = if (Lang.en) (EN[s] ?: s) else s

object Blk { var set by mutableStateOf(setOf<String>()) }
object Clr { var map by mutableStateOf(mapOf<String, String>()) }
fun ck(p: String) = p.replace(":", "_")

val WIDE = FontFamily(android.graphics.Typeface.create("sans-serif-black", android.graphics.Typeface.NORMAL))
val WIDE_STYLE = TextStyle(fontFamily = WIDE, letterSpacing = 0.4.sp, textGeometricTransform = TextGeometricTransform(scaleX = 1.12f))

object NS { var s by mutableStateOf(1) }
fun netOk() { if (NS.s == 1 || NS.s == 3) NS.s = 2 }
fun netFail() { NS.s = 3 }

data class Msg(val k: String, val mine: Boolean, val t: String, val ts: Long, val n: String = "", val v: String = "", val d: Int = 0, val fw: String = "", val e: Boolean = false, val ph: String = "", val pw: Int = 0, val pt: Int = 0)

data class Prof(val dn: String, val bio: String, val col: Int, val av: Long = 0)

object PS {
    var map by mutableStateOf(mapOf<String, Prof>())
    var imgs by mutableStateOf(mapOf<String, ImageBitmap>())
    var ver = mapOf<String, Long>()
    val cols = listOf(Color(0xFFFFC9A8), Color(0xFFFFE08A), Color(0xFFFFB3B3), Color(0xFFB8E6C1), Color(0xFFB3DEFF), Color(0xFFD4C2FF), Color(0xFFFFC2E2), Color(0xFFDDDDDD))
    fun fill(id: String): Color? { val c = map[id]?.col ?: -1; return if (c in cols.indices) cols[c] else null }
}

class HttpErr(val code: Int, val body: String) : Exception("HTTP $code")

object Net {
    var key = ""; var db = ""
    var uid = ""; var refresh = ""; var nick = ""
    private var tok: String? = null
    private var exp = 0L

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun req(m: String, url: String, body: String? = null, ct: String = "application/json"): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = m; c.connectTimeout = 10000; c.readTimeout = 10000
        if (body != null) {
            c.doOutput = true
            c.setRequestProperty("Content-Type", ct)
            c.outputStream.use { it.write(body.toByteArray()) }
        }
        val code = c.responseCode
        val text = (if (code < 400) c.inputStream else c.errorStream)?.bufferedReader()?.readText() ?: ""
        if (code >= 400) throw HttpErr(code, text)
        return text
    }

    private fun token(): String {
        if (tok == null || System.currentTimeMillis() > exp) {
            val r = JSONObject(req("POST", "https://securetoken.googleapis.com/v1/token?key=$key",
                "grant_type=refresh_token&refresh_token=" + enc(refresh), "application/x-www-form-urlencoded"))
            tok = r.getString("id_token")
            exp = System.currentTimeMillis() + (r.getString("expires_in").toLong() - 120) * 1000
        }
        return tok!!
    }

    private fun api(m: String, p: String, b: String? = null, q: String = ""): String =
        req(m, "$db/$p.json?auth=${token()}$q", b)

    private fun mail(n: String): String {
        val d = java.security.MessageDigest.getInstance("SHA-256").digest(n.toByteArray())
        return "u" + d.take(16).joinToString("") { "%02x".format(it) } + "@firewall.app"
    }

    fun auth(n: String, pw: String, reg: Boolean) {
        val ep = if (reg) "signUp" else "signInWithPassword"
        val body = JSONObject().put("email", mail(n)).put("password", pw).put("returnSecureToken", true).toString()
        val r = try {
            JSONObject(req("POST", "https://identitytoolkit.googleapis.com/v1/accounts:$ep?key=$key", body))
        } catch (e: HttpErr) {
            val b = e.body
            throw Exception(when {
                b.contains("EMAIL_EXISTS") -> "taken"
                b.contains("OPERATION_NOT_ALLOWED") -> "noprov"
                b.contains("INVALID_LOGIN_CREDENTIALS") || b.contains("EMAIL_NOT_FOUND") || b.contains("INVALID_PASSWORD") -> "bad"
                else -> "net"
            })
        }
        tok = r.getString("idToken")
        exp = System.currentTimeMillis() + (r.getString("expiresIn").toLong() - 120) * 1000
        uid = r.getString("localId"); refresh = r.getString("refreshToken")
        if (reg) {
            try { api("PUT", "names/" + enc(n), JSONObject.quote(uid)) } catch (e: Exception) { uid = ""; throw Exception("taken") }
            api("PUT", "users/$uid/name", JSONObject.quote(n))
            nick = n
        } else {
            nick = try { api("GET", "users/$uid/name").trim().trim('"') } catch (e: Exception) { n }
            if (nick.isEmpty() || nick == "null") nick = n
        }
    }

    fun contacts(): Map<String, String> {
        val r = api("GET", "users/$uid/contacts")
        if (r.trim() == "null") return emptyMap()
        val o = JSONObject(r)
        return o.keys().asSequence().associateWith { o.getJSONObject(it).getString("name") }
    }

    fun addContact(n: String): String? {
        val r = api("GET", "names/" + enc(n)).trim()
        if (r == "null") return L("Такого ника нет")
        val u = r.trim('"')
        if (u == uid) return L("Это ваш ник")
        api("PUT", "users/$uid/contacts/$u", JSONObject().put("name", n).toString())
        api("PUT", "users/$u/contacts/$uid", JSONObject().put("name", nick).toString())
        return null
    }

    fun groups(): Map<String, String> {
        val r = api("GET", "users/$uid/groups")
        if (r.trim() == "null") return emptyMap()
        val o = JSONObject(r)
        return o.keys().asSequence().associateWith { o.getJSONObject(it).getString("name") }
    }

    fun createGroup(name: String, members: List<String>) {
        val all = (members + uid).distinct()
        val mem = JSONObject()
        all.forEach { mem.put(it, true) }
        val body = JSONObject().put("info", JSONObject().put("name", name).put("owner", uid)).put("members", mem).toString()
        val gid = JSONObject(api("POST", "groups", body)).getString("name")
        all.forEach { api("PUT", "users/$it/groups/$gid", JSONObject().put("name", name).toString()) }
    }

    private fun vpath(peer: String) = if (peer.startsWith("g:")) "gvoices/${peer.substring(2)}" else "voices/${cid(peer)}"

    fun sendVoice(peer: String, data: ByteArray, dur: Int, fw: String = "") {
        val id = "v" + System.currentTimeMillis() + (100..999).random()
        val b64 = android.util.Base64.encodeToString(data, android.util.Base64.NO_WRAP)
        api("PUT", vpath(peer) + "/" + id, "\"" + b64 + "\"")
        api("POST", mpath(peer), JSONObject().put("f", uid).put("fn", nick).put("t", "").put("v", id).put("d", dur).put("fw", fw).put("ts", System.currentTimeMillis()).toString())
    }

    fun voice(peer: String, id: String): ByteArray {
        val r = api("GET", vpath(peer) + "/" + id).trim().trim('"').replace("\\/", "/")
        return android.util.Base64.decode(r, android.util.Base64.NO_WRAP)
    }

    fun profile(u: String): Prof? {
        val r = api("GET", "profiles/$u")
        if (r.trim() == "null") return null
        val o = JSONObject(r)
        return Prof(o.optString("dn"), o.optString("bio"), o.optInt("col", -1), o.optLong("av"))
    }

    fun saveProfile(p: Prof) {
        api("PUT", "profiles/$uid", JSONObject().put("dn", p.dn).put("bio", p.bio).put("col", p.col).put("av", p.av).toString())
    }

    fun avatar(u: String): ByteArray {
        val r = api("GET", "avatars/$u").trim().trim('"').replace("\\/", "/")
        return android.util.Base64.decode(r, android.util.Base64.NO_WRAP)
    }

    fun saveAvatar(data: ByteArray?) {
        if (data == null) api("DELETE", "avatars/$uid")
        else api("PUT", "avatars/$uid", "\"" + android.util.Base64.encodeToString(data, android.util.Base64.NO_WRAP) + "\"")
    }

    private fun rpath(peer: String) = if (peer.startsWith("g:")) "groups/${peer.substring(2)}/r" else "chats/${cid(peer)}/r"

    fun reads(peer: String): Map<String, String> {
        val r = api("GET", rpath(peer))
        if (r.trim() == "null") return emptyMap()
        val o = JSONObject(r)
        return o.keys().asSequence().associateWith { o.optString(it) }
    }

    fun setRead(peer: String, key: String) {
        api("PUT", rpath(peer) + "/" + uid, JSONObject.quote(key))
    }

    fun sendPhoto(peer: String, data: ByteArray, w: Int, h: Int, fw: String = "") {
        val id = "p" + System.currentTimeMillis() + (100..999).random()
        val b64 = android.util.Base64.encodeToString(data, android.util.Base64.NO_WRAP)
        api("PUT", vpath(peer) + "/" + id, "\"" + b64 + "\"")
        api("POST", mpath(peer), JSONObject().put("f", uid).put("fn", nick).put("t", "").put("ph", id).put("pw", w).put("pt", h).put("fw", fw).put("ts", System.currentTimeMillis()).toString())
    }

    fun forward(m: Msg, from: String, to: String, who: String) {
        if (m.ph.isNotEmpty()) sendPhoto(to, voice(from, m.ph), m.pw, m.pt, who) else if (m.v.isNotEmpty()) sendVoice(to, voice(from, m.v), m.d, who) else send(to, m.t, who)
    }

    fun editMsg(peer: String, k: String, t: String) {
        api("PUT", mpath(peer) + "/" + k + "/t", JSONObject.quote(t))
        api("PUT", mpath(peer) + "/" + k + "/e", "true")
    }

    fun deleteMsg(peer: String, m: Msg) {
        api("DELETE", mpath(peer) + "/" + m.k)
        if (m.v.isNotEmpty()) api("DELETE", vpath(peer) + "/" + m.v)
        if (m.ph.isNotEmpty()) api("DELETE", vpath(peer) + "/" + m.ph)
    }

    fun hide(peer: String, k: String) { api("PUT", "users/$uid/hidden/${ck(peer)}/$k", "true") }

    fun hiddenSet(peer: String): Set<String> {
        val r = api("GET", "users/$uid/hidden/${ck(peer)}")
        if (r.trim() == "null") return emptySet()
        return JSONObject(r).keys().asSequence().toSet()
    }

    fun blocked(): Set<String> {
        val r = api("GET", "users/$uid/blocked")
        if (r.trim() == "null") return emptySet()
        return JSONObject(r).keys().asSequence().toSet()
    }

    fun setBlocked(peer: String, on: Boolean) {
        if (on) api("PUT", "users/$uid/blocked/$peer", "true") else api("DELETE", "users/$uid/blocked/$peer")
    }

    fun cleared(): Map<String, String> {
        val r = api("GET", "users/$uid/cleared")
        if (r.trim() == "null") return emptyMap()
        val o = JSONObject(r)
        return o.keys().asSequence().associateWith { o.optString(it) }
    }

    fun setCleared(peer: String, key: String) { api("PUT", "users/$uid/cleared/${ck(peer)}", JSONObject.quote(key)) }

    fun removeContact(u: String) {
        api("DELETE", "users/$uid/contacts/$u")
    }

    fun leaveGroup(gid: String) {
        api("DELETE", "groups/$gid/members/$uid")
        api("DELETE", "users/$uid/groups/$gid")
    }

    private fun mpath(peer: String) = if (peer.startsWith("g:")) "groups/${peer.substring(2)}/m" else "chats/${cid(peer)}/m"

    private fun cid(peer: String) = listOf(uid, peer).sorted().joinToString("_")

    fun chat(peer: String): List<Msg> {
        val r = api("GET", mpath(peer), null, "&orderBy=" + enc("\"\$key\"") + "&limitToLast=100")
        if (r.trim() == "null") return emptyList()
        val o = JSONObject(r)
        return o.keys().asSequence().sorted().map {
            val x = o.getJSONObject(it)
            Msg(it, x.optString("f") == uid, x.optString("t"), x.optLong("ts"), x.optString("fn"), x.optString("v"), x.optInt("d"), x.optString("fw"), x.optBoolean("e"), x.optString("ph"), x.optInt("pw"), x.optInt("pt"))
        }.toList()
    }

    fun send(peer: String, t: String, fw: String = "") {
        api("POST", mpath(peer), JSONObject().put("f", uid).put("fn", nick).put("t", t).put("fw", fw).put("ts", System.currentTimeMillis()).toString())
    }
}

fun decodeScaled(ctx: Context, uri: Uri, maxSide: Int): Bitmap? {
    try {
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o) }
        if (o.outWidth <= 0) return null
        var sample = 1
        while (maxOf(o.outWidth, o.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
        var bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o2) } ?: return null
        val orient = try {
            ctx.contentResolver.openInputStream(uri)?.use { ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL) } ?: 1
        } catch (e: Exception) { 1 }
        val rot = when (orient) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (rot != 0f) bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(rot) }, true)
        val k = maxSide.toFloat() / maxOf(bmp.width, bmp.height)
        if (k < 1f) bmp = Bitmap.createScaledBitmap(bmp, (bmp.width * k).toInt(), (bmp.height * k).toInt(), true)
        return bmp
    } catch (e: Exception) { return null }
}

fun loadPhoto(ctx: Context, uri: Uri): Triple<ByteArray, Int, Int>? {
    val b = decodeScaled(ctx, uri, 1024) ?: return null
    return try {
        val bo = ByteArrayOutputStream()
        b.compress(Bitmap.CompressFormat.JPEG, 72, bo)
        Triple(bo.toByteArray(), b.width, b.height)
    } catch (e: Exception) { null }
}

fun loadAvatar(ctx: Context, uri: Uri): ByteArray? {
    val bmp = decodeScaled(ctx, uri, 480) ?: return null
    return try {
        val side = minOf(bmp.width, bmp.height)
        val sq = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
        val out = Bitmap.createScaledBitmap(sq, 160, 160, true)
        val bo = ByteArrayOutputStream()
        out.compress(Bitmap.CompressFormat.JPEG, 80, bo)
        bo.toByteArray()
    } catch (e: Exception) { null }
}

fun clean(s: String) = s.lowercase().filter { it in 'a'..'z' || it in 'а'..'я' || it == 'ё' || it in '0'..'9' || it == '_' }.take(20)

class FireWallActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val cfg = try { assets.open("firebase-config.js").bufferedReader().readText() } catch (e: Exception) { "" }
        Net.key = Regex("apiKey:\\s*\"([^\"]+)\"").find(cfg)?.groupValues?.get(1) ?: ""
        Net.db = (Regex("databaseURL:\\s*\"([^\"]+)\"").find(cfg)?.groupValues?.get(1) ?: "").trimEnd('/')
        val sp = getSharedPreferences("fw", 0)
        Net.uid = sp.getString("uid", "") ?: ""
        Net.refresh = sp.getString("refresh", "") ?: ""
        Net.nick = sp.getString("nick", "") ?: ""
        T.dark = sp.getBoolean("dark", false)
        T.listMode = sp.getBoolean("list", false)
        T.old = sp.getBoolean("old", false)
        Lang.en = when (sp.getString("lang", "")) { "en" -> true; "ru" -> false; else -> Locale.getDefault().language != "ru" }
        T.accent = sp.getInt("accent", 0).coerceIn(0, T.pal.size - 1)
        setContent { App(sp) }
    }
}

fun Modifier.press(onClick: () -> Unit): Modifier = composed {
    val src = remember { MIS() }
    val p by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (p) 0.88f else 1f, spring(dampingRatio = 0.4f, stiffness = 450f), label = "press")
    val h = LocalHapticFeedback.current
    this.graphicsLayer { scaleX = sc; scaleY = sc }
        .clickable(interactionSource = src, indication = null) {
            h.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        }
}

@Composable
fun Ava(m: Modifier, group: Boolean = false, fill: Color? = null, img: ImageBitmap? = null) {
    if (img != null) {
        Image(bitmap = img, contentDescription = null, contentScale = ContentScale.Crop,
            modifier = m.aspectRatio(1f).clip(CircleShape).border(3.dp, T.avaRing, CircleShape))
        return
    }
    Canvas(m.aspectRatio(1f)) {
        val s = size.width / 100f
        val fg = if (fill != null) Color(0xFF3A2A25) else T.avaFg
        drawCircle(fill ?: T.avaFill, 45 * s, center)
        drawCircle(T.avaRing, 45 * s, center, style = Stroke(9 * s))
        fun person(cx: Float, cy: Float, k: Float) {
            drawCircle(fg, 8 * s * k, Offset(cx * s, (cy - 12 * k) * s))
            val p = Path().apply {
                moveTo((cx - 15 * k) * s, (cy + 26 * k) * s)
                cubicTo((cx - 15 * k) * s, (cy + 10 * k) * s, (cx - 10 * k) * s, cy * s, cx * s, cy * s)
                cubicTo((cx + 10 * k) * s, cy * s, (cx + 15 * k) * s, (cy + 10 * k) * s, (cx + 15 * k) * s, (cy + 26 * k) * s)
                close()
            }
            drawPath(p, fg)
        }
        if (group) { person(35f, 52f, 0.8f); person(65f, 52f, 0.8f) } else person(50f, 50f, 1f)
    }
}

@Composable
fun Field(v: String, onV: (String) -> Unit, hint: String, mod: Modifier = Modifier, onGo: () -> Unit = {}, password: Boolean = false, plain: Boolean = false) {
    Box((if (plain) mod else mod.fieldSurface()).padding(horizontal = 18.dp, vertical = 14.dp)) {
        if (v.isEmpty()) Text(hint, color = T.muted, fontSize = 16.sp)
        BasicTextField(v, onV, singleLine = true, textStyle = WIDE_STYLE.merge(TextStyle(fontSize = 16.sp, color = T.txt)),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onGo() }),
            visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun GradBtnOld(t: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().press(onClick).clip(RoundedCornerShape(22.dp)).background(T.fire).border(4.dp, T.ink, RoundedCornerShape(22.dp)).padding(vertical = 13.dp),
        contentAlignment = Alignment.Center) { Text(t, fontWeight = FontWeight.ExtraBold, color = ON_FIRE) }
}

@Composable
fun Head(t: String, onBack: () -> Unit, ava: Boolean = false, group: Boolean = false, onExit: (() -> Unit)? = null, float: Boolean = false, hz: HazeState? = null, avFill: Color? = null, onInfo: (() -> Unit)? = null, avImg: ImageBitmap? = null, exitLabel: String = L("Выйти")) {
    Column(if (float) Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)
        .then(if (hz != null) Modifier.hazeChild(state = hz, shape = RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(T.glass.copy(alpha = 0.3f)) else Modifier.clip(RoundedCornerShape(26.dp)).background(T.glass))
        .border(1.dp, T.glassLine, RoundedCornerShape(26.dp)) else Modifier) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (!(isWide() && ava)) HeadBtn("back", onBack)
            if (ava) { Ava(Modifier.width(40.dp).then(if (onInfo != null) Modifier.press(onInfo) else Modifier), group, avFill, avImg); Spacer(Modifier.width(10.dp)) }
            Text(t, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = T.txt, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (onExit != null) {
                HeadBtn("dots", onExit)
            }
        }
        if (!float && T.old) Box(Modifier.fillMaxWidth().height(4.dp).background(T.ink))
    }
}

@Composable
fun App(sp: SharedPreferences) {
    val act = LocalContext.current as Activity
    LaunchedEffect(T.dark) {
        val c = if (T.dark) 0xFF140C0A.toInt() else 0xFFFFF8F1.toInt()
        act.window.statusBarColor = c; act.window.navigationBarColor = c
        WindowCompat.getInsetsController(act.window, act.window.decorView).apply {
            isAppearanceLightStatusBars = !T.dark; isAppearanceLightNavigationBars = !T.dark
        }
    }
    var logged by remember { mutableStateOf(Net.uid.isNotEmpty()) }
    ProvideTextStyle(WIDE_STYLE) {
    if (!logged) Login {
        sp.edit().putString("uid", Net.uid).putString("refresh", Net.refresh).putString("nick", Net.nick).apply()
        logged = true
    } else Main(sp)
    }
}

@Composable
fun Login(onDone: () -> Unit) {
    var reg by remember { mutableStateOf(true) }
    var n by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val sc = rememberCoroutineScope()
    fun go() {
        val nick = clean(n)
        if (busy) return
        if (nick.length < 3) { msg = L("Ник: минимум 3 символа (буквы, цифры, _)"); return }
        if (pw.length < 6) { msg = L("Пароль: минимум 6 символов"); return }
        if (Net.key.isEmpty() || Net.db.isEmpty() || Net.key.contains(L("ВСТАВЬТЕ"))) { msg = L("Заполните firebase-config.js"); return }
        busy = true; msg = if (reg) L("Создаём профиль…") else L("Входим…")
        sc.launch {
            try { withContext(Dispatchers.IO) { Net.auth(nick, pw, reg) }; onDone() }
            catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                msg = when (e.message) {
                    "taken" -> L("Этот ник занят, выберите другой")
                    "bad" -> L("Неверный ник или пароль")
                    "noprov" -> L("В Firebase не включён вход по Email/паролю")
                    else -> L("Не удалось подключиться")
                }
            }
            busy = false
        }
    }
    Box(Modifier.fillMaxSize().background(T.bg), contentAlignment = Alignment.Center) {
    Column(Modifier.widthIn(max = 460.dp).verticalScroll(rememberScrollState()).padding(28.dp), verticalArrangement = Arrangement.Center) {
        Text("FireWall", color = T.a1, fontSize = 52.sp, fontFamily = WIDE)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().then(if (T.old) Modifier.clip(RoundedCornerShape(22.dp)).border(4.dp, T.ink, RoundedCornerShape(22.dp)) else Modifier.clip(CircleShape).background(T.other).padding(4.dp))) {
            listOf(true to L("Регистрация"), false to L("Вход")).forEach { (mode, label) ->
                Box(Modifier.weight(1f).press { reg = mode; msg = "" }.then(if (T.old) Modifier else Modifier.clip(CircleShape))
                    .background(if (reg == mode) T.fire else SolidColor(Color.Transparent)).padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center) {
                    Text(label, fontWeight = FontWeight.ExtraBold, color = if (reg == mode) ON_FIRE else T.txt)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Field(n, { n = it }, L("ник (3–20 символов)"), Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        Field(pw, { pw = it }, L("пароль (от 6 символов)"), Modifier.fillMaxWidth(), ::go, true)
        Spacer(Modifier.height(14.dp))
        GradBtn(if (reg) L("Создать профиль") else L("Войти")) { go() }
        Spacer(Modifier.height(10.dp))
        Text(msg, color = T.muted)
    }
    }
}

@Composable
fun Main(sp: SharedPreferences) {
    var contacts by remember { mutableStateOf(mapOf<String, String>()) }
    var groups by remember { mutableStateOf(mapOf<String, String>()) }
    var chat by rememberSaveable { mutableStateOf<String?>(null) }
    var shownChat by rememberSaveable { mutableStateOf("") }
    var sheet by rememberSaveable { mutableStateOf<String?>(null) }
    var shownSheet by rememberSaveable { mutableStateOf("") }
    val names = contacts.mapValues { PS.map[it.key]?.dn?.ifBlank { null } ?: it.value } + groups.mapKeys { "g:" + it.key }
    val sc = rememberCoroutineScope()
    fun refresh() { sc.launch { try { contacts = withContext(Dispatchers.IO) { Net.contacts() }; groups = withContext(Dispatchers.IO) { Net.groups() }; Blk.set = withContext(Dispatchers.IO) { Net.blocked() }; Clr.map = withContext(Dispatchers.IO) { Net.cleared() }; netOk() } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() } } }
    LaunchedEffect(Unit) { while (true) { refresh(); delay(5000) } }
    LaunchedEffect(NS.s) { if (NS.s == 2) { delay(1300); if (NS.s == 2) NS.s = 0 } }
    LaunchedEffect(contacts.keys.sorted().joinToString(",")) {
        while (true) {
            val ids = contacts.keys.toList() + Net.uid
            val got = withContext(Dispatchers.IO) { ids.mapNotNull { u -> try { Net.profile(u)?.let { u to it } } catch (e: Exception) { null } }.toMap() }
            PS.map = PS.map + got
            for ((u, pr) in got) {
                if (pr.av > 0 && PS.ver[u] != pr.av) {
                    try {
                        val bytes = withContext(Dispatchers.IO) { Net.avatar(u) }
                        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        if (bmp != null) { PS.imgs = PS.imgs + (u to bmp.asImageBitmap()); PS.ver = PS.ver + (u to pr.av) }
                    } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e }
                } else if (pr.av == 0L && PS.imgs.containsKey(u)) { PS.imgs = PS.imgs - u; PS.ver = PS.ver - u }
            }
            delay(20000)
        }
    }
    BackHandler(chat != null || sheet != null) { if (chat != null) chat = null else sheet = null }
    val block = Modifier.fillMaxSize().background(T.bg).pointerInput(Unit) { detectTapGestures { } }
    val wide = isWide()
    Box(Modifier.fillMaxSize().background(T.bg)) {
        if (wide) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(0.38f).fillMaxHeight()) { Home(names, { shownChat = it; chat = it }, { shownSheet = it; sheet = it }) }
                if (T.old) Box(Modifier.width(4.dp).fillMaxHeight().background(T.ink))
                Column(Modifier.weight(0.62f).fillMaxHeight().imePadding()) {
                    val id = chat
                    if (id != null) Chat(id, names[id] ?: "", { chat = null }, { chat = null; refresh() }, contacts[id] ?: "", names)
                    else Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (!T.old) ChatWallpaper()
                        Text(L("Выберите чат"), color = T.muted)
                    }
                }
            }
        } else {
            Home(names, { shownChat = it; chat = it }, { shownSheet = it; sheet = it })
            AnimatedVisibility(chat != null, enter = slideInHorizontally { it } + fadeIn(), exit = slideOutHorizontally { it } + fadeOut()) {
                Column(block.imePadding()) { Chat(shownChat, names[shownChat] ?: "", { chat = null }, { chat = null; refresh() }, contacts[shownChat] ?: "", names) }
            }
        }
        AnimatedVisibility(sheet != null, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
            Box(block, contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = 640.dp).fillMaxHeight()) { Sheet(shownSheet, sp, contacts, { sheet = null }, { refresh(); sheet = null }, { shownSheet = it; sheet = it }) }
            }
        }
        NetBadge(Modifier.align(Alignment.TopEnd).padding(top = 11.dp, end = 62.dp)) { NS.s = 1; refresh() }
    }
}

@Composable
fun Home(contacts: Map<String, String>, openChat: (String) -> Unit, openSheet: (String) -> Unit) {
    val ids = contacts.keys.sortedBy { contacts[it] ?: "" }
    val pages = maxOf(1, (ids.size + 19) / 20)
    val ps = rememberPagerState(pageCount = { pages })
    var menu by remember { mutableStateOf(false) }
    val dens = LocalDensity.current
    val hz = remember { HazeState() }
    val list = T.listMode || isWide()
    val gap = if (T.old) 4.dp else 8.dp
    val bias by animateFloatAsState(if (list) 0f else -1f, spring(dampingRatio = 0.8f, stiffness = 220f), label = "capx")
    val sz by animateDpAsState(if (list) 52.dp else 66.dp, animationSpec = spring(dampingRatio = 0.8f, stiffness = 260f), label = "capsz")
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().haze(state = hz)) {
            Crossfade(targetState = list, label = "mode") { isList ->
                if (isList) {
                    Column(Modifier.fillMaxSize()) {
                        Text("FireWall", color = T.a1, fontSize = 30.sp, fontFamily = WIDE, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 40.dp, bottom = 12.dp))
                        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 150.dp)) {
                            itemsIndexed(ids, key = { _, id -> id }) { idx, id ->
                                val ls: Shape = if (T.old) RoundedCornerShape(22.dp) else segShape(idx, ids.size)
                                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = if (T.old) 5.dp else 1.dp).press { openChat(id) }
                                    .clip(ls).background(if (T.old) T.tile else T.other).bdr(3.dp, ls).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Ava(Modifier.width(54.dp), id.startsWith("g:"), PS.fill(id), PS.imgs[id])
                                    Spacer(Modifier.width(14.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(contacts[id] ?: "", color = T.txt, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(if (id.startsWith("g:")) L("Группа") else (PS.map[id]?.bio ?: ""), color = T.txt.copy(alpha = 0.65f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Box(Modifier.fillMaxSize()) {
                        Column(Modifier.padding(top = 40.dp)) {
                            Box(if (T.old) Modifier.padding(horizontal = 18.dp).clip(RoundedCornerShape(36.dp)).background(T.ink).padding(5.dp) else Modifier.padding(horizontal = 14.dp)) {
                                Box(if (T.old) Modifier.clip(RoundedCornerShape(31.dp)) else Modifier) {
                                    HorizontalPager(ps) { p ->
                                        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                                            for (r in 0 until 5) Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                                                for (c in 0 until 4) {
                                                    val id = ids.getOrNull(p * 20 + r * 4 + c)
                                                    Box(Modifier.weight(1f).aspectRatio(1.1f).clip(if (T.old) RectangleShape else RoundedCornerShape(26.dp)).background(T.tile).then(if (id != null) Modifier.press { openChat(id) } else Modifier),
                                                        contentAlignment = Alignment.Center) {
                                                        if (id != null) {
                                                            Ava(Modifier.fillMaxWidth(0.6f).padding(bottom = 9.dp), id.startsWith("g:"), PS.fill(id), PS.imgs[id])
                                                            Text(contacts[id] ?: "", color = T.txt, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                                                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                                                                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 3.dp, vertical = 3.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Row(Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp).dotsBox(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                for (i in 0 until pages) {
                                    val w by animateDpAsState(if (ps.currentPage == i) 22.dp else 8.dp, label = "dot")
                                    Box(Modifier.width(w).height(8.dp).clip(CircleShape).background(if (ps.currentPage == i) T.a1 else (if (T.old) T.ink else T.dots)))
                                }
                            }
                            Box(Modifier.padding(start = 24.dp, top = 26.dp)) {
                                Box(Modifier.size(if (T.old) 66.dp else 72.dp).press { menu = !menu }.fabSurface(), contentAlignment = Alignment.Center) {
                                    Ic("plus", ON_FIRE, Modifier.size(34.dp))
                                }
                                if (menu && !list) {
                                    Popup(alignment = Alignment.TopStart, offset = IntOffset(with(dens) { 76.dp.roundToPx() }, 0), onDismissRequest = { menu = false }) {
                                        PlusMenu(0f, { menu = false }, openSheet)
                                    }
                                }
                            }
                        }
                        Text("FireWall", color = T.a1, fontSize = 38.sp, fontFamily = WIDE,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 26.dp))
                    }
                }
            }
        }
        val cap = CircleShape
        Row(Modifier.align(BiasAlignment(bias, 1f)).padding(horizontal = 18.dp, vertical = 26.dp)
            .capsuleSurface(hz).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(sz).press { openSheet("me") }, contentAlignment = Alignment.Center) {
                Ava(Modifier.size(sz), false, PS.fill(Net.uid), PS.imgs[Net.uid])
            }
            AnimatedVisibility(list) {
                Box(Modifier.padding(start = 0.dp)) {
                    Box(Modifier.size(sz).press { menu = !menu }.clip(CircleShape).background(T.a2).bdr(3.dp, CircleShape), contentAlignment = Alignment.Center) {
                        Ic("plus", ON_FIRE, Modifier.size(sz * 0.5f))
                    }
                    if (menu && list) {
                        Popup(alignment = Alignment.TopCenter, offset = IntOffset(0, with(dens) { -140.dp.roundToPx() }), onDismissRequest = { menu = false }) {
                            PlusMenu(0.5f, { menu = false }, openSheet)
                        }
                    }
                }
            }
            Box(Modifier.size(sz).press { openSheet("cog") }, contentAlignment = Alignment.Center) {
                Ic("gear", T.muted, Modifier.size(sz * 0.8f))
            }
        }
    }
}

@Composable
fun PlusMenu(originX: Float, close: () -> Unit, openSheet: (String) -> Unit) {
    val k = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) { k.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 500f)) }
    Column(Modifier.graphicsLayer { scaleX = k.value; scaleY = k.value; alpha = ((k.value - 0.5f) * 2f).coerceIn(0f, 1f); transformOrigin = TransformOrigin(originX, 0f) }
        .width(230.dp).menuSurface().padding(6.dp)) {
        MenuItem("plus", L("Добавить друга")) { close(); openSheet("add") }
        MenuItem("group", L("Создать группу")) { close(); openSheet("group") }
    }
}

@Composable
fun Sheet(kind: String, sp: SharedPreferences, contacts: Map<String, String>, onClose: () -> Unit, onAdded: () -> Unit, onNav: (String) -> Unit) {
    val ctx = LocalContext.current
    when (kind) {
        "add" -> {
            var n by remember { mutableStateOf("") }
            var msg by remember { mutableStateOf("") }
            val sc = rememberCoroutineScope()
            fun add() {
                val nn = clean(n); if (nn.isEmpty()) return
                msg = L("Ищем…")
                sc.launch {
                    try {
                        val r = withContext(Dispatchers.IO) { Net.addContact(nn) }
                        if (r == null) onAdded() else msg = r
                    } catch (e: Exception) { msg = L("Не получилось. Проверьте интернет и правила базы") }
                }
            }
            Head(L("Добавить друга"), onClose)
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(L("Введите ник друга. Свой ник можно посмотреть в профиле: нажми на свою аватарку слева внизу."), color = T.txt)
                Field(n, { n = it }, L("ник"), Modifier.fillMaxWidth(), ::add)
                GradBtn(L("Добавить")) { add() }
                Text(msg, color = T.muted)
            }
        }
        "group" -> {
            var gname by remember { mutableStateOf("") }
            var sel by remember { mutableStateOf(setOf<String>()) }
            var msg by remember { mutableStateOf("") }
            val sc = rememberCoroutineScope()
            fun create() {
                val nm = gname.trim()
                if (nm.isEmpty()) { msg = L("Введите название группы"); return }
                if (sel.isEmpty()) { msg = L("Выберите хотя бы одного друга"); return }
                msg = L("Создаём…")
                sc.launch {
                    try { withContext(Dispatchers.IO) { Net.createGroup(nm.take(30), sel.toList()) }; onAdded() }
                    catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; msg = L("Не получилось. Проверьте правила базы") }
                }
            }
            Head(L("Новая группа"), onClose)
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Field(gname, { gname = it }, L("название группы"), Modifier.fillMaxWidth())
                Text(L("Участники:"), fontWeight = FontWeight.ExtraBold, color = T.txt)
                Column(Modifier.heightIn(max = 300.dp).verticalScroll(rememberScrollState())) {
                    if (contacts.isEmpty()) Text(L("Сначала добавьте друзей кнопкой «+»."), color = T.muted)
                    contacts.entries.sortedBy { it.value }.forEach { (id, name) ->
                        val on = id in sel
                        Row(Modifier.fillMaxWidth().press { sel = if (on) sel - id else sel + id }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Ava(Modifier.width(40.dp), false, PS.fill(id), PS.imgs[id])
                            Spacer(Modifier.width(12.dp))
                            Text(name, color = T.txt, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Box(Modifier.size(26.dp).clip(CircleShape).background(if (on) T.fire else SolidColor(Color.Transparent)).outl(3.dp, CircleShape), contentAlignment = Alignment.Center) {
                                if (on) Ic("check", ON_FIRE, Modifier.size(16.dp))
                            }
                        }
                    }
                }
                GradBtn(L("Создать группу")) { create() }
                Text(msg, color = T.muted)
            }
        }
        "pers" -> {
            Head(L("Персонализация"), onClose)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(L("Цвет приложения"), fontWeight = FontWeight.ExtraBold, color = T.txt)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    T.pal.forEachIndexed { i, c ->
                        val sel = T.accent == i
                        Box(Modifier.size(46.dp).press { T.accent = i; saveUi(sp) }.clip(CircleShape).background(Brush.linearGradient(c))
                            .border(if (sel) 4.dp else 2.dp, if (sel) T.txt else T.ink, CircleShape))
                    }
                }
                Text(L("Цвет меняется сразу во всём приложении."), color = T.muted)
            }
        }
        "terms" -> {
            Head(L("Условия использования"), onClose)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PrivacyBlock(L("Принятие условий"), L("Пользуясь FireWall, вы соглашаетесь с этими условиями. Если вы не согласны, не используйте приложение."))
                PrivacyBlock(L("О приложении"), L("FireWall — частный мессенджер, который развивается как личный проект. Он предоставляется «как есть»: без гарантий бесперебойной работы, сохранности сообщений и отсутствия ошибок."))
                PrivacyBlock(L("Ваш аккаунт"), L("Вы отвечаете за свой ник, пароль и всё, что происходит под вашим аккаунтом. Пароль восстановить нельзя, поэтому храните его сами. Один человек — один аккаунт: выдавать себя за другого нельзя."))
                PrivacyBlock(L("Правила общения"), L("Нельзя использовать приложение для спама, угроз, преследования, оскорблений, мошенничества, распространения незаконных материалов и вредоносных файлов, а также для нарушения прав других людей. Вы отвечаете за то, что пишете и отправляете."))
                PrivacyBlock(L("Ваш контент"), L("Ваши сообщения, голосовые и фото профиля остаются вашими. Отправляя их, вы разрешаете приложению хранить их и доставлять выбранным вами людям, чтобы мессенджер работал."))
                PrivacyBlock(L("Блокировка и удаление"), L("Вы можете заблокировать человека, очистить свою историю и удалять сообщения. Аккаунт, нарушающий эти условия, может быть ограничен или удалён."))
                PrivacyBlock(L("Ответственность"), L("Приложение не заменяет экстренные службы и не подходит для секретной информации: сквозного шифрования нет. Мы не отвечаем за потерянные сообщения и косвенный ущерб в пределах, допустимых законом."))
                PrivacyBlock(L("Изменение условий"), L("Условия могут меняться вместе с приложением. Если вы продолжаете пользоваться FireWall после обновления, вы принимаете новую версию."))
            }
        }
        "lang" -> {
            Head(L("Язык / Language"), onClose)
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("ru" to L("Русский"), "en" to "English").forEach { (code, label) ->
                    val on = (code == "en") == Lang.en
                    Row(Modifier.fillMaxWidth().press { Lang.en = code == "en"; sp.edit().putString("lang", code).apply() }
                        .clip(RoundedCornerShape(16.dp)).background(T.other).padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, color = T.txt, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                        if (on) Ic("check", T.a1, Modifier.size(20.dp))
                    }
                }
            }
        }
        "debug" -> {
            Head("Debug Settings", onClose)
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                ToggleRow(L("Старый дизайн"), T.old) { T.old = !T.old; sp.edit().putBoolean("old", T.old).apply() }
                ToggleRow(L("Типичное расположение контактов"), T.listMode) { T.listMode = !T.listMode; sp.edit().putBoolean("list", T.listMode).apply() }
                Text(L("Контакты списком, как в обычных мессенджерах. Нижняя панель превращается в капсулу с размытием."), color = T.muted)
            }
        }
        "log" -> {
            Head(L("Логи обновлений"), onClose)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                LogBlock("3.1", listOf(L("Горизонтальный режим: список слева, чат справа"), L("Отправка фото в чатах и группах")))
                LogBlock("3.0", listOf(L("Новый дизайн в стиле Material 3 Expressive: тональные поверхности, сегментированные списки, плавающая панель и пружинная анимация"), L("Темы красят всё приложение в свой оттенок, а не только акценты"), L("Обои в чате с узорами в цвет темы")))
                LogBlock("2.11", listOf(L("Раздел «Условия использования»")))
                LogBlock("2.10", listOf(L("Смена языка приложения: русский и английский")))
                LogBlock("2.9.1", listOf(L("Кнопка меню чата стоит в правом верхнем углу"), L("Версия приложения подтягивается автоматически")))
                LogBlock("2.9", listOf(L("Вернули время у каждого сообщения"), L("Меню чата (три точки): заблокировать, очистить историю, удалить контакт или выйти из группы"), L("Долгое нажатие на сообщение: редактировать, переслать, удалить у себя и у всех")))
                LogBlock("2.8", listOf(L("Отметки о прочтении: одна галочка отправлено, две прочитано"), L("Даты над сообщениями: Сегодня, Вчера, день недели или дата"), L("Убрано время у каждого сообщения")))
                LogBlock("2.7", listOf(L("Удаление контакта: кнопка «Удалить» в шапке личного чата"), L("Убран стеклянный режим чатов"), L("Если у профиля есть фото, выбор цвета аватарки скрыт"), L("Раздел «Логи обновлений»")))
                LogBlock("2.6", listOf(L("Жирный широкий шрифт во всём приложении"), L("Убрана подпись под иконкой профиля")))
                LogBlock("2.5", listOf(L("Своё фото профиля"), L("Карточка профиля собеседника"), L("Значки вместо эмодзи")))
                LogBlock("2.4", listOf(L("Голосовые сообщения (до 60 секунд)"), L("Редактирование профиля: имя, «О себе», цвет аватарки"), L("Убран цветной фон чата")))
                LogBlock("2.3", listOf(L("Размытие под плавающими панелями чата")))
                LogBlock("2.2", listOf(L("Персонализация: цвет приложения"), L("Экран «Конфиденциальность»"), L("Группы, меню «+», выход из группы"), L("Постоянная подпись: обновления ставятся поверх")))
                LogBlock("2.1", listOf(L("Индикатор сети"), L("Тёмная тема"), L("Регистрация и вход по нику и паролю")))
                LogBlock("2.0", listOf(L("Приложение переписано на Kotlin и Jetpack Compose"), L("Сетка друзей, личные чаты, анимации и вибрация")))
                LogBlock("1.x", listOf(L("Первые версии на веб-странице: демо-чат и живая переписка")))
            }
        }
        "privacy" -> {
            Head(L("Конфиденциальность"), onClose)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PrivacyBlock(L("Аккаунт"), L("Мы храним ник и технический идентификатор аккаунта. Пароль обрабатывает сервис Firebase Authentication. Приложение не хранит пароль: на телефоне остаётся только токен входа, он удаляется при выходе из профиля. Ник видят другие пользователи, которые ищут вас по нему. Имя, описание, цвет и фото профиля видят ваши друзья. Фото хранится в сжатом виде в той же базе."))
                PrivacyBlock(L("Переписка"), L("Сообщения, списки друзей и групп хранятся в базе Firebase, подключённой к приложению. Передача идёт по защищённому соединению (HTTPS). Участники чата видят отметку о прочтении сообщений. Читать чат могут только его участники, но сквозного шифрования нет: владелец базы технически имеет к ней доступ. Не пишите в чатах пароли и данные банковских карт."))
                PrivacyBlock(L("Разрешения"), L("Приложение использует интернет и микрофон: микрофон работает только пока вы записываете голосовое сообщение. Фото вы выбираете сами через системную галерею, приложение не получает доступ к остальным файлам, контактам, камере и геолокации. Голосовые сообщения и фото хранятся в той же базе, что и чаты."))
                PrivacyBlock(L("Реклама и аналитика"), L("В приложении нет рекламы, трекеров и аналитики."))
                PrivacyBlock(L("Удаление данных"), L("Выход из профиля стирает данные входа с этого телефона. Полное удаление аккаунта и сообщений пока недоступно, оно появится в одном из следующих обновлений."))
                PrivacyBlock(L("Изменения"), L("Этот текст может меняться вместе с приложением. Версия ") + APP_VERSION + ".")
            }
        }
        "me" -> {
            val mine = PS.map[Net.uid]
            var dn by remember { mutableStateOf(mine?.dn ?: "") }
            var bio by remember { mutableStateOf(mine?.bio ?: "") }
            var col by remember { mutableStateOf(mine?.col ?: -1) }
            var msg by remember { mutableStateOf("") }
            val sc = rememberCoroutineScope()
            val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                if (uri != null) sc.launch {
                    msg = L("Загружаем фото…")
                    try {
                        val data = withContext(Dispatchers.IO) { loadAvatar(ctx, uri) }
                        if (data == null) { msg = L("Не удалось открыть фото") } else {
                            withContext(Dispatchers.IO) { Net.saveAvatar(data) }
                            val av = System.currentTimeMillis()
                            val bmp = BitmapFactory.decodeByteArray(data, 0, data.size)
                            PS.imgs = PS.imgs + (Net.uid to bmp.asImageBitmap())
                            val cur = PS.map[Net.uid]
                            val pr = Prof(cur?.dn ?: dn.trim(), cur?.bio ?: bio.trim(), cur?.col ?: col, av)
                            withContext(Dispatchers.IO) { Net.saveProfile(pr) }
                            PS.map = PS.map + (Net.uid to pr); PS.ver = PS.ver + (Net.uid to av)
                            msg = L("Фото обновлено")
                        }
                    } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; msg = L("Не получилось. Проверьте правила базы") }
                }
            }
            Head(L("Профиль"), onClose)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Ava(Modifier.width(110.dp), false, if (col in PS.cols.indices) PS.cols[col] else null, PS.imgs[Net.uid])
                GradBtn(L("Выбрать фото")) { picker.launch("image/*") }
                if (PS.imgs.containsKey(Net.uid)) Text(L("Убрать фото"), color = Color(0xFFE8321F), fontWeight = FontWeight.ExtraBold, modifier = Modifier.press {
                    sc.launch {
                        try {
                            withContext(Dispatchers.IO) { Net.saveAvatar(null) }
                            PS.imgs = PS.imgs - Net.uid; PS.ver = PS.ver - Net.uid
                            val cur = PS.map[Net.uid]
                            val pr = Prof(cur?.dn ?: dn.trim(), cur?.bio ?: bio.trim(), cur?.col ?: col, 0L)
                            withContext(Dispatchers.IO) { Net.saveProfile(pr) }
                            PS.map = PS.map + (Net.uid to pr)
                            msg = L("Фото удалено")
                        } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; msg = L("Не получилось. Проверьте правила базы") }
                    }
                }.padding(8.dp))
                Text("@" + Net.nick, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = T.txt)
                Text(L("Ник менять нельзя: по нему вас находят друзья."), color = T.muted, textAlign = TextAlign.Center)
                if (!PS.imgs.containsKey(Net.uid)) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PS.cols.forEachIndexed { i, c ->
                        Box(Modifier.size(34.dp).press { col = if (col == i) -1 else i }.clip(CircleShape).background(c)
                            .border(if (col == i) 4.dp else 2.dp, if (col == i) T.txt else T.ink, CircleShape))
                    }
                }
                Field(dn, { dn = it.take(24) }, L("имя (как вас видят друзья)"), Modifier.fillMaxWidth())
                Field(bio, { bio = it.take(80) }, L("о себе"), Modifier.fillMaxWidth())
                GradBtn(L("Сохранить")) {
                    msg = L("Сохраняем…")
                    sc.launch {
                        try {
                            val pr = Prof(dn.trim(), bio.trim(), col, PS.map[Net.uid]?.av ?: 0L)
                            withContext(Dispatchers.IO) { Net.saveProfile(pr) }
                            PS.map = PS.map + (Net.uid to pr)
                            msg = L("Сохранено")
                        } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; msg = L("Не получилось. Проверьте правила базы") }
                    }
                }
                Text(msg, color = T.muted)
            }
        }
        else -> {
            var taps by remember { mutableStateOf(0) }
            var lastTap by remember { mutableStateOf(0L) }
            Head(L("Настройки"), onClose)
            Column(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(if (T.old) 14.dp else 2.dp)) {
                        Row(Modifier.fillMaxWidth().then(if (T.old) Modifier else Modifier.clip(segShape(0, 6)).background(T.other).padding(horizontal = 18.dp, vertical = 10.dp)), verticalAlignment = Alignment.CenterVertically) {
                            Text(L("Тёмная тема"), fontWeight = FontWeight.ExtraBold, color = T.txt, modifier = Modifier.weight(1f))
                            Toggle(T.dark) { T.dark = !T.dark; sp.edit().putBoolean("dark", T.dark).apply() }
                        }
                        NavRow(L("Язык / Language"), segShape(1, 6)) { onNav("lang") }
                        NavRow(L("Персонализация"), segShape(2, 6)) { onNav("pers") }
                        NavRow(L("Что нового (логи обновлений)"), segShape(3, 6)) { onNav("log") }
                        NavRow(L("Конфиденциальность"), segShape(4, 6)) { onNav("privacy") }
                        NavRow(L("Условия использования"), segShape(5, 6)) { onNav("terms") }
                    }
                    Text(L("Сообщения хранятся в вашей базе Firebase."), color = T.muted)
                    GradBtn(L("Выйти из профиля")) {
                        sp.edit().remove("uid").remove("refresh").remove("nick").apply()
                        Net.uid = ""; Net.refresh = ""; Net.nick = ""
                        (ctx as Activity).recreate()
                    }
                    Text(L("После выхода можно войти снова по нику и паролю."), color = T.muted)
                }
                Column(Modifier.fillMaxWidth().padding(bottom = 20.dp, top = 8.dp)
                    .pointerInput(Unit) {
                        detectTapGestures {
                            val now = System.currentTimeMillis()
                            if (now - lastTap > 1500) taps = 0
                            lastTap = now
                            taps++
                            if (taps >= 5) { taps = 0; onNav("debug") }
                        }
                    }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("FireWall", color = T.txt, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("Android  ·  Version $APP_VERSION", color = T.muted, fontSize = 13.sp)
                    if (taps in 2..4) Text(L("Осталось нажатий: ") + (5 - taps), color = T.a1, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun Bubble(m: Msg, peer: String, reads: Map<String, String>, onLong: (Msg) -> Unit) {
    val time = remember(m.ts) { SimpleDateFormat("H:mm", Locale.getDefault()).format(Date(m.ts)) }
    val seen = m.mine && !m.k.startsWith("local") && reads.any { (u, k) -> u != Net.uid && k >= m.k }
    val a = remember { Animatable(0.8f) }
    LaunchedEffect(Unit) { a.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 400f)) }
    Box(Modifier.fillMaxWidth().padding(vertical = 3.dp, horizontal = 14.dp),
        contentAlignment = if (m.mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(Modifier.widthIn(max = if (isWide()) 420.dp else 290.dp)
            .graphicsLayer { scaleX = a.value; scaleY = a.value; alpha = ((a.value - 0.8f) * 5f).coerceIn(0f, 1f) }
            .clip(bubbleShape(m.mine))
            .background(if (m.mine) T.fire else SolidColor(if (T.gBub) T.glass else T.other))
            .then(if (T.gBub) Modifier.border(1.dp, T.glassLine, RoundedCornerShape(16.dp)) else Modifier)
            .pointerInput(m) { detectTapGestures(onLongPress = { onLong(m) }) }
            .padding(horizontal = 12.dp, vertical = 8.dp)) {
            if (!m.mine && m.n.isNotEmpty()) Text(m.n, color = T.a1, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            if (m.fw.isNotEmpty()) Text(L("Переслано от ") + m.fw, color = if (m.mine) ON_FIRE else T.a1, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            if (m.ph.isNotEmpty()) PhotoRow(m, peer) else if (m.v.isNotEmpty()) VoiceRow(m, peer) else Text(m.t, color = if (m.mine) ON_FIRE else T.txt, fontWeight = if (m.mine) FontWeight.Bold else FontWeight.Medium)
            Row(Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                val mc = (if (m.mine) ON_FIRE else T.txt).copy(alpha = 0.6f)
                if (m.e) Text(L("изменено  "), color = mc, fontSize = 10.sp)
                Text(time, color = mc, fontSize = 10.sp)
                if (m.mine) { Spacer(Modifier.width(4.dp)); Ic(if (seen) "check2" else "check", ON_FIRE.copy(alpha = if (seen) 1f else 0.55f), Modifier.size(16.dp)) }
            }
        }
    }
}

@Composable
fun ColumnScope.Chat(peer: String, name: String, onBack: () -> Unit, onLeave: () -> Unit, nick: String, targets: Map<String, String>) {
    var msgs by remember(peer) { mutableStateOf(listOf<Msg>()) }
    var txt by remember(peer) { mutableStateOf("") }
    val sc = rememberCoroutineScope()
    val ls = rememberLazyListState()
    var confirm by remember(peer) { mutableStateOf(false) }
    var left by remember(peer) { mutableStateOf(false) }
    var showInfo by remember(peer) { mutableStateOf(false) }
    var reads by remember(peer) { mutableStateOf(mapOf<String, String>()) }
    var wrote by remember(peer) { mutableStateOf("") }
    val lo = LocalLifecycleOwner.current
    var hidden by remember(peer) { mutableStateOf(setOf<String>()) }
    var sel by remember(peer) { mutableStateOf<Msg?>(null) }
    var editing by remember(peer) { mutableStateOf<Msg?>(null) }
    var editText by remember(peer) { mutableStateOf("") }
    var fwdMsg by remember(peer) { mutableStateOf<Msg?>(null) }
    var menu by remember(peer) { mutableStateOf(false) }
    var confirmClear by remember(peer) { mutableStateOf(false) }
    val blocked = peer in Blk.set
    fun vis(l: List<Msg>): List<Msg> {
        val c = Clr.map[ck(peer)] ?: ""
        val b = peer in Blk.set
        return l.filter { it.k !in hidden && it.k > c && (!b || it.mine) }
    }
    fun toggleBlock() {
        val on = peer !in Blk.set
        Blk.set = if (on) Blk.set + peer else Blk.set - peer
        sc.launch {
            try { withContext(Dispatchers.IO) { Net.setBlocked(peer, on) } }
            catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() }
        }
    }
    LaunchedEffect(peer) {
        try { hidden = withContext(Dispatchers.IO) { Net.hiddenSet(peer) } }
        catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e }
    }
    val ctx = LocalContext.current
    val rec = remember(peer) { Recorder(ctx) }
    var recording by remember(peer) { mutableStateOf(false) }
    var secs by remember(peer) { mutableStateOf(0) }
    fun finishRec(send: Boolean) {
        recording = false
        val r = rec.stop()
        if (!send || r == null || r.second < 1) return
        sc.launch {
            try { withContext(Dispatchers.IO) { Net.sendVoice(peer, r.first, r.second) } }
            catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() }
        }
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> if (ok) recording = rec.start() }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) sc.launch {
            NS.s = 1
            try {
                val r = withContext(Dispatchers.IO) { loadPhoto(ctx, uri)?.also { Net.sendPhoto(peer, it.first, it.second, it.third) } }
                if (r != null) netOk() else netFail()
            } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() }
        }
    }
    fun startRec() {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) recording = rec.start()
        else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
    LaunchedEffect(recording) {
        secs = 0
        while (recording) { delay(250); secs = rec.elapsed(); if (secs >= 60) finishRec(true) }
    }
    DisposableEffect(peer) { onDispose { rec.cancel(); VP.stop() } }
    LaunchedEffect(peer) {
        while (true) {
            try {
                if (left) { delay(1500); continue }
                val m = withContext(Dispatchers.IO) { Net.chat(peer) }
                netOk()
                val rd = withContext(Dispatchers.IO) { Net.reads(peer) }
                if (rd != reads) reads = rd
                val lastK = m.lastOrNull()?.k
                if (lastK != null && wrote != lastK && (rd[Net.uid] ?: "") < lastK && peer !in Blk.set && lo.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    wrote = lastK
                    withContext(Dispatchers.IO) { Net.setRead(peer, lastK) }
                }
                if (m != msgs) {
                    val grew = m.size > msgs.size
                    msgs = m
                    if (grew && m.isNotEmpty()) ls.animateScrollToItem(maxOf(0, buildRows(vis(m)).size - 1))
                }
            } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() }
            delay(1500)
        }
    }
    fun send() {
        val t = txt.trim(); if (t.isEmpty()) return
        txt = ""
        val now = System.currentTimeMillis()
        msgs = msgs + Msg("local$now", true, t, now)
        sc.launch {
            try { withContext(Dispatchers.IO) { Net.send(peer, t) }; ls.animateScrollToItem(maxOf(0, buildRows(vis(msgs)).size - 1)) } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() }
        }
    }
    if (confirm) {
        Dialog(onDismissRequest = { confirm = false }) {
            Column(Modifier.card().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text((if (peer.startsWith("g:")) L("Выйти из группы") else L("Удалить контакт")) + " «" + name + "»?", fontWeight = FontWeight.ExtraBold, color = T.txt, fontSize = 17.sp)
                Text(if (peer.startsWith("g:")) L("Группа пропадёт из вашего списка, вернуться в неё будет нельзя.") else L("Контакт пропадёт из вашего списка. Переписка в базе сохранится: если добавить его снова, она вернётся."), color = T.muted)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f).press { confirm = false }.clip(btnShape()).outl(3.dp, btnShape()).padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center) { Text(L("Отмена"), fontWeight = FontWeight.ExtraBold, color = T.txt) }
                    Box(Modifier.weight(1f).press {
                        confirm = false
                        sc.launch {
                            try { withContext(Dispatchers.IO) { if (peer.startsWith("g:")) Net.leaveGroup(peer.substring(2)) else Net.removeContact(peer) }; left = true; onLeave() }
                            catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() }
                        }
                    }.clip(btnShape()).background(SolidColor(Color(0xFFE8321F))).padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center) { Text(if (peer.startsWith("g:")) L("Выйти") else L("Удалить"), fontWeight = FontWeight.ExtraBold, color = Color.White) }
                }
            }
        }
    }
    val isG = peer.startsWith("g:")
    val exit: (() -> Unit)? = { menu = !menu }
    val hz = remember { HazeState() }
    val useHaze = T.fHead || T.fInput
    val rows = buildRows(vis(msgs))
    val avF = PS.fill(peer)
    val info: (() -> Unit)? = if (!isG) ({ showInfo = true }) else null
    if (showInfo) {
        Dialog(onDismissRequest = { showInfo = false }) {
            val bio = PS.map[peer]?.bio ?: ""
            Column(Modifier.card().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Ava(Modifier.width(96.dp), false, avF, PS.imgs[peer])
                Text(name, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = T.txt)
                Text("@" + nick, color = T.muted)
                if (bio.isNotBlank()) Text(bio, color = T.txt, textAlign = TextAlign.Center)
            }
        }
    }
    sel?.let { m ->
        Dialog(onDismissRequest = { sel = null }) {
            Column(Modifier.card().padding(8.dp)) {
                if (m.mine && m.v.isEmpty() && m.ph.isEmpty()) MenuItem("edit", L("Редактировать")) { sel = null; editText = m.t; editing = m }
                MenuItem("forward", L("Переслать")) { sel = null; fwdMsg = m }
                MenuItem("trash", L("Удалить у себя")) {
                    sel = null; hidden = hidden + m.k
                    sc.launch { try { withContext(Dispatchers.IO) { Net.hide(peer, m.k) } } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e } }
                }
                if (m.mine) MenuItem("trash", L("Удалить у всех")) {
                    sel = null; msgs = msgs.filter { it.k != m.k }
                    sc.launch { try { withContext(Dispatchers.IO) { Net.deleteMsg(peer, m) } } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() } }
                }
            }
        }
    }
    editing?.let { m ->
        Dialog(onDismissRequest = { editing = null }) {
            Column(Modifier.card().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(L("Редактировать сообщение"), fontWeight = FontWeight.ExtraBold, color = T.txt, fontSize = 17.sp)
                Field(editText, { editText = it }, L("текст"), Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f).press { editing = null }.clip(btnShape()).outl(3.dp, btnShape()).padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center) { Text(L("Отмена"), fontWeight = FontWeight.ExtraBold, color = T.txt) }
                    Box(Modifier.weight(1f).press {
                        val t = editText.trim()
                        editing = null
                        if (t.isNotEmpty() && t != m.t) {
                            msgs = msgs.map { if (it.k == m.k) it.copy(t = t, e = true) else it }
                            sc.launch { try { withContext(Dispatchers.IO) { Net.editMsg(peer, m.k, t) } } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() } }
                        }
                    }.clip(btnShape()).background(T.fire).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(L("Сохранить"), fontWeight = FontWeight.ExtraBold, color = ON_FIRE)
                    }
                }
            }
        }
    }
    fwdMsg?.let { m ->
        Dialog(onDismissRequest = { fwdMsg = null }) {
            Column(Modifier.card().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(L("Переслать в…"), fontWeight = FontWeight.ExtraBold, color = T.txt, fontSize = 17.sp, modifier = Modifier.padding(6.dp))
                Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                    targets.entries.sortedBy { it.value }.forEach { (id, nm) ->
                        Row(Modifier.fillMaxWidth().press {
                            fwdMsg = null
                            val who = if (m.fw.isNotEmpty()) m.fw else if (m.mine) (PS.map[Net.uid]?.dn?.ifBlank { null } ?: Net.nick) else if (isG && m.n.isNotEmpty()) m.n else name
                            sc.launch { try { withContext(Dispatchers.IO) { Net.forward(m, peer, id, who) } } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() } }
                        }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Ava(Modifier.width(36.dp), id.startsWith("g:"), PS.fill(id), PS.imgs[id])
                            Spacer(Modifier.width(12.dp))
                            Text(nm, color = T.txt, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    if (confirmClear) {
        Dialog(onDismissRequest = { confirmClear = false }) {
            Column(Modifier.card().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(L("Очистить историю?"), fontWeight = FontWeight.ExtraBold, color = T.txt, fontSize = 17.sp)
                Text(L("Сообщения исчезнут только у вас. У собеседников всё останется."), color = T.muted)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.weight(1f).press { confirmClear = false }.clip(btnShape()).outl(3.dp, btnShape()).padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center) { Text(L("Отмена"), fontWeight = FontWeight.ExtraBold, color = T.txt) }
                    Box(Modifier.weight(1f).press {
                        confirmClear = false
                        val lk = msgs.lastOrNull { !it.k.startsWith("local") }?.k
                        if (lk != null) {
                            Clr.map = Clr.map + (ck(peer) to lk)
                            sc.launch { try { withContext(Dispatchers.IO) { Net.setCleared(peer, lk) } } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() } }
                        }
                    }.clip(btnShape()).background(SolidColor(Color(0xFFE8321F))).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                        Text(L("Очистить"), fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
        }
    }
    if (!T.fHead) Head(name, onBack, true, isG, exit, false, null, avF, info, PS.imgs[peer], if (isG) L("Выйти") else L("Удалить"))
    Box(Modifier.weight(1f).fillMaxWidth()) {
        Box(Modifier.fillMaxSize().then(
            if (useHaze) Modifier.haze(state = hz) else Modifier)) {
            if (!T.old) ChatWallpaper()
            LazyColumn(Modifier.fillMaxSize(), state = ls,
                contentPadding = PaddingValues(top = if (T.fHead) 84.dp else 10.dp, bottom = if (T.fInput) 90.dp else 10.dp)) {
                items(rows, key = { it.key }) { r -> if (r.msg != null) Bubble(r.msg, peer, reads) { sel = it } else DayChip(r.label) }
            }
        }
        if (menu) Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { menu = false } }) {
            val k = remember { Animatable(0.5f) }
            LaunchedEffect(Unit) { k.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 500f)) }
            Column(Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 12.dp)
                .graphicsLayer { scaleX = k.value; scaleY = k.value; alpha = ((k.value - 0.5f) * 2f).coerceIn(0f, 1f); transformOrigin = TransformOrigin(1f, 0f) }
                .width(250.dp).menuSurface().padding(6.dp)) {
                if (!isG) MenuItem("block", if (blocked) L("Разблокировать") else L("Заблокировать")) { menu = false; toggleBlock() }
                MenuItem("clear", L("Очистить историю")) { menu = false; confirmClear = true }
                MenuItem("trash", if (isG) L("Выйти из группы") else L("Удалить контакт")) { menu = false; confirm = true }
            }
        }
        if (T.fHead) Box(Modifier.align(Alignment.TopCenter)) { Head(name, onBack, true, isG, exit, true, hz, avF, info, PS.imgs[peer], if (isG) L("Выйти") else L("Удалить")) }
        if (T.fInput) Box(Modifier.align(Alignment.BottomCenter)) { InputBar(txt, { txt = it }, ::send, true, hz, recording, secs, ::startRec, { finishRec(false) }, { finishRec(true) }, onPhoto = { photoPicker.launch("image/*") }) }
    }
    if (!T.fInput) {
        if (T.old) Box(Modifier.fillMaxWidth().height(4.dp).background(T.ink))
        if (blocked) BlockedBar { toggleBlock() } else InputBar(txt, { txt = it }, ::send, false, null, recording, secs, ::startRec, { finishRec(false) }, { finishRec(true) }, onPhoto = { photoPicker.launch("image/*") })
    }
}

@Composable
fun ToggleOld(on: Boolean, onClick: () -> Unit) {
    val x by animateDpAsState(if (on) 24.dp else 0.dp, animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f), label = "tg")
    Box(Modifier.press(onClick).width(56.dp).height(32.dp).clip(CircleShape)
        .background(if (on) T.fire else SolidColor(T.other)).border(3.dp, T.ink, CircleShape).padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart) {
        Box(Modifier.offset(x = x).size(20.dp).clip(CircleShape).background(if (on) ON_FIRE else T.ink))
    }
}

@Composable
fun NetBadge(mod: Modifier, onRetry: () -> Unit) {
    val st = NS.s
    Box(mod.size(30.dp).then(if (st != 0) Modifier.clip(CircleShape).background(T.bg) else Modifier), contentAlignment = Alignment.Center) {
        Crossfade(targetState = st, label = "net") { v ->
            when (v) {
                1 -> NetSpin()
                2 -> NetCheck()
                3 -> NetRetry(onRetry)
                else -> Spacer(Modifier.size(1.dp))
            }
        }
    }
}

@Composable
fun NetSpin() {
    val a by rememberInfiniteTransition(label = "spin").animateFloat(0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "a")
    Canvas(Modifier.size(22.dp).graphicsLayer { rotationZ = a }) {
        val w = 3.2.dp.toPx()
        drawArc(T.a1, 0f, 270f, false, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), style = Stroke(w, cap = StrokeCap.Round))
    }
}

@Composable
fun NetCheck() {
    val k = remember { Animatable(0.3f) }
    LaunchedEffect(Unit) { k.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = 400f)) }
    Canvas(Modifier.size(22.dp).graphicsLayer { scaleX = k.value; scaleY = k.value }) {
        val w = 4.dp.toPx(); val d = size.width
        drawLine(T.a2, Offset(d * 0.12f, d * 0.54f), Offset(d * 0.4f, d * 0.82f), w, StrokeCap.Round)
        drawLine(T.a2, Offset(d * 0.4f, d * 0.82f), Offset(d * 0.9f, d * 0.2f), w, StrokeCap.Round)
    }
}

@Composable
fun NetRetry(onRetry: () -> Unit) {
    val red = Color(0xFFE8321F)
    Canvas(Modifier.size(28.dp).press(onRetry)) {
        val w = 3.dp.toPx()
        val r = (size.width - w) / 2 - 2.dp.toPx()
        val c = center
        drawArc(red, -60f, 290f, false, Offset(c.x - r, c.y - r), Size(2 * r, 2 * r), style = Stroke(w, cap = StrokeCap.Round))
        val th = (-60.0 + 290.0) * PI / 180.0
        val ex = c.x + r * cos(th).toFloat()
        val ey = c.y + r * sin(th).toFloat()
        val bx = sin(th).toFloat()
        val by = -cos(th).toFloat()
        val len = 6.dp.toPx()
        for (sg in listOf(0.65, -0.65)) {
            val rx = bx * cos(sg).toFloat() - by * sin(sg).toFloat()
            val ry = bx * sin(sg).toFloat() + by * cos(sg).toFloat()
            drawLine(red, Offset(ex, ey), Offset(ex + rx * len, ey + ry * len), w, StrokeCap.Round)
        }
        drawLine(red, Offset(c.x, c.y - r * 0.42f), Offset(c.x, c.y + r * 0.1f), w * 0.85f, StrokeCap.Round)
        drawCircle(red, w * 0.6f, Offset(c.x, c.y + r * 0.46f))
    }
}

@Composable
fun MenuItem(icon: String, label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().press(onClick).clip(RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Ic(icon, T.a1, Modifier.size(24.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontWeight = FontWeight.ExtraBold, color = T.txt)
    }
}

@Composable
fun InputBar(txt: String, onTxt: (String) -> Unit, onSend: () -> Unit, float: Boolean, hz: HazeState? = null,
             recording: Boolean = false, secs: Int = 0, onMic: () -> Unit = {}, onCancelRec: () -> Unit = {}, onSendRec: () -> Unit = {}, onPhoto: () -> Unit = {}) {
    val active = txt.isNotBlank()
    val shape = RoundedCornerShape(28.dp)
    val pulse by rememberInfiniteTransition(label = "rec").animateFloat(0.3f, 1f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "p")
    Row(Modifier.fillMaxWidth().then(
        if (float) Modifier.padding(10.dp).then(if (hz != null) Modifier.hazeChild(state = hz, shape = shape).clip(shape).background(T.glass.copy(alpha = 0.3f)) else Modifier.clip(shape).background(T.glass)).border(1.dp, T.glassLine, shape).padding(6.dp)
        else Modifier.padding(10.dp)), verticalAlignment = Alignment.CenterVertically) {
        if (recording) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(12.dp).graphicsLayer { alpha = pulse }.clip(CircleShape).background(Color(0xFFE8321F)))
            Spacer(Modifier.width(10.dp))
            Text(L("Запись  %d:%02d").format(secs / 60, secs % 60), color = T.txt, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            Text(L("Отмена"), color = T.muted, fontWeight = FontWeight.Bold, modifier = Modifier.press(onCancelRec).padding(12.dp))
            Box(Modifier.size(48.dp).press(onSendRec).clip(CircleShape).background(sendBg(true)).bdr(3.dp, CircleShape), contentAlignment = Alignment.Center) {
                Ic("send", ON_FIRE, Modifier.size(24.dp))
            }
        } else {
            Box(Modifier.size(46.dp).press(onPhoto).clip(CircleShape).background(T.other).bdr(3.dp, CircleShape), contentAlignment = Alignment.Center) { Ic("image", T.muted, Modifier.size(24.dp)) }
            Spacer(Modifier.width(8.dp))
            Field(txt, onTxt, L("Сообщение"), Modifier.weight(1f), onSend, false, float)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.size(48.dp).press { if (active) onSend() else onMic() }.clip(CircleShape).background(sendBg(active)).bdr(3.dp, CircleShape), contentAlignment = Alignment.Center) {
                Ic(if (active) "send" else "mic", sendFg(active), Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun ToggleRow(label: String, on: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = T.txt, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Toggle(on, onClick)
    }
}

@Composable
fun NavRow(label: String, shape: Shape = RoundedCornerShape(16.dp), onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().press(onClick).clip(shape).background(T.other).padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = T.txt, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
        Ic("next", T.muted, Modifier.size(20.dp))
    }
}

@Composable
fun PrivacyBlock(title: String, text: String) {
    Column(Modifier.then(if (T.old) Modifier else Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(T.other).padding(18.dp)), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontWeight = FontWeight.ExtraBold, color = T.txt, fontSize = 16.sp)
        Text(text, color = T.muted)
    }
}

object VP {
    var playing by mutableStateOf("")
    var prog by mutableStateOf(0f)
    private var mp: MediaPlayer? = null

    fun stop() {
        val p = mp; mp = null
        try { p?.stop() } catch (e: Exception) {}
        try { p?.release() } catch (e: Exception) {}
        playing = ""; prog = 0f
    }

    fun start(path: String, id: String) {
        stop()
        val p = MediaPlayer()
        try {
            p.setDataSource(path); p.prepare()
            p.setOnCompletionListener { stop() }
            p.start(); mp = p; playing = id
        } catch (e: Exception) { try { p.release() } catch (x: Exception) {} }
    }

    fun tick() {
        val p = mp ?: return
        try { prog = if (p.duration > 0) p.currentPosition.toFloat() / p.duration else 0f } catch (e: Exception) {}
    }
}

class Recorder(private val ctx: Context) {
    private var mr: MediaRecorder? = null
    private var file: File? = null
    private var t0 = 0L

    fun start(): Boolean {
        cancel()
        return try {
            val f = File(ctx.cacheDir, "rec" + System.currentTimeMillis() + ".m4a")
            @Suppress("DEPRECATION")
            val r = if (android.os.Build.VERSION.SDK_INT >= 31) MediaRecorder(ctx) else MediaRecorder()
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioChannels(1); r.setAudioSamplingRate(16000); r.setAudioEncodingBitRate(24000)
            r.setOutputFile(f.absolutePath)
            r.prepare(); r.start()
            mr = r; file = f; t0 = System.currentTimeMillis()
            true
        } catch (e: Exception) { cancel(); false }
    }

    fun elapsed(): Int = ((System.currentTimeMillis() - t0) / 1000).toInt()

    fun stop(): Pair<ByteArray, Int>? {
        val r = mr ?: return null
        val f = file
        val dur = elapsed()
        mr = null; file = null
        return try {
            r.stop(); r.release()
            val b = f!!.readBytes(); f.delete()
            Pair(b, dur)
        } catch (e: Exception) {
            try { r.release() } catch (x: Exception) {}
            f?.delete()
            null
        }
    }

    fun cancel() {
        val r = mr; val f = file
        mr = null; file = null
        try { r?.stop() } catch (e: Exception) {}
        try { r?.release() } catch (e: Exception) {}
        f?.delete()
    }
}

@Composable
fun VoiceRow(m: Msg, peer: String) {
    val ctx = LocalContext.current
    val sc = rememberCoroutineScope()
    val on = VP.playing == m.v
    val fg = if (m.mine) ON_FIRE else T.txt
    LaunchedEffect(on) { while (on) { VP.tick(); delay(100) } }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp).press {
            if (on) VP.stop() else sc.launch {
                try {
                    val f = File(ctx.cacheDir, m.v + ".m4a")
                    if (!f.exists()) withContext(Dispatchers.IO) { f.writeBytes(Net.voice(peer, m.v)) }
                    VP.start(f.absolutePath, m.v)
                } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; netFail() }
            }
        }.clip(CircleShape).background(fg.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Ic(if (on) "pause" else "play", fg, Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.width(130.dp).height(5.dp).clip(CircleShape).background(fg.copy(alpha = 0.2f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(if (on) VP.prog.coerceIn(0f, 1f) else 0f).background(fg))
            }
            Text("%d:%02d".format(m.d / 60, m.d % 60), color = fg.copy(alpha = 0.7f), fontSize = 11.sp)
        }
    }
}

@Composable
fun Ic(kind: String, color: Color, mod: Modifier = Modifier) {
    Canvas(mod) {
        val k = size.width / 24f
        val w = 2.8f * k
        val rc = StrokeCap.Round
        fun pt(x: Float, y: Float) = Offset(x * k, y * k)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, sw: Float = w) = drawLine(color, pt(x1, y1), pt(x2, y2), sw, rc)
        fun poly(vararg p: Float, sw: Float = w) {
            val path = Path().apply { moveTo(p[0] * k, p[1] * k); var i = 2; while (i < p.size) { lineTo(p[i] * k, p[i + 1] * k); i += 2 } }
            drawPath(path, color, style = Stroke(sw, cap = rc, join = StrokeJoin.Round))
        }
        when (kind) {
            "send" -> drawPath(Path().apply { moveTo(3f * k, 3f * k); lineTo(21.5f * k, 12f * k); lineTo(3f * k, 21f * k); lineTo(8f * k, 12f * k); close() }, color)
            "mic" -> {
                drawRoundRect(color, pt(8.5f, 2f), Size(7f * k, 13f * k), CornerRadius(3.5f * k))
                drawArc(color, 0f, 180f, false, pt(5f, 6.5f), Size(14f * k, 11.5f * k), style = Stroke(w, cap = rc))
                line(12f, 18f, 12f, 21.5f)
                line(8f, 21.5f, 16f, 21.5f)
            }
            "plus" -> { line(12f, 4.5f, 12f, 19.5f, 3.2f * k); line(4.5f, 12f, 19.5f, 12f, 3.2f * k) }
            "group" -> {
                drawCircle(color, 3.4f * k, pt(8.5f, 8f))
                drawCircle(color, 2.8f * k, pt(16.5f, 9f))
                drawPath(Path().apply { moveTo(2.5f * k, 20f * k); cubicTo(2.5f * k, 15f * k, 5.5f * k, 13.5f * k, 8.5f * k, 13.5f * k); cubicTo(11.5f * k, 13.5f * k, 14.5f * k, 15f * k, 14.5f * k, 20f * k); close() }, color)
                drawPath(Path().apply { moveTo(15f * k, 20f * k); cubicTo(15f * k, 16.5f * k, 16.5f * k, 14.5f * k, 18.5f * k, 14.5f * k); cubicTo(20.5f * k, 14.5f * k, 22f * k, 16.5f * k, 22f * k, 20f * k); close() }, color)
            }
            "gear" -> {
                for (i in 0 until 8) {
                    val a = i * PI / 4
                    val ca = cos(a).toFloat(); val sa = sin(a).toFloat()
                    line(12f + ca * 6.8f, 12f + sa * 6.8f, 12f + ca * 10f, 12f + sa * 10f, 3.6f * k)
                }
                drawCircle(color, 6f * k, pt(12f, 12f), style = Stroke(3f * k))
            }
            "play" -> drawPath(Path().apply { moveTo(7f * k, 4.5f * k); lineTo(19.5f * k, 12f * k); lineTo(7f * k, 19.5f * k); close() }, color)
            "pause" -> {
                drawRoundRect(color, pt(6f, 4.5f), Size(4.2f * k, 15f * k), CornerRadius(1.5f * k))
                drawRoundRect(color, pt(13.8f, 4.5f), Size(4.2f * k, 15f * k), CornerRadius(1.5f * k))
            }
            "back" -> poly(15f, 4.5f, 7.5f, 12f, 15f, 19.5f, sw = 3f * k)
            "next" -> poly(9f, 4.5f, 16.5f, 12f, 9f, 19.5f, sw = 3f * k)
            "check" -> poly(5f, 12.5f, 10f, 17.5f, 19f, 7f, sw = 3.4f * k)
            "dots" -> { drawCircle(color, 2.2f * k, pt(12f, 5f)); drawCircle(color, 2.2f * k, pt(12f, 12f)); drawCircle(color, 2.2f * k, pt(12f, 19f)) }
            "block" -> { drawCircle(color, 8f * k, pt(12f, 12f), style = Stroke(w)); line(6.5f, 6.5f, 17.5f, 17.5f) }
            "trash" -> { line(4.5f, 6.5f, 19.5f, 6.5f); poly(9f, 6.5f, 9f, 4f, 15f, 4f, 15f, 6.5f); poly(6.5f, 9f, 7.5f, 20f, 16.5f, 20f, 17.5f, 9f) }
            "clear" -> { line(4f, 7f, 20f, 7f); line(4f, 12f, 14f, 12f); line(4f, 17f, 9f, 17f); line(16f, 15f, 21f, 20f); line(21f, 15f, 16f, 20f) }
            "edit" -> { line(5.5f, 18.5f, 17.5f, 6.5f, 3.4f * k); line(4f, 21f, 12f, 21f) }
            "forward" -> { poly(14f, 5.5f, 20.5f, 12f, 14f, 18.5f); line(20f, 12f, 4f, 12f) }
            "image" -> { drawRoundRect(color, pt(3f, 4f), Size(18f * k, 16f * k), CornerRadius(3f * k), style = Stroke(w)); drawCircle(color, 1.8f * k, pt(8f, 9f)); poly(3.5f, 18f, 9f, 12.5f, 13f, 16f, 15.5f, 13.5f, 20.5f, 18f) }
            "check2" -> { poly(2f, 12.5f, 7f, 17.5f, 16f, 7f, sw = 3f * k); poly(8f, 14f, 12f, 17.5f, 21f, 7f, sw = 3f * k) }
        }
    }
}

@Composable
fun LogBlock(version: String, lines: List<String>) {
    Column(Modifier.then(if (T.old) Modifier else Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(T.other).padding(18.dp)), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(L("Версия ") + version, fontWeight = FontWeight.ExtraBold, color = T.a1, fontSize = 16.sp)
        lines.forEach { Text("• $it", color = T.txt) }
    }
}

class ChatRow(val key: String, val msg: Msg?, val label: String = "")

fun dayLabel(ts: Long): String {
    val now = Calendar.getInstance()
    val c = Calendar.getInstance().apply { timeInMillis = ts }
    fun mid(x: Calendar): Long {
        val y = x.clone() as Calendar
        y.set(Calendar.HOUR_OF_DAY, 0); y.set(Calendar.MINUTE, 0); y.set(Calendar.SECOND, 0); y.set(Calendar.MILLISECOND, 0)
        return y.timeInMillis
    }
    val d = Math.round((mid(now) - mid(c)) / 86400000.0).toInt()
    val months = listOf(L("января"), L("февраля"), L("марта"), L("апреля"), L("мая"), L("июня"), L("июля"), L("августа"), L("сентября"), L("октября"), L("ноября"), L("декабря"))
    val days = listOf(L("Воскресенье"), L("Понедельник"), L("Вторник"), L("Среда"), L("Четверг"), L("Пятница"), L("Суббота"))
    return when {
        d <= 0 -> L("Сегодня")
        d == 1 -> L("Вчера")
        d < 7 -> days[c.get(Calendar.DAY_OF_WEEK) - 1]
        c.get(Calendar.YEAR) == now.get(Calendar.YEAR) -> "${c.get(Calendar.DAY_OF_MONTH)} ${months[c.get(Calendar.MONTH)]}"
        else -> "${c.get(Calendar.DAY_OF_MONTH)} ${months[c.get(Calendar.MONTH)]} ${c.get(Calendar.YEAR)}" + L(" г.")
    }
}

fun buildRows(msgs: List<Msg>): List<ChatRow> {
    val out = ArrayList<ChatRow>()
    var last = ""
    for (m in msgs) {
        val c = Calendar.getInstance().apply { timeInMillis = m.ts }
        val dk = "" + c.get(Calendar.YEAR) + "-" + c.get(Calendar.DAY_OF_YEAR)
        if (dk != last) { last = dk; out.add(ChatRow("d" + m.k, null, dayLabel(m.ts))) }
        out.add(ChatRow(m.k, m, ""))
    }
    return out
}

@Composable
fun DayChip(label: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(label, color = T.muted, fontSize = 12.sp, modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(if (T.old) T.other else T.tile).padding(horizontal = 12.dp, vertical = 4.dp))
    }
}

@Composable
fun BlockedBar(onUnblock: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(L("Вы заблокировали этого человека. Его сообщения вам не показываются."), color = T.muted, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        GradBtn(L("Разблокировать")) { onUnblock() }
    }
}

@Composable
fun GradBtn(t: String, onClick: () -> Unit) {
    if (T.old) { GradBtnOld(t, onClick); return }
    val src = remember { MIS() }
    val pr by src.collectIsPressedAsState()
    val r by animateDpAsState(if (pr) 14.dp else 30.dp, animationSpec = spring(dampingRatio = 0.5f, stiffness = 500f), label = "btnr")
    val sc by animateFloatAsState(if (pr) 0.97f else 1f, label = "btns")
    val h = LocalHapticFeedback.current
    Box(Modifier.fillMaxWidth().graphicsLayer { scaleX = sc; scaleY = sc }.clip(RoundedCornerShape(r)).background(T.prim)
        .clickable(interactionSource = src, indication = null) { h.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() }
        .padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        Text(t, fontWeight = FontWeight.ExtraBold, color = T.onPrim)
    }
}

@Composable
fun Toggle(on: Boolean, onClick: () -> Unit) {
    if (T.old) { ToggleOld(on, onClick); return }
    val x by animateDpAsState(if (on) 22.dp else 0.dp, animationSpec = spring(dampingRatio = 0.5f, stiffness = 400f), label = "tg")
    val ts by animateDpAsState(if (on) 24.dp else 16.dp, animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f), label = "ts")
    Box(Modifier.press(onClick).width(56.dp).height(34.dp).clip(CircleShape)
        .background(if (on) T.prim else T.tile).then(if (on) Modifier else Modifier.border(2.dp, T.ink.copy(alpha = 0.7f), CircleShape)),
        contentAlignment = Alignment.CenterStart) {
        Box(Modifier.padding(start = 5.dp).offset(x = x).size(ts).clip(CircleShape).background(if (on) T.onPrim else T.ink), contentAlignment = Alignment.Center) {
            if (on) Ic("check", T.prim, Modifier.size(14.dp))
        }
    }
}

@Composable
fun HeadBtn(kind: String, onClick: () -> Unit) {
    if (T.old) Box(Modifier.press(onClick).padding(horizontal = 12.dp, vertical = 8.dp)) { Ic(kind, T.txt, Modifier.size(22.dp)) }
    else Box(Modifier.padding(horizontal = 4.dp).size(44.dp).press(onClick).clip(CircleShape).background(T.other), contentAlignment = Alignment.Center) { Ic(kind, T.txt, Modifier.size(22.dp)) }
}

@Composable
fun ChatWallpaper() {
    val doodle = T.prim.copy(alpha = if (T.dark) 0.10f else 0.11f)
    Canvas(Modifier.fillMaxSize().background(T.wall)) {
        val cell = 84.dp.toPx()
        val w = 1.8.dp.toPx()
        val cols = (size.width / cell).toInt() + 2
        val rows = (size.height / cell).toInt() + 2
        for (iy in 0 until rows) for (ix in 0 until cols) {
            val cx = ix * cell + (if (iy % 2 == 0) 0f else cell / 2f) + cell * 0.25f
            val cy = iy * cell + cell * 0.3f
            val kind = (ix * 7 + iy * 13 + ix * iy) % 8
            val rot = ((ix * 37 + iy * 61) % 60 - 30).toFloat()
            rotate(rot, Offset(cx, cy)) { drawDoodle(kind, Offset(cx, cy), cell * 0.17f, doodle, w) }
        }
    }
}

fun DrawScope.drawDoodle(kind: Int, c: Offset, r: Float, color: Color, w: Float) {
    val st = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val p = Path()
    when (kind) {
        0 -> drawCircle(color, r, c, style = st)
        1 -> {
            for (i in 0 until 10) {
                val a = -PI / 2 + i * PI / 5
                val rr = if (i % 2 == 0) r else r * 0.45f
                val x = c.x + (cos(a) * rr).toFloat(); val y = c.y + (sin(a) * rr).toFloat()
                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
            }
            p.close(); drawPath(p, color, style = st)
        }
        2 -> {
            drawRoundRect(color, Offset(c.x - r, c.y - r * 0.8f), Size(2 * r, 1.5f * r), CornerRadius(r * 0.5f), style = st)
            p.moveTo(c.x - r * 0.4f, c.y + r * 0.7f); p.lineTo(c.x - r * 0.7f, c.y + r * 1.2f); p.lineTo(c.x, c.y + r * 0.7f)
            drawPath(p, color, style = st)
        }
        3 -> {
            p.moveTo(c.x, c.y + r * 0.9f)
            p.cubicTo(c.x - r * 1.6f, c.y - r * 0.1f, c.x - r * 0.7f, c.y - r * 1.1f, c.x, c.y - r * 0.3f)
            p.cubicTo(c.x + r * 0.7f, c.y - r * 1.1f, c.x + r * 1.6f, c.y - r * 0.1f, c.x, c.y + r * 0.9f)
            drawPath(p, color, style = st)
        }
        4 -> {
            p.moveTo(c.x - r, c.y)
            p.cubicTo(c.x - r * 0.6f, c.y - r * 0.8f, c.x - r * 0.2f, c.y - r * 0.8f, c.x, c.y)
            p.cubicTo(c.x + r * 0.2f, c.y + r * 0.8f, c.x + r * 0.6f, c.y + r * 0.8f, c.x + r, c.y)
            drawPath(p, color, style = st)
        }
        5 -> {
            drawLine(color, Offset(c.x - r * 0.8f, c.y), Offset(c.x + r * 0.8f, c.y), w, StrokeCap.Round)
            drawLine(color, Offset(c.x, c.y - r * 0.8f), Offset(c.x, c.y + r * 0.8f), w, StrokeCap.Round)
        }
        6 -> {
            p.moveTo(c.x, c.y - r); p.lineTo(c.x + r, c.y + r * 0.8f); p.lineTo(c.x - r, c.y + r * 0.8f); p.close()
            drawPath(p, color, style = st)
        }
        else -> {
            p.moveTo(c.x + r * 0.2f, c.y - r); p.lineTo(c.x - r * 0.5f, c.y + r * 0.1f); p.lineTo(c.x + r * 0.1f, c.y + r * 0.1f); p.lineTo(c.x - r * 0.2f, c.y + r)
            drawPath(p, color, style = st)
        }
    }
}

object PC { val map = HashMap<String, ImageBitmap>() }

@Composable
fun PhotoRow(m: Msg, peer: String) {
    val ctx = LocalContext.current
    var bmp by remember(m.ph) { mutableStateOf(PC.map[m.ph]) }
    var open by remember(m.ph) { mutableStateOf(false) }
    LaunchedEffect(m.ph) {
        if (bmp == null) {
            try {
                val f = File(ctx.cacheDir, m.ph + ".jpg")
                val b = withContext(Dispatchers.IO) {
                    if (!f.exists()) f.writeBytes(Net.voice(peer, m.ph))
                    val d = BitmapFactory.decodeFile(f.absolutePath)
                    if (d == null) f.delete()
                    d
                }
                if (b != null) { val ib = b.asImageBitmap(); PC.map[m.ph] = ib; bmp = ib }
            } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e }
        }
    }
    val ratio = if (m.pw > 0 && m.pt > 0) (m.pw.toFloat() / m.pt).coerceIn(0.6f, 1.8f) else 1f
    Box(Modifier.width(240.dp).aspectRatio(ratio).clip(RoundedCornerShape(16.dp)).background(T.tile).press { if (bmp != null) open = true }, contentAlignment = Alignment.Center) {
        val b = bmp
        if (b != null) Image(bitmap = b, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Ic("image", T.muted, Modifier.size(36.dp))
    }
    if (open) bmp?.let { b -> PhotoViewer(b) { open = false } }
}

@Composable
fun PhotoViewer(b: ImageBitmap, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var scale by remember { mutableStateOf(1f) }
        var off by remember { mutableStateOf(Offset.Zero) }
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f))
            .pointerInput(Unit) { detectTapGestures(onTap = { onClose() }) }
            .pointerInput(Unit) { detectTransformGestures { _, pan, zoom, _ -> scale = (scale * zoom).coerceIn(1f, 5f); off = if (scale > 1f) off + pan else Offset.Zero } },
            contentAlignment = Alignment.Center) {
            Image(bitmap = b, contentDescription = null, contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = scale; scaleY = scale; translationX = off.x; translationY = off.y })
        }
    }
}
