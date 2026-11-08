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

val INK = Color(0xFF444444)
val TILE = Color(0xFF857A78)
val OR = Color(0xFFFF7A1A)
val YEL = Color(0xFFFFB000)
val FIRE = Brush.linearGradient(listOf(Color(0xFFE8321F), Color(0xFFFF7A1A), Color(0xFFFFC928)))
val TXT = Color(0xFF2B140C)

data class Msg(val k: String, val mine: Boolean, val t: String, val ts: Long)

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
        if (code >= 400) throw Exception("HTTP $code")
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

    fun register(n: String) {
        val r = JSONObject(req("POST", "https://identitytoolkit.googleapis.com/v1/accounts:signUp?key=$key", "{\"returnSecureToken\":true}"))
        tok = r.getString("idToken")
        exp = System.currentTimeMillis() + (r.getString("expiresIn").toLong() - 120) * 1000
        uid = r.getString("localId"); refresh = r.getString("refreshToken")
        try { api("PUT", "names/" + enc(n), JSONObject.quote(uid)) } catch (e: Exception) { uid = ""; throw Exception("taken") }
        api("PUT", "users/$uid/name", JSONObject.quote(n))
        nick = n
    }

    fun contacts(): Map<String, String> {
        val r = api("GET", "users/$uid/contacts")
        if (r.trim() == "null") return emptyMap()
        val o = JSONObject(r)
        return o.keys().asSequence().associateWith { o.getJSONObject(it).getString("name") }
    }

    fun addContact(n: String): String? {
        val r = api("GET", "names/" + enc(n)).trim()
        if (r == "null") return "Такого ника нет"
        val u = r.trim('"')
        if (u == uid) return "Это ваш ник"
        api("PUT", "users/$uid/contacts/$u", JSONObject().put("name", n).toString())
        api("PUT", "users/$u/contacts/$uid", JSONObject().put("name", nick).toString())
        return null
    }

    private fun cid(peer: String) = listOf(uid, peer).sorted().joinToString("_")

    fun chat(peer: String): List<Msg> {
        val r = api("GET", "chats/${cid(peer)}/m", null, "&orderBy=" + enc("\"\$key\"") + "&limitToLast=100")
        if (r.trim() == "null") return emptyList()
        val o = JSONObject(r)
        return o.keys().asSequence().sorted().map {
            val x = o.getJSONObject(it)
            Msg(it, x.optString("f") == uid, x.optString("t"), x.optLong("ts"))
        }.toList()
    }

    fun send(peer: String, t: String) {
        api("POST", "chats/${cid(peer)}/m", JSONObject().put("f", uid).put("t", t).put("ts", System.currentTimeMillis()).toString())
    }
}

fun clean(s: String) = s.lowercase().filter { it in 'a'..'z' || it in 'а'..'я' || it == 'ё' || it in '0'..'9' || it == '_' }.take(20)

class FireWallActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.statusBarColor = android.graphics.Color.WHITE
        window.navigationBarColor = android.graphics.Color.WHITE
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }
        val cfg = try { assets.open("firebase-config.js").bufferedReader().readText() } catch (e: Exception) { "" }
        Net.key = Regex("apiKey:\\s*\"([^\"]+)\"").find(cfg)?.groupValues?.get(1) ?: ""
        Net.db = (Regex("databaseURL:\\s*\"([^\"]+)\"").find(cfg)?.groupValues?.get(1) ?: "").trimEnd('/')
        val sp = getSharedPreferences("fw", 0)
        Net.uid = sp.getString("uid", "") ?: ""
        Net.refresh = sp.getString("refresh", "") ?: ""
        Net.nick = sp.getString("nick", "") ?: ""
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
fun Ava(m: Modifier) {
    Canvas(m.aspectRatio(1f)) {
        val s = size.width / 100f
        drawCircle(Color(0xFFC4C4C4), 45 * s, center)
        drawCircle(Color(0xFF5A5A5A), 45 * s, center, style = Stroke(9 * s))
        drawCircle(Color.Black, 8 * s, Offset(50 * s, 38 * s))
        val p = Path().apply {
            moveTo(35 * s, 76 * s)
            cubicTo(35 * s, 60 * s, 40 * s, 50 * s, 50 * s, 50 * s)
            cubicTo(60 * s, 50 * s, 65 * s, 60 * s, 65 * s, 76 * s)
            close()
        }
        drawPath(p, Color.Black)
    }
}

@Composable
fun Field(v: String, onV: (String) -> Unit, hint: String, mod: Modifier = Modifier, onGo: () -> Unit = {}) {
    Box(mod.clip(RoundedCornerShape(22.dp)).border(4.dp, INK, RoundedCornerShape(22.dp)).padding(horizontal = 16.dp, vertical = 12.dp)) {
        if (v.isEmpty()) Text(hint, color = Color.Gray, fontSize = 16.sp)
        BasicTextField(v, onV, singleLine = true, textStyle = TextStyle(fontSize = 16.sp, color = TXT),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onGo() }), modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun GradBtn(t: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().press(onClick).clip(RoundedCornerShape(22.dp)).background(FIRE).border(4.dp, INK, RoundedCornerShape(22.dp)).padding(vertical = 13.dp),
        contentAlignment = Alignment.Center) { Text(t, fontWeight = FontWeight.ExtraBold, color = TXT) }
}

@Composable
fun Head(t: String, onBack: () -> Unit, ava: Boolean = false) {
    Column {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", fontSize = 38.sp, modifier = Modifier.press(onBack).padding(horizontal = 12.dp))
            if (ava) { Ava(Modifier.width(40.dp)); Spacer(Modifier.width(10.dp)) }
            Text(t, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = TXT)
        }
        Box(Modifier.fillMaxWidth().height(4.dp).background(INK))
    }
}

@Composable
fun App(sp: SharedPreferences) {
    var logged by remember { mutableStateOf(Net.uid.isNotEmpty()) }
    if (!logged) Login {
        sp.edit().putString("uid", Net.uid).putString("refresh", Net.refresh).putString("nick", Net.nick).apply()
        logged = true
    } else Main(sp)
}

@Composable
fun Login(onDone: () -> Unit) {
    var n by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val sc = rememberCoroutineScope()
    fun go() {
        val nick = clean(n)
        if (busy) return
        if (nick.length < 3) { msg = "Минимум 3 символа: буквы, цифры, _"; return }
        if (Net.key.isEmpty() || Net.db.isEmpty() || Net.key.contains("ВСТАВЬТЕ")) { msg = "Заполните firebase-config.js"; return }
        busy = true; msg = "Создаём профиль…"
        sc.launch {
            try { withContext(Dispatchers.IO) { Net.register(nick) }; onDone() }
            catch (e: Exception) { msg = if (e.message == "taken") "Этот ник занят, выберите другой" else "Не удалось подключиться" }
            busy = false
        }
    }
    Column(Modifier.fillMaxSize().background(Color.White).padding(28.dp), verticalArrangement = Arrangement.Center) {
        Text("FireWall", color = OR, fontSize = 52.sp, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Text("Придумайте ник. По нему друзья найдут вас.", color = TXT)
        Spacer(Modifier.height(14.dp))
        Field(n, { n = it }, "ник (3–20 символов)", Modifier.fillMaxWidth(), ::go)
        Spacer(Modifier.height(14.dp))
        GradBtn("Создать профиль") { go() }
        Spacer(Modifier.height(10.dp))
        Text(msg, color = Color(0xFF7A625A))
    }
}

@Composable
fun Main(sp: SharedPreferences) {
    var contacts by remember { mutableStateOf(mapOf<String, String>()) }
    var chat by remember { mutableStateOf<String?>(null) }
    var shownChat by remember { mutableStateOf("") }
    var sheet by remember { mutableStateOf<String?>(null) }
    var shownSheet by remember { mutableStateOf("") }
    val sc = rememberCoroutineScope()
    fun refresh() { sc.launch { try { contacts = withContext(Dispatchers.IO) { Net.contacts() } } catch (e: Exception) {} } }
    LaunchedEffect(Unit) { while (true) { refresh(); delay(5000) } }
    BackHandler(chat != null || sheet != null) { if (chat != null) chat = null else sheet = null }
    val block = Modifier.fillMaxSize().background(Color.White).pointerInput(Unit) { detectTapGestures { } }
    Box(Modifier.fillMaxSize().background(Color.White)) {
        Home(contacts, { shownChat = it; chat = it }, { shownSheet = it; sheet = it })
        AnimatedVisibility(sheet != null, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
            Column(block) { Sheet(shownSheet, sp, { sheet = null }, { refresh(); sheet = null }) }
        }
        AnimatedVisibility(chat != null, enter = slideInHorizontally { it } + fadeIn(), exit = slideOutHorizontally { it } + fadeOut()) {
            Column(block.imePadding()) { Chat(shownChat, contacts[shownChat] ?: "", { chat = null }) }
        }
    }
}

@Composable
fun Home(contacts: Map<String, String>, openChat: (String) -> Unit, openSheet: (String) -> Unit) {
    val ids = contacts.keys.sortedBy { contacts[it] ?: "" }
    val pages = maxOf(1, (ids.size + 19) / 20)
    val ps = rememberPagerState(pageCount = { pages })
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.padding(top = 26.dp)) {
            Box(Modifier.padding(horizontal = 18.dp).clip(RoundedCornerShape(36.dp)).background(INK).padding(5.dp)) {
                Box(Modifier.clip(RoundedCornerShape(31.dp))) {
                    HorizontalPager(ps) { p ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (r in 0 until 5) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (c in 0 until 4) {
                                    val id = ids.getOrNull(p * 20 + r * 4 + c)
                                    Box(Modifier.weight(1f).aspectRatio(1.1f).background(TILE).then(if (id != null) Modifier.press { openChat(id) } else Modifier),
                                        contentAlignment = Alignment.Center) {
                                        if (id != null) {
                                            Ava(Modifier.fillMaxWidth(0.6f).padding(bottom = 9.dp))
                                            Text(contacts[id] ?: "", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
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
            Row(Modifier.align(Alignment.CenterHorizontally).padding(top = 16.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF777777))
                .border(4.dp, INK, RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                for (i in 0 until pages) {
                    val w by animateDpAsState(if (ps.currentPage == i) 22.dp else 8.dp, label = "dot")
                    Box(Modifier.width(w).height(8.dp).clip(CircleShape).background(if (ps.currentPage == i) Color.Black else INK))
                }
            }
            Box(Modifier.padding(start = 24.dp, top = 26.dp).size(66.dp).press { openSheet("add") }.clip(RoundedCornerShape(16.dp))
                .background(YEL).border(6.dp, INK, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(34.dp)) {
                    val s = size.width
                    drawLine(Color(0xFF6A1BFF), Offset(s / 2, 0f), Offset(s / 2, s), 7f * 2.6f, StrokeCap.Round)
                    drawLine(Color(0xFF6A1BFF), Offset(0f, s / 2), Offset(s, s / 2), 7f * 2.6f, StrokeCap.Round)
                }
            }
        }
        Row(Modifier.align(Alignment.BottomStart).clip(RoundedCornerShape(topEnd = 30.dp, bottomStart = 30.dp)).background(Color.Black),
            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(104.dp).background(Color(0xFF2B2B2B)).press { openSheet("me") }, contentAlignment = Alignment.Center) {
                Ava(Modifier.width(70.dp))
                Text("YOU", color = OR, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp))
            }
            Box(Modifier.size(104.dp).background(Color(0xFF2B2B2B)).press { openSheet("cog") }, contentAlignment = Alignment.Center) {
                Text("⚙", fontSize = 56.sp, color = Color(0xFF555555))
            }
        }
        Text("FireWall", color = OR, fontSize = 38.sp, fontFamily = FontFamily.Cursive, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 26.dp))
    }
}

@Composable
fun Sheet(kind: String, sp: SharedPreferences, onClose: () -> Unit, onAdded: () -> Unit) {
    val ctx = LocalContext.current
    when (kind) {
        "add" -> {
            var n by remember { mutableStateOf("") }
            var msg by remember { mutableStateOf("") }
            val sc = rememberCoroutineScope()
            fun add() {
                val nn = clean(n); if (nn.isEmpty()) return
                msg = "Ищем…"
                sc.launch {
                    try {
                        val r = withContext(Dispatchers.IO) { Net.addContact(nn) }
                        if (r == null) onAdded() else msg = r
                    } catch (e: Exception) { msg = "Не получилось. Проверьте интернет и правила базы" }
                }
            }
            Head("Добавить друга", onClose)
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Введите ник друга. Свой ник можно посмотреть в разделе «YOU».", color = TXT)
                Field(n, { n = it }, "ник", Modifier.fillMaxWidth(), ::add)
                GradBtn("Добавить") { add() }
                Text(msg, color = Color(0xFF7A625A))
            }
        }
        "me" -> {
            Head("Вы", onClose)
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Ava(Modifier.width(120.dp))
                Text(Net.nick, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TXT)
                Text("Назовите этот ник друзьям. Они добавят вас кнопкой «+», и вы сможете переписываться.", color = Color(0xFF7A625A), textAlign = TextAlign.Center)
            }
        }
        else -> {
            Head("Настройки", onClose)
            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("FireWall 2.0. Сообщения хранятся в вашей базе Firebase.", color = Color(0xFF7A625A))
                GradBtn("Выйти из профиля") {
                    sp.edit().clear().apply()
                    Net.uid = ""; Net.refresh = ""; Net.nick = ""
                    (ctx as Activity).recreate()
                }
                Text("После выхода вернуть этот ник на этом телефоне нельзя. Придётся создать новый.", color = Color(0xFF7A625A))
            }
        }
    }
}

@Composable
fun Bubble(m: Msg) {
    val a = remember { Animatable(0.8f) }
    LaunchedEffect(Unit) { a.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 400f)) }
    val time = remember(m.ts) { SimpleDateFormat("H:mm", Locale.getDefault()).format(Date(m.ts)) }
    Box(Modifier.fillMaxWidth().padding(vertical = 3.dp, horizontal = 14.dp),
        contentAlignment = if (m.mine) Alignment.CenterEnd else Alignment.CenterStart) {
        Column(Modifier.widthIn(max = 290.dp)
            .graphicsLayer { scaleX = a.value; scaleY = a.value; alpha = ((a.value - 0.8f) * 5f).coerceIn(0f, 1f) }
            .clip(RoundedCornerShape(16.dp))
            .background(if (m.mine) FIRE else SolidColor(Color(0xFFE9E3E1)))
            .padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(m.t, color = TXT, fontWeight = if (m.mine) FontWeight.Bold else FontWeight.Medium)
            Text(time, color = TXT.copy(alpha = 0.6f), fontSize = 10.sp, modifier = Modifier.align(Alignment.End))
        }
    }
}

@Composable
fun ColumnScope.Chat(peer: String, name: String, onBack: () -> Unit) {
    var msgs by remember(peer) { mutableStateOf(listOf<Msg>()) }
    var txt by remember(peer) { mutableStateOf("") }
    val sc = rememberCoroutineScope()
    val ls = rememberLazyListState()
    LaunchedEffect(peer) {
        while (true) {
            try {
                val m = withContext(Dispatchers.IO) { Net.chat(peer) }
                if (m != msgs) {
                    val grew = m.size > msgs.size
                    msgs = m
                    if (grew && m.isNotEmpty()) ls.animateScrollToItem(m.size - 1)
                }
            } catch (e: Exception) {}
            delay(1500)
        }
    }
    fun send() {
        val t = txt.trim(); if (t.isEmpty()) return
        txt = ""
        val now = System.currentTimeMillis()
        msgs = msgs + Msg("local$now", true, t, now)
        sc.launch {
            try { withContext(Dispatchers.IO) { Net.send(peer, t) }; ls.animateScrollToItem(maxOf(0, msgs.size - 1)) } catch (e: Exception) {}
        }
    }
    Head(name, onBack, true)
    LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = ls, contentPadding = PaddingValues(vertical = 10.dp)) {
        items(msgs, key = { it.k }) { Bubble(it) }
    }
    Box(Modifier.fillMaxWidth().height(4.dp).background(INK))
    Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Field(txt, { txt = it }, "Сообщение", Modifier.weight(1f), ::send)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.size(48.dp).press { send() }.clip(CircleShape).background(FIRE), contentAlignment = Alignment.Center) {
            Text("➤", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TXT)
        }
    }
}
