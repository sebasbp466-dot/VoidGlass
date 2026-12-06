package com.voidglass.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun CheckRow(label: String, ok: Boolean, onClick: () -> Unit) {
    val app = LocalApp.current
    val cs = MaterialTheme.colorScheme
    val m = if (ok) Modifier else Modifier.bounceClick(onClick)
    Row(m.fillMaxWidth().padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(22.dp).clip(CircleShape).background(if (ok) cs.primary else cs.onSurface.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) { if (ok) Tx("✓", 13, FontWeight.Medium, color = cs.onPrimary) }
        Spacer(Modifier.width(14.dp))
        Tx(label, 16, a = if (ok) 0.6f else 1f, modifier = Modifier.weight(1f))
        if (!ok) Tx(app.tr("Resolver ›", "Fix ›"), 13, FontWeight.Medium, color = cs.primary)
    }
}

@Composable
fun HomeTab(tick: Int, onPerms: () -> Unit) {
    val app = LocalApp.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val items = remember(tick, app.root) { permItems(ctx, app.root) }
    val missing = items.count { !it.ok }
    val info = remember(tick) { readSysInfo(ctx) }
    val steps: List<Triple<String, Boolean, () -> Unit>> = listOf(
        Triple(app.tr("Acceso root", "Root access"), app.root == true, onPerms),
        Triple("LSPosed", app.lsposed == true, onPerms),
        Triple(app.tr("GlassLayer instalado", "GlassLayer installed"), app.glassPkg != null) { openUrl(ctx, "https://github.com/Mahmud0808/GlassLayer/releases") },
        Triple(app.tr("XMorph Clock instalado", "XMorph Clock installed"), app.xmorphPkg != null) { openUrl(ctx, "https://github.com/Mahmud0808/XMorphClock/releases") },
        Triple(app.tr("Permisos de VoidGlass", "VoidGlass permissions"), missing == 0, onPerms),
    )
    val done = steps.count { it.second }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(6.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            BlackHole(Modifier.size(150.dp))
            Tx(app.greeting(), 14, a = 0.6f, sp = 3f)
            Tx("VoidGlass", 40, FontWeight.Thin, sp = 4f)
            Spacer(Modifier.height(4.dp))
            Tx("${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}", 12, a = 0.5f, sp = 0.5f)
        }
        Spacer(Modifier.height(22.dp))
        Appear(0) {
            Column {
                GCard {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Tx(app.tr("Primeros pasos", "Getting started"), 18, FontWeight.Normal)
                            Tx(
                                if (done == steps.size) app.tr("Todo listo ✓", "All set ✓")
                                else app.tr("$done de ${steps.size} completados", "$done of ${steps.size} done"),
                                12, a = 0.55f
                            )
                        }
                        Badge("$done/${steps.size}", if (done == steps.size) cs.primary else cs.onSurface)
                    }
                    Spacer(Modifier.height(8.dp))
                    steps.forEach { (label, ok, act) -> CheckRow(label, ok, act) }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
        SectionLabel(app.tr("Tu dispositivo", "Your device"))
        Appear(1) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Ring(info.battery / 100f, "${info.battery}%", app.tr("Batería", "Battery"), "", Modifier.weight(1f))
                Ring(info.ram, "%.0f%%".format(info.ram * 100), "RAM", info.ramText, Modifier.weight(1f))
                Ring(info.storage, "%.0f%%".format(info.storage * 100), app.tr("Datos", "Storage"), info.storText, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(18.dp))
        Appear(2) {
            Column {
                GCard {
                    InfoRow(app.tr("Dispositivo", "Device"), "${Build.MANUFACTURER} ${Build.MODEL}")
                    InfoRow("Android", "${Build.VERSION.RELEASE} · API ${Build.VERSION.SDK_INT}")
                    InfoRow("ROM", Build.DISPLAY)
                    InfoRow("Kernel", info.kernel)
                    InfoRow(app.tr("Procesador", "Hardware"), Build.HARDWARE)
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(3) {
            Column {
                val g = app.glassPkg
                val x = app.xmorphPkg
                if (g != null) {
                    Pill(app.tr("Abrir GlassLayer", "Open GlassLayer"), Modifier.fillMaxWidth()) { launchPkg(ctx, g) }
                    Spacer(Modifier.height(10.dp))
                }
                if (x != null) {
                    Pill(app.tr("Abrir XMorph Clock", "Open XMorph Clock"), Modifier.fillMaxWidth()) { launchPkg(ctx, x) }
                    Spacer(Modifier.height(10.dp))
                }
                Pill(app.tr("Verificar de nuevo", "Check again"), Modifier.fillMaxWidth()) {
                    scope.launch {
                        app.root = checkRoot()
                        app.lsposed = if (app.root == true) checkLsposed() else false
                    }
                }
                Spacer(Modifier.height(10.dp))
                Pill(app.tr("Reiniciar System UI", "Restart System UI"), Modifier.fillMaxWidth(), true) {
                    app.dialog = if (app.root == true) Dlg(
                        app.tr("La barra de estado y los paneles se reiniciarán unos segundos.", "The status bar and panels will restart for a few seconds."),
                        {
                            scope.launch(Dispatchers.IO) {
                                runRoot("pkill -f com.android.systemui || killall com.android.systemui || am crash com.android.systemui")
                            }
                        },
                        app.tr("Reiniciar", "Restart")
                    ) else Dlg(app.tr("Necesitas acceso root para esto.", "You need root access for this."))
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun FeatureCard(c: Cat, onClick: () -> Unit) {
    val app = LocalApp.current
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val pkg = if (c.id == "glass") app.glassPkg else app.xmorphPkg
    val active = OPTS.count { o -> o.kind == K_TOGGLE && SEC_BY_ID[o.sec]?.cat == c.id && app.on(o.id) }
    Row(
        Modifier.fillMaxWidth().bounceClick(onClick).then(glass(32.dp)).padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(58.dp).then(glass(29.dp)), contentAlignment = Alignment.Center) {
            CatIcon(c.id, Modifier, cs.primary)
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Tx(app.tr(c.es, c.en), 19, FontWeight.Normal)
            Spacer(Modifier.height(2.dp))
            Tx(app.tr(c.dEs, c.dEn), 12, a = 0.55f)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Badge(
                    if (pkg != null) app.tr("Instalado", "Installed") else app.tr("No instalado", "Not installed"),
                    if (pkg != null) cs.primary else cs.error
                )
                if (active > 0) Badge(app.tr("$active activas", "$active on"), cs.tertiary)
            }
        }
    }
}

@Composable
fun CustomizeTab(onOpen: (String) -> Unit) {
    val app = LocalApp.current
    var q by remember { mutableStateOf("") }
    val ql = q.trim().lowercase()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Header(app.tr("Personalizar", "Customize"), app.tr("Elige qué quieres cambiar.", "Pick what you want to change."))
        SearchField(q, { q = it }, app.tr("Buscar opciones…", "Search options…"))
        Spacer(Modifier.height(20.dp))
        if (ql.isNotEmpty()) {
            val res = OPTS.filter { o ->
                val s = SEC_BY_ID[o.sec]
                o.es.lowercase().contains(ql) || o.en.lowercase().contains(ql) ||
                    (s != null && (s.es.lowercase().contains(ql) || s.en.lowercase().contains(ql)))
            }.take(30)
            if (res.isEmpty()) {
                Tx(app.tr("Nada coincide con tu búsqueda.", "Nothing matches your search."), 14, a = 0.5f, modifier = Modifier.fillMaxWidth(), align = TextAlign.Center)
            } else {
                GCard {
                    res.forEachIndexed { i, o ->
                        if (i > 0) Spacer(Modifier.height(20.dp))
                        val s = SEC_BY_ID[o.sec]
                        val c = CATS.firstOrNull { it.id == s?.cat }
                        if (s != null && c != null) Tx(app.tr(c.es, c.en) + " · " + app.tr(s.es, s.en), 11, a = 0.4f, sp = 1f, modifier = Modifier.padding(bottom = 6.dp))
                        OptRow(o)
                    }
                }
            }
        } else {
            Appear(0) {
                Column {
                    SectionLabel(app.tr("Perfiles", "Profiles"))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        app.profiles.forEach { n ->
                            TonalChip(n, false) {
                                app.dialog = Dlg(
                                    if (app.applyProfile(n)) app.tr("Perfil «$n» aplicado.", "Profile \"$n\" applied.")
                                    else app.tr("No se pudo aplicar el perfil.", "Couldn't apply the profile.")
                                )
                            }
                        }
                        TonalChip("+ " + app.tr("Guardar actual", "Save current"), true) {
                            app.saveProfile()
                            app.dialog = Dlg(app.tr("Perfil guardado. Lo verás aquí.", "Profile saved. You'll see it here."))
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                }
            }
            CATS.filter { !it.soon }.forEachIndexed { i, c ->
                Appear(i + 1) { Column { FeatureCard(c) { onOpen(c.id) }; Spacer(Modifier.height(14.dp)) } }
            }
            Spacer(Modifier.height(8.dp))
            SectionLabel(app.tr("Próximamente", "Coming soon"))
            CATS.filter { it.soon }.chunked(2).forEachIndexed { r, row ->
                Appear(r + 3) {
                    Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        row.forEach { c -> CatCard2(c, Modifier.weight(1f)) { onOpen(c.id) } }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SettingRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    val m = if (onClick != null) Modifier.bounceClick(onClick) else Modifier
    Row(m.fillMaxWidth().padding(vertical = 16.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Tx(label, 17, modifier = Modifier.weight(1f))
        if (value.isNotEmpty()) Tx(value, 14, a = 0.5f)
        if (onClick != null) Tx("›", 22, a = 0.4f, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
fun SettingsTab(tick: Int, onNav: (String) -> Unit) {
    val app = LocalApp.current
    val ctx = LocalContext.current
    val items = remember(tick, app.root) { permItems(ctx, app.root) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Header(app.tr("Ajustes", "Settings"))
        Appear(0) {
            Column {
                SectionLabel(app.tr("General", "General"))
                GCard {
                    SettingRow(app.tr("Idioma", "Language"), app.lang.name) { app.showLangs = true }
                    SettingRow(app.tr("Apariencia", "Appearance"), "") { onNav("appearance") }
                    SettingRow(app.tr("Permisos", "Permissions"), "${items.count { it.ok }} / ${items.size}") { onNav("perms") }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Appear(1) {
            Column {
                SectionLabel(app.tr("Datos", "Data"))
                GCard {
                    SettingRow(app.tr("Copia de seguridad y perfiles", "Backup and profiles"), "") { onNav("backup") }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Appear(2) {
            Column {
                SectionLabel(app.tr("Más", "More"))
                GCard {
                    SettingRow(app.tr("Guía y acerca de", "Guide and about"), "0.2 beta") { onNav("about") }
                    SettingRow(app.tr("Créditos", "Credits"), "") { onNav("credits") }
                    SettingRow(app.tr("Repetir bienvenida", "Replay welcome"), "") { onNav("replay") }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun GlassPreview() {
    val app = LocalApp.current
    val dark = LocalDark.current
    val cs = MaterialTheme.colorScheme
    val pb = rememberLayerBackdrop()
    val t = rememberInfiniteTransition(label = "pv")
    val d by t.animateFloat(0f, 1f, infiniteRepeatable(tween(5000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "d")
    val tint = tintFor(dark, app.tint)
    Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(32.dp)).background(cs.surfaceVariant.copy(alpha = 0.5f))) {
        Box(Modifier.fillMaxSize().layerBackdrop(pb)) {
            Box(Modifier.offset(x = (20 + 130 * d).dp, y = 20.dp).size(110.dp).background(cs.primary, CircleShape))
            Box(Modifier.offset(x = (200 - 130 * d).dp, y = 80.dp).size(90.dp).background(cs.tertiary, CircleShape))
            Box(Modifier.offset(x = 110.dp, y = (120 - 40 * d).dp).size(70.dp).background(cs.secondary, CircleShape))
        }
        Box(
            Modifier.align(Alignment.Center).height(60.dp).width(200.dp).drawBackdrop(
                backdrop = pb,
                shape = { RoundedCornerShape(30.dp) },
                effects = {
                    vibrancy()
                    blur(app.blur.coerceAtLeast(0.5f).dp.toPx())
                    lens(app.lens.coerceAtLeast(1f).dp.toPx(), (app.lens * 2f).coerceAtLeast(2f).dp.toPx())
                },
                onDrawSurface = { drawRect(tint) }
            ),
            contentAlignment = Alignment.Center
        ) { Tx("Liquid Glass", 18) }
    }
}

@Composable
fun AppearanceScreen(onBack: () -> Unit) {
    val app = LocalApp.current
    val cs = MaterialTheme.colorScheme
    val sw = listOf(
        "Aurora" to Brush.linearGradient(listOf(cs.primary, cs.tertiary)),
        "Void" to Brush.linearGradient(listOf(Color.Black, cs.primary)),
        app.tr("Sólido", "Solid") to Brush.linearGradient(listOf(cs.primaryContainer, cs.primaryContainer)),
        app.tr("Atardecer", "Sunset") to Brush.verticalGradient(listOf(Color(0xFF1B1035), Color(0xFF7B2D6B), Color(0xFFF2703F))),
        app.tr("Océano", "Ocean") to Brush.verticalGradient(listOf(Color(0xFF031B34), Color(0xFF0E6BA8))),
        "Neón" to Brush.linearGradient(listOf(Color(0xFF0A0A1A), Color(0xFFFF2E93), Color(0xFF00E5FF)))
    )
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Row(Modifier.padding(top = 12.dp)) { BackPill(onBack) }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 64.dp)) {
        Header(app.tr("Apariencia", "Appearance"), app.tr("Cómo se ve VoidGlass.", "How VoidGlass looks."))
        Appear(0) { Column { GlassPreview(); Spacer(Modifier.height(22.dp)) } }
        Appear(1) {
            Column {
                SectionLabel(app.tr("Tema", "Theme"))
                GSegmented(listOf(app.tr("Sistema", "System"), app.tr("Claro", "Light"), app.tr("Oscuro", "Dark")), app.theme) {
                    app.theme = it; app.save()
                }
                Tx(
                    if (Build.VERSION.SDK_INT >= 31) app.tr("Colores Material You según tu fondo de pantalla.", "Material You colors from your wallpaper.")
                    else app.tr("Colores Material You no disponibles en este Android.", "Material You colors unavailable on this Android."),
                    12, a = 0.45f, modifier = Modifier.padding(start = 6.dp, top = 10.dp)
                )
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(2) {
            Column {
                SectionLabel(app.tr("Fondo", "Background"))
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    sw.forEachIndexed { i, (n, b) -> BgSwatch(n, b, app.bgMode == i) { app.bgMode = i; app.save() } }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(3) {
            Column {
                SectionLabel(app.tr("Cristal", "Glass"))
                GCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Tx(app.tr("Desenfoque", "Blur"), 16); Tx("%.0f".format(app.blur), 14, a = 0.6f)
                    }
                    GSlider(app.blur, 20f) { app.blur = it; app.save() }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Tx(app.tr("Refracción", "Refraction"), 16); Tx("%.0f".format(app.lens), 14, a = 0.6f)
                    }
                    GSlider(app.lens, 40f) { app.lens = it; app.save() }
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Tx(app.tr("Tinte", "Tint"), 16); Tx("%.0f%%".format(app.tint * 100), 14, a = 0.6f)
                    }
                    GSlider(app.tint, 1f) { app.tint = it; app.save() }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(4) {
            Column {
                SectionLabel(app.tr("Movimiento", "Motion"))
                GCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 14.dp)) {
                            Tx(app.tr("Fondo animado", "Animated background"), 16)
                            Tx(app.tr("Apágalo para ahorrar batería", "Turn off to save battery"), 12, a = 0.5f)
                        }
                        GSwitch(app.animBg) { app.animBg = it; app.save() }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 14.dp)) {
                            Tx(app.tr("Vibración háptica", "Haptic feedback"), 16)
                            Tx(app.tr("Al tocar y activar opciones", "When tapping and toggling"), 12, a = 0.5f)
                        }
                        GSwitch(app.haptics) { app.haptics = it; app.save() }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Pill(app.tr("Restablecer apariencia", "Reset appearance"), Modifier.fillMaxWidth()) {
                    app.blur = 4f; app.lens = 16f; app.tint = 0.5f; app.theme = 0; app.bgMode = 0; app.save()
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun BackupScreen(onBack: () -> Unit) {
    val app = LocalApp.current
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Row(Modifier.padding(top = 12.dp)) { BackPill(onBack) }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 64.dp)) {
        Header(app.tr("Copia de seguridad", "Backup"), app.tr("Perfiles, exportar e importar.", "Profiles, export and import."))
        Appear(0) {
            Column {
                SectionLabel(app.tr("Perfiles", "Profiles"))
                GCard {
                    if (app.profiles.isEmpty()) {
                        Tx(app.tr("Aún no tienes perfiles. Guarda tu configuración actual para volver a ella cuando quieras.", "No profiles yet. Save your current setup to come back to it anytime."), 13, a = 0.6f)
                    } else {
                        app.profiles.forEachIndexed { i, n ->
                            if (i > 0) Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Tx(n, 16, modifier = Modifier.weight(1f))
                                TonalChip(app.tr("Aplicar", "Apply"), true) {
                                    app.dialog = Dlg(if (app.applyProfile(n)) app.tr("Perfil aplicado.", "Profile applied.") else app.tr("No se pudo aplicar.", "Couldn't apply."))
                                }
                                Spacer(Modifier.width(8.dp))
                                TonalChip(app.tr("Borrar", "Delete"), false) { app.deleteProfile(n) }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Pill(app.tr("Guardar configuración actual", "Save current setup"), Modifier.fillMaxWidth()) { app.saveProfile() }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(1) {
            Column {
                SectionLabel(app.tr("Portapapeles", "Clipboard"))
                GCard {
                    Tx(app.tr("Exporta todo como texto para guardarlo donde quieras, o impórtalo desde el portapapeles.", "Export everything as text to keep anywhere, or import it from the clipboard."), 13, a = 0.6f)
                    Spacer(Modifier.height(14.dp))
                    Pill(app.tr("Exportar al portapapeles", "Export to clipboard"), Modifier.fillMaxWidth()) {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("voidglass", app.serialize()))
                        app.dialog = Dlg(app.tr("Copiado al portapapeles.", "Copied to clipboard."))
                    }
                    Spacer(Modifier.height(10.dp))
                    Pill(app.tr("Importar del portapapeles", "Import from clipboard"), Modifier.fillMaxWidth()) {
                        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        val txt = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString() ?: ""
                        app.dialog = Dlg(
                            if (app.restore(txt)) app.tr("Configuración importada.", "Setup imported.")
                            else app.tr("El portapapeles no tiene una copia de VoidGlass.", "The clipboard has no VoidGlass backup.")
                        )
                    }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(2) {
            Column {
                SectionLabel(app.tr("Zona delicada", "Danger zone"))
                Pill(app.tr("Restablecer todas las opciones", "Reset all options"), Modifier.fillMaxWidth()) {
                    app.dialog = Dlg(
                        app.tr("Todas las opciones de Personalizar volverán a sus valores originales.", "All Customize options will go back to their defaults."),
                        { app.resetAll() }, app.tr("Restablecer", "Reset")
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit, onCredits: () -> Unit) {
    val app = LocalApp.current
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val guide = listOf(
        app.tr("Instala GlassLayer y XMorph Clock desde sus páginas de descargas.", "Install GlassLayer and XMorph Clock from their release pages."),
        app.tr("Actívalos en LSPosed y marca System UI en su ámbito.", "Enable them in LSPosed and tick System UI in their scope."),
        app.tr("Abre VoidGlass y toca «Activar todo con root» en Permisos.", "Open VoidGlass and tap \"Enable all with root\" in Permissions."),
        app.tr("Reinicia System UI desde Inicio y listo.", "Restart System UI from Home and you're done.")
    )
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Row(Modifier.padding(top = 12.dp)) { BackPill(onBack) }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(top = 64.dp)) {
        Header(app.tr("Guía", "Guide"), app.tr("Cómo dejar todo funcionando.", "How to get everything working."))
        Appear(0) {
            Column {
                GCard {
                    guide.forEachIndexed { i, s ->
                        if (i > 0) Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            Box(Modifier.size(26.dp).clip(CircleShape).background(cs.primary.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                                Tx("${i + 1}", 13, FontWeight.Medium, color = cs.primary)
                            }
                            Spacer(Modifier.width(14.dp))
                            Tx(s, 14, modifier = Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(1) {
            Column {
                SectionLabel(app.tr("Acerca de", "About"))
                GCard {
                    SettingRow(app.tr("Versión", "Version"), "0.2 beta")
                    SettingRow(app.tr("Probada en", "Tested on"), "Redmi 9 · LineageOS 24.0")
                    SettingRow("Android", Build.VERSION.RELEASE)
                }
                Spacer(Modifier.height(22.dp))
            }
        }
        Appear(2) {
            Column {
                SectionLabel(app.tr("Enlaces", "Links"))
                Pill("GlassLayer", Modifier.fillMaxWidth()) { openUrl(ctx, "https://github.com/Mahmud0808/GlassLayer") }
                Spacer(Modifier.height(10.dp))
                Pill("XMorph Clock", Modifier.fillMaxWidth()) { openUrl(ctx, "https://github.com/Mahmud0808/XMorphClock") }
                Spacer(Modifier.height(10.dp))
                Pill("AndroidLiquidGlass", Modifier.fillMaxWidth()) { openUrl(ctx, "https://github.com/Kyant0/AndroidLiquidGlass") }
                Spacer(Modifier.height(10.dp))
                Pill(app.tr("Créditos", "Credits"), Modifier.fillMaxWidth(), true, onCredits)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
