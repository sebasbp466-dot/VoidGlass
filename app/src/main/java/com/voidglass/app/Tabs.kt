package com.voidglass.app

import android.os.Build
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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
fun HomeTab(tick: Int, onPerms: () -> Unit) {
    val app = LocalApp.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    val glass = LocalGlass.current
    val items = remember(tick, app.root) { permItems(ctx, app.root) }
    val missing = items.count { !it.ok }
    val info = remember(tick) { readSysInfo(ctx) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Spacer(Modifier.height(10.dp))
        Appear(0) {
            Column(
                Modifier.fillMaxWidth().then(glass(40.dp)).padding(horizontal = 18.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BlackHole(Modifier.size(170.dp))
                Spacer(Modifier.height(6.dp))
                Tx(app.greeting(), 14, a = 0.6f, sp = 3f)
                Tx("VoidGlass", 42, FontWeight.Thin, sp = 4f)
                Spacer(Modifier.height(4.dp))
                Tx("${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}", 12, a = 0.5f, sp = 0.5f)
                Spacer(Modifier.height(22.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatChip("Root", app.root, Modifier.weight(1f))
                    StatChip("LSPosed", app.lsposed, Modifier.weight(1f))
                    StatChip(app.tr("Permisos", "Perms") + " ${items.size - missing}/${items.size}", missing == 0, Modifier.weight(1f), onPerms)
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        if (missing > 0 || app.root == false) {
            Appear(1) {
                Column {
                    GCard(onClick = onPerms) {
                        Tx(app.tr("Faltan cosas por activar", "Some things need enabling"), 17, FontWeight.Medium, color = cs.error)
                        Spacer(Modifier.height(4.dp))
                        Tx(
                            app.tr("$missing permisos pendientes. Toca para revisarlos.", "$missing pending permissions. Tap to review them."),
                            13, a = 0.7f
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
        SectionLabel(app.tr("Tu dispositivo", "Your device"))
        Appear(2) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Ring(info.battery / 100f, "${info.battery}%", app.tr("Batería", "Battery"), "", Modifier.weight(1f))
                Ring(info.ram, "%.0f%%".format(info.ram * 100), "RAM", info.ramText, Modifier.weight(1f))
                Ring(info.storage, "%.0f%%".format(info.storage * 100), app.tr("Datos", "Storage"), info.storText, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(18.dp))
        Appear(3) {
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
        Appear(4) {
            Column {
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
fun CustomizeTab(onOpen: (String) -> Unit) {
    val app = LocalApp.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Header(app.tr("Personalizar", "Customize"), app.tr("Elige qué quieres cambiar.", "Pick what you want to change."))
        CATS.chunked(2).forEachIndexed { r, row ->
            Appear(r) {
                Row(Modifier.fillMaxWidth().padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    row.forEach { c -> CatCard2(c, Modifier.weight(1f)) { onOpen(c.id) } }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Tx(
            app.tr("Iremos añadiendo opciones poco a poco.", "We'll add options little by little."), 12, a = 0.4f,
            modifier = Modifier.fillMaxWidth(), align = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun OptCard(o: Opt) {
    val app = LocalApp.current
    val cs = MaterialTheme.colorScheme
    val hap = LocalHapticFeedback.current
    var nonce by remember { mutableStateOf(0) }
    val miss = app.missing(o)
    GCard {
        if (!o.slider) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 14.dp)) {
                    Tx(app.tr(o.es, o.en), 17)
                    Spacer(Modifier.height(4.dp))
                    Tx(app.tr(o.dEs, o.dEn), 12, a = 0.55f)
                }
                key(nonce) {
                    GSwitch(app.on(o.id)) { want ->
                        if (app.tryToggle(o, want)) {
                            if (app.haptics) hap.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else nonce++
                    }
                }
            }
        } else {
            val v = app.vals[o.id] ?: o.def
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Tx(app.tr(o.es, o.en), 17)
                Tx(if (o.max > 10f) "%.0f".format(v) else "%.2f".format(v), 14, a = 0.6f)
            }
            Spacer(Modifier.height(4.dp))
            Tx(app.tr(o.dEs, o.dEn), 12, a = 0.55f)
            GSliderRange(v, o.min, o.max) { app.vals[o.id] = it; app.save() }
        }
        Spacer(Modifier.height(8.dp))
        if (miss.isEmpty()) Tx("✓ " + app.tr("Requisitos listos", "Requirements met"), 12, FontWeight.Medium, color = cs.primary)
        else Tx(miss.joinToString(" · "), 12, FontWeight.Medium, color = cs.error)
    }
}

@Composable
fun CategoryScreen(catId: String, onBack: () -> Unit) {
    val app = LocalApp.current
    val cat = CATS.first { it.id == catId }
    val list = OPTS.filter { it.cat == catId }
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Row(Modifier.padding(top = 12.dp)) { BackPill(onBack) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Header(app.tr(cat.es, cat.en), app.tr(cat.dEs, cat.dEn))
            if (list.isEmpty()) {
                Appear(0) {
                    EmptyState(
                        catId,
                        app.tr(
                            "Aquí irán las opciones de ${cat.es.lowercase()}. Las añadiremos poco a poco.",
                            "${cat.en} options will live here. We'll add them little by little."
                        )
                    )
                }
            } else {
                list.forEachIndexed { i, o -> Appear(i) { Column { OptCard(o); Spacer(Modifier.height(14.dp)) } } }
            }
            Spacer(Modifier.height(16.dp))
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
    Box(Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(32.dp)).background(cs.surfaceVariant.copy(alpha = 0.5f))) {
        Box(Modifier.fillMaxSize().layerBackdrop(pb)) {
            Box(Modifier.offset(x = (20 + 130 * d).dp, y = 20.dp).size(110.dp).background(cs.primary, CircleShape))
            Box(Modifier.offset(x = (200 - 130 * d).dp, y = 90.dp).size(90.dp).background(cs.tertiary, CircleShape))
            Box(Modifier.offset(x = 110.dp, y = (130 - 40 * d).dp).size(70.dp).background(cs.secondary, CircleShape))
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
fun AppearanceTab() {
    val app = LocalApp.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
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
                GSegmented(listOf("Aurora", "Void", app.tr("Sólido", "Solid")), app.bgMode) {
                    app.bgMode = it; app.save()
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
fun SettingRow(label: String, value: String, onClick: (() -> Unit)? = null) {
    val m = if (onClick != null) Modifier.bounceClick(onClick) else Modifier
    Row(m.fillMaxWidth().padding(vertical = 16.dp, horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Tx(label, 17)
        Tx(value, 14, a = 0.5f)
    }
}

@Composable
fun SettingsTab(tick: Int, onPerms: () -> Unit, onCredits: () -> Unit, onReplay: () -> Unit) {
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
                    SettingRow(app.tr("Permisos", "Permissions"), "${items.count { it.ok }} / ${items.size}", onPerms)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Appear(1) {
            Column {
                SectionLabel(app.tr("Acerca de", "About"))
                GCard {
                    SettingRow(app.tr("Versión", "Version"), "0.1 beta")
                    SettingRow(app.tr("Probada en", "Tested on"), "Redmi 9 · LineageOS 24.0")
                    SettingRow("Android", Build.VERSION.RELEASE)
                }
                Spacer(Modifier.height(10.dp))
            }
        }
        Appear(2) {
            Column {
                SectionLabel(app.tr("Más", "More"))
                GCard {
                    SettingRow(app.tr("Créditos", "Credits"), "", onCredits)
                    SettingRow(app.tr("Repetir bienvenida", "Replay welcome"), "", onReplay)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
