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

data class Cat(val id: String, val es: String, val en: String, val dEs: String, val dEn: String)

data class Opt(
    val id: String, val cat: String, val es: String, val en: String,
    val dEs: String, val dEn: String,
    val slider: Boolean = false, val min: Float = 0f, val max: Float = 1f, val def: Float = 0.5f,
    val conflicts: List<String> = emptyList(),
    val needsRoot: Boolean = true, val needsXposed: Boolean = false
)

data class Look(val id: String, val es: String, val en: String, val dEs: String, val dEn: String, val on: List<String>)

val CATS = listOf(
    Cat("sys", "Sistema", "System", "Cristal y estilo global", "Global glass and style"),
    Cat("lock", "Bloqueo", "Lock screen", "Reloj y notificaciones", "Clock and notifications"),
    Cat("status", "Barra de estado", "Status bar", "Reloj, batería y más", "Clock, battery and more"),
    Cat("icons", "Iconos", "Icons", "Formas y paquetes", "Shapes and packs"),
    Cat("fonts", "Fuentes", "Fonts", "Tipografía del sistema", "System typography"),
    Cat("anim", "Animaciones", "Animations", "Velocidad y transiciones", "Speed and transitions"),
)

val OPTS = listOf(
    Opt("glass", "sys", "Liquid glass", "Liquid glass",
        "Cristal líquido en ajustes rápidos, notificaciones y volumen",
        "Liquid glass on quick settings, notifications and volume",
        conflicts = listOf("hyperos"), needsXposed = true),
    Opt("hyperos", "sys", "Estilo HyperOS", "HyperOS style",
        "Centro de control y ajustes al estilo HyperOS",
        "HyperOS-style control center and settings",
        conflicts = listOf("glass"), needsXposed = true),
    Opt("glass_level", "sys", "Intensidad del cristal", "Glass intensity",
        "Qué tan marcado se ve el efecto en el sistema",
        "How strong the effect looks system-wide",
        slider = true, min = 0f, max = 100f, def = 60f, needsXposed = true),
    Opt("clock", "lock", "Reloj animado", "Animated clock",
        "Dígitos que se transforman cada minuto (XMorph)",
        "Digits that morph every minute (XMorph)",
        conflicts = listOf("hyperclock"), needsXposed = true),
    Opt("hyperclock", "lock", "Reloj estilo HyperOS", "HyperOS-style clock",
        "Composición y tipografía de HyperOS",
        "HyperOS composition and typography",
        conflicts = listOf("clock"), needsXposed = true),
    Opt("lock_glass", "lock", "Notificaciones con cristal", "Glass notifications",
        "Tarjetas de la pantalla de bloqueo con liquid glass",
        "Lockscreen cards with liquid glass", needsXposed = true),
    Opt("statusbar", "status", "Estilo personalizado", "Custom style",
        "Iconos y espaciado propios", "Custom icons and spacing", needsXposed = true),
    Opt("sb_center", "status", "Reloj centrado", "Centered clock",
        "Mueve el reloj al centro", "Moves the clock to the center", needsXposed = true),
    Opt("sb_battery", "status", "Porcentaje de batería", "Battery percentage",
        "Muestra el porcentaje junto al icono", "Shows the percentage next to the icon", needsXposed = true),
    Opt("icons", "icons", "Paquete de iconos", "Icon pack",
        "Iconos del sistema y del launcher", "System and launcher icons", needsXposed = true),
    Opt("icon_round", "icons", "Redondeo", "Roundness",
        "Forma de los iconos, de cuadrado a círculo", "Icon shape from square to circle",
        slider = true, min = 0f, max = 100f, def = 50f, needsXposed = true),
    Opt("fonts", "fonts", "Fuente del sistema", "System font",
        "Cambia la tipografía de todo el sistema", "Changes the typeface system-wide"),
    Opt("font_scale", "fonts", "Tamaño del texto", "Text size",
        "Escala del texto del sistema", "System text scale",
        slider = true, min = 0.8f, max = 1.4f, def = 1f),
    Opt("anim", "anim", "Animaciones propias", "Custom animations",
        "Transiciones del sistema más fluidas", "Smoother system transitions"),
    Opt("anim_speed", "anim", "Velocidad", "Speed",
        "Multiplicador de velocidad de animación", "Animation speed multiplier",
        slider = true, min = 0.25f, max = 2f, def = 1f),
)

val LOOKS = listOf(
    Look("liquid", "Liquid", "Liquid", "Cristal en todo", "Glass everywhere",
        listOf("glass", "clock", "lock_glass", "anim")),
    Look("hyper", "HyperOS", "HyperOS", "Estilo Xiaomi", "Xiaomi style",
        listOf("hyperos", "hyperclock", "statusbar", "anim")),
    Look("minimal", "Minimal", "Minimal", "Limpio y rápido", "Clean and fast",
        listOf("statusbar", "sb_center", "anim")),
    Look("stock", "Original", "Stock", "Sin cambios", "No changes", emptyList()),
)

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
    var onboarded by mutableStateOf(prefs.getBoolean("onboarded", false))
    var root by mutableStateOf<Boolean?>(null)
    var lsposed by mutableStateOf<Boolean?>(null)
    var dialog by mutableStateOf<Dlg?>(null)
    var showLangs by mutableStateOf(false)
    val opts = mutableStateMapOf<String, Boolean>().also { m ->
        OPTS.filter { !it.slider }.forEach { m[it.id] = prefs.getBoolean("opt_" + it.id, false) }
    }
    val vals = mutableStateMapOf<String, Float>().also { m ->
        OPTS.filter { it.slider }.forEach { m[it.id] = prefs.getFloat("val_" + it.id, it.def) }
    }
    val lang: Lang get() = LANGS[langIdx]
    fun tr(es: String, en: String) = if (lang.code == "es") es else en
    fun on(id: String) = opts[id] == true
    fun save() {
        val e = prefs.edit()
            .putInt("lang", langIdx).putInt("theme", theme)
            .putFloat("blur", blur).putFloat("lens", lens).putFloat("tint", tint)
            .putBoolean("haptics", haptics).putBoolean("animBg", animBg).putBoolean("onboarded", onboarded)
        opts.forEach { (k, v) -> e.putBoolean("opt_$k", v) }
        vals.forEach { (k, v) -> e.putFloat("val_$k", v) }
        e.apply()
    }
}

fun AppState.tryToggle(o: Opt, want: Boolean): Boolean {
    if (!want) { opts[o.id] = false; save(); return true }
    val other = OPTS.firstOrNull { it.id in o.conflicts && opts[it.id] == true }
    if (o.needsRoot && root != true) {
        dialog = Dlg(tr("«${o.es}» necesita acceso root. Concédelo en Permisos.", "\"${o.en}\" needs root access. Grant it in Permissions."))
        return false
    }
    if (other != null) {
        dialog = Dlg(
            tr(
                "Para activar «${o.es}» primero desactiva «${other.es}». No pueden estar activados a la vez.",
                "To enable \"${o.en}\" first turn off \"${other.en}\". They can't be on at the same time."
            )
        )
        return false
    }
    opts[o.id] = true; save(); return true
}

fun AppState.applyLook(l: Look) {
    if (root != true && l.on.isNotEmpty()) {
        dialog = Dlg(tr("Necesitas acceso root para aplicar este look.", "You need root access to apply this look."))
        return
    }
    OPTS.filter { !it.slider }.forEach { opts[it.id] = it.id in l.on }
    save()
}

fun AppState.lookActive(l: Look): Boolean =
    OPTS.filter { !it.slider }.all { (opts[it.id] == true) == (it.id in l.on) }

fun AppState.missing(o: Opt): List<String> = buildList {
    if (o.needsRoot && root != true) add(tr("Falta root", "Root missing"))
    if (o.needsXposed && lsposed != true) add(tr("LSPosed no detectado", "LSPosed not detected"))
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
    LaunchedEffect(Unit) { delay(i * 70L); shown = true }
    AnimatedVisibility(
        visible = shown,
        enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 8 }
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
