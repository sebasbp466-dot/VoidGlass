package com.voidglass.app

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Calendar

data class Lang(val code: String, val name: String, val hello: String, val cont: String)

val LANGS = listOf(
    Lang("es", "Español", "Hola", "Continuar"),
    Lang("en", "English", "Hello", "Continue"),
    Lang("pt", "Português", "Olá", "Continuar"),
    Lang("fr", "Français", "Bonjour", "Continuer"),
    Lang("de", "Deutsch", "Hallo", "Weiter"),
    Lang("it", "Italiano", "Ciao", "Continua"),
    Lang("ja", "日本語", "こんにちは", "続ける"),
    Lang("ko", "한국어", "안녕하세요", "계속"),
    Lang("zh", "中文", "你好", "继续"),
    Lang("ru", "Русский", "Привет", "Продолжить"),
    Lang("ar", "العربية", "مرحبا", "متابعة"),
    Lang("hi", "हिन्दी", "नमस्ते", "जारी रखें"),
    Lang("tr", "Türkçe", "Merhaba", "Devam"),
    Lang("nl", "Nederlands", "Hallo", "Doorgaan"),
    Lang("pl", "Polski", "Cześć", "Dalej"),
)

const val K_TOGGLE = 0
const val K_SLIDER = 1
const val K_CHOICE = 2
const val K_TEXT = 3

data class Cat(val id: String, val es: String, val en: String, val dEs: String, val dEn: String, val soon: Boolean = false)

data class Sec(
    val id: String, val cat: String, val es: String, val en: String,
    val dEs: String, val dEn: String, val master: String? = null
)

data class Opt(
    val id: String, val sec: String, val kind: Int, val es: String, val en: String,
    val dEs: String = "", val dEn: String = "",
    val min: Float = 0f, val max: Float = 100f, val def: Float = 0f,
    val choices: List<Pair<String, String>> = emptyList()
)

val CATS = listOf(
    Cat("glass", "Cristal del sistema", "System glass", "GlassLayer · liquid glass en todo Android", "GlassLayer · liquid glass across Android"),
    Cat("clock", "Reloj de bloqueo", "Lock screen clock", "XMorph Clock · relojes animados", "XMorph Clock · animated clocks"),
    Cat("status", "Barra de estado", "Status bar", "Reloj, batería y más", "Clock, battery and more", true),
    Cat("icons", "Iconos", "Icons", "Formas y paquetes", "Shapes and packs", true),
    Cat("fonts", "Fuentes", "Fonts", "Tipografía del sistema", "System typography", true),
    Cat("anim", "Animaciones", "Animations", "Velocidad y transiciones", "Speed and transitions", true),
)

private class B {
    val secs = mutableListOf<Sec>()
    val opts = mutableListOf<Opt>()
    fun sec(id: String, cat: String, es: String, en: String, dEs: String, dEn: String, master: String? = null) {
        secs += Sec(id, cat, es, en, dEs, dEn, master)
    }
    fun tg(id: String, s: String, es: String, en: String, on: Boolean = false, dEs: String = "", dEn: String = "") {
        opts += Opt(id, s, K_TOGGLE, es, en, dEs, dEn, def = if (on) 1f else 0f)
    }
    fun sl(id: String, s: String, es: String, en: String, min: Float, max: Float, def: Float, dEs: String = "", dEn: String = "") {
        opts += Opt(id, s, K_SLIDER, es, en, dEs, dEn, min, max, def)
    }
    fun ch(id: String, s: String, es: String, en: String, def: Int, vararg c: String) {
        opts += Opt(id, s, K_CHOICE, es, en, def = def.toFloat(), choices = c.map { val p = it.split("|"); p[0] to p.getOrElse(1) { p[0] } })
    }
    fun tx(id: String, s: String, es: String, en: String) {
        opts += Opt(id, s, K_TEXT, es, en)
    }
    fun surface(k: String, es: String, en: String, dEs: String, dEn: String) {
        sec("gl.$k", "glass", es, en, dEs, dEn, "gl.$k.on")
        tg("gl.$k.on", "gl.$k", es, en)
        sl("gl.$k.tint", "gl.$k", "Tinte", "Tint", 0f, 100f, 40f)
        sl("gl.$k.blur", "gl.$k", "Desenfoque", "Blur", 0f, 100f, 50f)
        sl("gl.$k.refr", "gl.$k", "Refracción", "Refraction", 0f, 100f, 60f)
        sl("gl.$k.refl", "gl.$k", "Reflejo", "Reflection", 0f, 100f, 40f)
        sl("gl.$k.rim", "gl.$k", "Borde de luz", "Rim light", 0f, 100f, 50f)
        sl("gl.$k.shadow", "gl.$k", "Sombra", "Shadow", 0f, 100f, 30f)
    }
}

private val built: Pair<List<Sec>, List<Opt>> = B().apply {
    // ---- GlassLayer ----
    sec("gl.main", "glass", "General", "General", "Activa o desactiva todo el efecto", "Turn the whole effect on or off", "gl.enabled")
    tg("gl.enabled", "gl.main", "Cristal del sistema", "System glass")
    ch("gl.style", "gl.main", "Estilo", "Style", 0, "Estándar|Standard", "Claro|Clear", "Escarchado|Frosted", "Oscuro|Dark")
    surface("qs", "Ajustes rápidos", "Quick settings", "Fondo, mosaicos, botones, brillo y reproductor", "Background, tiles, buttons, brightness and player")
    surface("notif", "Notificaciones", "Notifications", "Notificaciones, emergentes, chips y avisos", "Notifications, heads-up, chips and toasts")
    surface("lock", "Pantalla de bloqueo", "Lock screen", "Notificaciones, accesos y teclado PIN", "Notifications, shortcuts and PIN pad")
    surface("vol", "Volumen", "Volume", "Diálogo y panel ampliado", "Dialog and expanded panel")
    surface("dlg", "Diálogos y menús", "Dialogs and menus", "Diálogos, menú de apagado y animaciones", "Dialogs, power menu and animations")
    surface("ctl", "Controles", "Controls", "Botones, interruptores y sliders", "Buttons, switches and sliders")
    surface("sys", "Apps del sistema", "System apps", "Tarjetas de Ajustes y diálogos del instalador", "Settings cards and installer dialogs")
    sec("gl.perf", "glass", "Rendimiento", "Performance", "Cuida la batería y la fluidez", "Protects battery and smoothness")
    sl("gl.fps", "gl.perf", "Fotogramas del cristal", "Glass frame rate", 15f, 120f, 60f, "Bájalo en teléfonos modestos como el Redmi 9", "Lower it on modest phones")
    tg("gl.save", "gl.perf", "Reducir con ahorro de batería", "Reduce in battery saver", on = true)

    // ---- XMorph Clock ----
    sec("xm.main", "clock", "Reloj", "Clock", "Estilo y animación del reloj", "Clock style and animation", "xm.enabled")
    tg("xm.enabled", "xm.main", "Reloj animado", "Animated clock")
    ch("xm.face", "xm.main", "Estilo", "Style", 0, "Expresivo|Expressive", "Artístico|Artistic", "Divertido|Playful", "Analógico|Analog", "Elegante|Elegant", "Clásico|Classic", "Gráfico|Graphic", "Digital|Digital")
    ch("xm.anim", "xm.main", "Animación de dígitos", "Digit animation", 0, "Rodar|Roll", "Voltear|Flip", "Desvanecer|Fade", "Deslizar|Slide")
    tg("xm.morph", "xm.main", "Transformar entre grande y pequeño", "Morph between large and small", on = true)
    sl("xm.size", "xm.main", "Tamaño", "Size", 50f, 150f, 100f)
    sec("xm.style", "clock", "Color y efectos", "Color and effects", "Colores, cristal, bordes y sombras", "Colors, glass, borders and shadows")
    ch("xm.color", "xm.style", "Color", "Color", 0, "Del fondo|Wallpaper", "Material You|Material You", "Personalizado|Custom")
    sl("xm.hue", "xm.style", "Tono", "Hue", 0f, 360f, 200f)
    tg("xm.glass", "xm.style", "Efecto cristal", "Glass effect", on = true)
    tg("xm.blend", "xm.style", "Mezcla", "Blend")
    tg("xm.outline", "xm.style", "Contorno", "Outline")
    sl("xm.border", "xm.style", "Borde", "Border", 0f, 10f, 0f)
    sl("xm.shadow", "xm.style", "Sombra", "Shadow", 0f, 100f, 30f)
    sl("xm.corner", "xm.style", "Esquinas", "Corners", 0f, 100f, 50f)
    sec("xm.font", "clock", "Tipografía", "Typography", "Fuente, grosor, ancho y alto", "Font, weight, width and height")
    ch("xm.fontf", "xm.font", "Fuente", "Font", 0, "Roboto Flex|Roboto Flex", "Google Sans Flex|Google Sans Flex", "Sistema|System", "Serif|Serif", "Mono|Mono")
    sl("xm.weight", "xm.font", "Grosor", "Weight", 100f, 900f, 400f)
    sl("xm.width", "xm.font", "Ancho", "Width", 75f, 125f, 100f)
    sl("xm.height", "xm.font", "Alto", "Height", 50f, 150f, 100f)
    sec("xm.weather", "clock", "Clima", "Weather", "Condiciones, pronóstico y proveedor", "Conditions, forecast and provider", "xm.w")
    tg("xm.w", "xm.weather", "Mostrar clima", "Show weather", on = true)
    ch("xm.w_prov", "xm.weather", "Proveedor", "Provider", 0, "Open-Meteo|Open-Meteo", "MET Norway|MET Norway", "OpenWeatherMap|OpenWeatherMap")
    ch("xm.w_loc", "xm.weather", "Ubicación", "Location", 0, "Actual|Current", "Ciudad|City")
    tx("xm.w_city", "xm.weather", "Ciudad", "City")
    ch("xm.w_units", "xm.weather", "Unidades", "Units", 0, "°C|°C", "°F|°F")
    tg("xm.w_hilo", "xm.weather", "Máxima y mínima", "High and low", on = true)
    tg("xm.w_hum", "xm.weather", "Humedad", "Humidity")
    tg("xm.w_hour", "xm.weather", "Pronóstico por horas", "Hourly forecast")
    tg("xm.w_sun", "xm.weather", "Amanecer y atardecer", "Sunrise and sunset")
    tg("xm.w_uv", "xm.weather", "Índice UV", "UV index")
    sec("xm.widgets", "clock", "Widgets", "Widgets", "Información útil bajo el reloj", "Useful info under the clock")
    tg("xm.wd_bat", "xm.widgets", "Batería", "Battery", on = true)
    tg("xm.wd_charge", "xm.widgets", "Tiempo de carga", "Charging time")
    tg("xm.wd_steps", "xm.widgets", "Pasos", "Steps")
    tg("xm.wd_data", "xm.widgets", "Uso de datos", "Data usage")
    tg("xm.wd_alarm", "xm.widgets", "Próxima alarma", "Next alarm", on = true)
    tg("xm.wd_cal", "xm.widgets", "Eventos del calendario", "Calendar events")
    tg("xm.wd_notif", "xm.widgets", "Número de notificaciones", "Notification count")
    tg("xm.wd_hide", "xm.widgets", "Ocultar si no hay nada que mostrar", "Hide when there's nothing to show", on = true)
    sec("xm.toggles", "clock", "Accesos rápidos", "Quick toggles", "Controles directos en la pantalla de bloqueo", "Direct controls on the lock screen")
    tg("xm.q_wifi", "xm.toggles", "Wi-Fi", "Wi-Fi")
    tg("xm.q_bt", "xm.toggles", "Bluetooth", "Bluetooth")
    tg("xm.q_flash", "xm.toggles", "Linterna", "Flashlight")
    tg("xm.q_hotspot", "xm.toggles", "Punto de acceso", "Hotspot")
    tg("xm.q_data", "xm.toggles", "Datos móviles", "Mobile data")
    tg("xm.q_sound", "xm.toggles", "Sonido", "Sound")
    tg("xm.q_dnd", "xm.toggles", "No molestar", "Do Not Disturb")
    sec("xm.media", "clock", "Multimedia", "Media", "Canción, artista y portada", "Song, artist and album art", "xm.m")
    tg("xm.m", "xm.media", "Mostrar reproductor", "Show player", on = true)
    tg("xm.m_art", "xm.media", "Portada", "Album art", on = true)
    tg("xm.m_swipe", "xm.media", "Deslizar para cambiar de canción", "Swipe to skip tracks", on = true)
    sec("xm.items", "clock", "Elementos propios", "Your own elements", "Texto, fecha, anillos y barras", "Text, date, rings and bars")
    tx("xm.text", "xm.items", "Texto propio", "Your text")
    tg("xm.date", "xm.items", "Fecha", "Date", on = true)
    tg("xm.rings", "xm.items", "Anillos", "Rings")
    tg("xm.bars", "xm.items", "Barras", "Bars")
    sec("xm.aod", "clock", "Pantalla siempre activa", "Always-on display", "Cómo se ve el reloj en reposo", "How the clock looks at rest")
    ch("xm.aod_look", "xm.aod", "Aspecto", "Look", 0, "Fino|Thin", "Contorno|Outline", "Atenuado|Dimmed", "Monocromo|Mono", "Oculto|Hidden")
    tg("xm.aod_burn", "xm.aod", "Protección contra quemado", "Burn-in protection", on = true)
    sl("xm.aod_dim", "xm.aod", "Brillo", "Brightness", 10f, 100f, 60f)
    sec("xm.depth", "clock", "Efecto de profundidad", "Depth effect", "El sujeto del fondo pasa delante del reloj", "The wallpaper subject sits in front of the clock", "xm.d")
    tg("xm.d", "xm.depth", "Efecto de profundidad", "Depth effect")
    sl("xm.d_op", "xm.depth", "Opacidad del sujeto", "Subject opacity", 0f, 100f, 100f, "Requiere Google Play services", "Needs Google Play services")
}.let { it.secs.toList() to it.opts.toList() }

val SECS: List<Sec> = built.first
val OPTS: List<Opt> = built.second
val OPT_BY_ID: Map<String, Opt> = OPTS.associateBy { it.id }
val SEC_BY_ID: Map<String, Sec> = SECS.associateBy { it.id }

typealias G = (Dp) -> Modifier

data class Dlg(val msg: String, val action: (() -> Unit)? = null, val actionLabel: String = "")

class AppState(val prefs: SharedPreferences) {
    var langIdx by mutableStateOf(prefs.getInt("lang", 0))
    var theme by mutableStateOf(prefs.getInt("theme", 0))
    var blur by mutableStateOf(prefs.getFloat("blur", 4f))
    var lens by mutableStateOf(prefs.getFloat("lens", 16f))
    var tint by mutableStateOf(prefs.getFloat("tint", 0.5f))
    var haptics by mutableStateOf(prefs.getBoolean("haptics", true))
    var animBg by mutableStateOf(prefs.getBoolean("animBg", true))
    var bgMode by mutableStateOf(prefs.getInt("bgMode", 0))
    var onboarded by mutableStateOf(prefs.getBoolean("onboarded", false))
    var root by mutableStateOf<Boolean?>(null)
    var lsposed by mutableStateOf<Boolean?>(null)
    var glassPkg by mutableStateOf<String?>(null)
    var xmorphPkg by mutableStateOf<String?>(null)
    var dialog by mutableStateOf<Dlg?>(null)
    var showLangs by mutableStateOf(false)
    val vals = mutableStateMapOf<String, Float>().also { m ->
        OPTS.forEach { m[it.id] = prefs.getFloat("o_" + it.id, it.def) }
    }
    val strs = mutableStateMapOf<String, String>().also { m ->
        OPTS.filter { it.kind == K_TEXT }.forEach { m[it.id] = prefs.getString("s_" + it.id, "") ?: "" }
    }
    val profiles = mutableStateListOf<String>().also { l ->
        (prefs.getString("profiles", "") ?: "").split("|").filter { it.isNotEmpty() }.forEach { l.add(it) }
    }
    val lang: Lang get() = LANGS[langIdx]
    fun tr(es: String, en: String) = if (lang.code == "es") es else en
    fun on(id: String) = (vals[id] ?: 0f) >= 0.5f
    fun v(id: String) = vals[id] ?: OPT_BY_ID[id]?.def ?: 0f
    fun setVal(id: String, x: Float) {
        vals[id] = x
        prefs.edit().putFloat("o_$id", x).apply()
    }
    fun setStr(id: String, s: String) {
        strs[id] = s
        prefs.edit().putString("s_$id", s).apply()
    }
    fun save() {
        prefs.edit()
            .putInt("lang", langIdx).putInt("theme", theme)
            .putFloat("blur", blur).putFloat("lens", lens).putFloat("tint", tint)
            .putBoolean("haptics", haptics).putBoolean("animBg", animBg)
            .putInt("bgMode", bgMode).putBoolean("onboarded", onboarded)
            .apply()
    }
    fun serialize(): String = buildString {
        appendLine("VOIDGLASS1")
        vals.forEach { (k, x) -> appendLine("$k=$x") }
        strs.forEach { (k, s) -> appendLine("s:$k=" + s.replace("\n", " ")) }
    }
    fun restore(text: String): Boolean {
        val lines = text.lines()
        if (lines.firstOrNull()?.trim() != "VOIDGLASS1") return false
        lines.drop(1).forEach { l ->
            val i = l.indexOf('=')
            if (i > 0) {
                val k = l.substring(0, i)
                val s = l.substring(i + 1)
                if (k.startsWith("s:")) {
                    val id = k.removePrefix("s:")
                    if (OPT_BY_ID.containsKey(id)) setStr(id, s)
                } else if (OPT_BY_ID.containsKey(k)) {
                    s.toFloatOrNull()?.let { setVal(k, it) }
                }
            }
        }
        return true
    }
    fun saveProfile() {
        val base = tr("Perfil", "Profile")
        var n = profiles.size + 1
        while (profiles.contains("$base $n")) n++
        val name = "$base $n"
        profiles.add(name)
        prefs.edit().putString("prof_$name", serialize()).putString("profiles", profiles.joinToString("|")).apply()
    }
    fun applyProfile(name: String): Boolean = restore(prefs.getString("prof_$name", "") ?: "")
    fun deleteProfile(name: String) {
        profiles.remove(name)
        prefs.edit().remove("prof_$name").putString("profiles", profiles.joinToString("|")).apply()
    }
    fun resetAll() {
        OPTS.forEach {
            setVal(it.id, it.def)
            if (it.kind == K_TEXT) setStr(it.id, "")
        }
    }
}

fun AppState.greeting(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        h < 6 -> tr("Buenas noches", "Good night")
        h < 12 -> tr("Buenos días", "Good morning")
        h < 19 -> tr("Buenas tardes", "Good afternoon")
        else -> tr("Buenas noches", "Good evening")
    }
}

val LocalApp = staticCompositionLocalOf<AppState> { error("no app") }
val LocalDark = staticCompositionLocalOf { true }
val LocalGlass = staticCompositionLocalOf<G> { { _ -> Modifier } }

fun tintFor(dark: Boolean, tint: Float): Color =
    if (dark) Color.White.copy(alpha = 0.05f + 0.16f * tint)
    else Color.White.copy(alpha = 0.22f + 0.5f * tint)

suspend fun checkRoot(): Boolean = withContext(Dispatchers.IO) {
    try { Runtime.getRuntime().exec(arrayOf("su", "-c", "id")).waitFor() == 0 } catch (e: Exception) { false }
}

suspend fun checkLsposed(): Boolean = withContext(Dispatchers.IO) {
    try {
        val p = Runtime.getRuntime().exec(arrayOf("su", "-c", "ls /data/adb/modules"))
        val out = p.inputStream.bufferedReader().readText().lowercase()
        p.waitFor()
        out.contains("lsposed") || out.contains("vector") || out.contains("xposed")
    } catch (e: Exception) { false }
}

suspend fun runRoot(cmd: String): Boolean = withContext(Dispatchers.IO) {
    try { Runtime.getRuntime().exec(arrayOf("su", "-c", cmd)).waitFor() == 0 } catch (e: Exception) { false }
}

data class PermItem(val id: String, val es: String, val en: String, val dEs: String, val dEn: String, val ok: Boolean)

fun permItems(ctx: Context, root: Boolean?): List<PermItem> = listOf(
    PermItem("root", "Acceso root", "Root access",
        "Necesario para aplicar cambios al sistema", "Required to apply system changes", root == true),
    PermItem("notif", "Notificaciones", "Notifications",
        "Avisos de estado y errores", "Status and error alerts",
        Build.VERSION.SDK_INT < 33 ||
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED),
    PermItem("write", "Modificar ajustes del sistema", "Modify system settings",
        "Brillo, fuentes y animaciones", "Brightness, fonts and animations", Settings.System.canWrite(ctx)),
    PermItem("overlay", "Mostrar sobre otras apps", "Display over other apps",
        "Vistas previas y controles flotantes", "Previews and floating controls", Settings.canDrawOverlays(ctx)),
    PermItem("battery", "Batería sin restricciones", "Unrestricted battery",
        "Evita que el sistema cierre VoidGlass", "Keeps the system from closing VoidGlass",
        (ctx.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(ctx.packageName)),
    PermItem("files", "Acceso a todos los archivos", "All files access",
        "Guardar y cargar presets y fuentes", "Save and load presets and fonts", Environment.isExternalStorageManager()),
    PermItem("secure", "Ajustes seguros", "Secure settings",
        "Cambiar animaciones y opciones del sistema", "Change animations and system options",
        ctx.checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS") == PackageManager.PERMISSION_GRANTED),
)

fun openPerm(ctx: Context, id: String) {
    val uri = Uri.parse("package:" + ctx.packageName)
    val i = when (id) {
        "write" -> Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, uri)
        "overlay" -> Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, uri)
        "battery" -> Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, uri)
        "files" -> Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, uri)
        else -> Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri)
    }
    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try { ctx.startActivity(i) } catch (e: Exception) {
        try {
            ctx.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e2: Exception) { }
    }
}

@Composable
fun Tx(
    text: String, size: Int = 16, w: FontWeight = FontWeight.Light, a: Float = 1f, sp: Float = 0f,
    modifier: Modifier = Modifier, align: TextAlign? = null,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Text(
        text = text, modifier = modifier, color = color.copy(alpha = a), fontSize = size.sp,
        fontWeight = w, letterSpacing = sp.sp, textAlign = align
    )
}

@Composable
fun Modifier.bounceClick(onClick: () -> Unit): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.94f else 1f, spring(0.45f, 380f), label = "bounce")
    return this.graphicsLayer { scaleX = sc; scaleY = sc }
        .clickable(interactionSource = src, indication = null, onClick = onClick)
}

@Composable
fun Appear(i: Int = 0, content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(i * 60L); shown = true }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { it / 8 }
    ) { content() }
}

@Composable
fun BlackHole(modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val t = rememberInfiniteTransition(label = "bh")
    val ang by t.animateFloat(
        -30f, -10f, infiniteRepeatable(tween(5000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "a"
    )
    val pulse by t.animateFloat(
        0.95f, 1.08f, infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "p"
    )
    val glow = cs.primary
    val ring = cs.onSurface
    Canvas(modifier) {
        val c = center
        val r = size.minDimension * 0.2f
        drawCircle(
            Brush.radialGradient(listOf(glow.copy(alpha = 0.40f), Color.Transparent), c, r * 3f * pulse),
            r * 3f * pulse, c
        )
        rotate(ang, c) {
            drawOval(
                ring.copy(alpha = 0.85f), Offset(c.x - r * 1.6f, c.y - r * 0.42f),
                Size(r * 3.2f, r * 0.84f), style = Stroke(1.5.dp.toPx())
            )
        }
        drawCircle(Color.Black, r, c)
        drawCircle(ring.copy(alpha = 0.9f), r, c, style = Stroke(2.dp.toPx()))
        drawCircle(ring.copy(alpha = 0.18f), r * 1.3f, c, style = Stroke(1.dp.toPx()))
    }
}
