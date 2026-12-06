package com.voidglass.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TonalChip(text: String, accent: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier.bounceClick(onClick).clip(RoundedCornerShape(20.dp))
            .background(if (accent) cs.primary.copy(alpha = 0.26f) else cs.onSurface.copy(alpha = 0.09f))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Tx(text, 13, if (accent) FontWeight.Medium else FontWeight.Light, a = if (accent) 1f else 0.75f)
    }
}

@Composable
fun ChoiceChips(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { i, s -> TonalChip(s, i == selected) { onSelect(i) } }
    }
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit, hint: String) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val c = cs.onSurface.copy(alpha = 0.6f)
    Row(
        Modifier.fillMaxWidth().then(glass(26.dp)).padding(horizontal = 20.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(18.dp)) {
            val s = size.minDimension
            drawCircle(c, s * 0.34f, Offset(s * 0.42f, s * 0.42f), style = Stroke(1.6.dp.toPx()))
            drawLine(c, Offset(s * 0.68f, s * 0.68f), Offset(s * 0.95f, s * 0.95f), strokeWidth = 1.6.dp.toPx(), cap = StrokeCap.Round)
        }
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = TextStyle(color = cs.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Light),
            cursorBrush = SolidColor(cs.primary),
            modifier = Modifier.weight(1f),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) Tx(hint, 16, a = 0.45f)
                    inner()
                }
            }
        )
        if (value.isNotEmpty()) Tx("×", 22, a = 0.6f, modifier = Modifier.bounceClick { onChange("") }.padding(start = 10.dp))
    }
}

@Composable
fun TextBox(value: String, onChange: (String) -> Unit, hint: String) {
    val cs = MaterialTheme.colorScheme
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(cs.onSurface.copy(alpha = 0.08f)).padding(14.dp)) {
        BasicTextField(
            value = value, onValueChange = onChange, singleLine = true,
            textStyle = TextStyle(color = cs.onSurface, fontSize = 15.sp, fontWeight = FontWeight.Light),
            cursorBrush = SolidColor(cs.primary),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty()) Tx(hint, 15, a = 0.4f)
                    inner()
                }
            }
        )
    }
}

fun fmtVal(v: Float, o: Opt): String = if (o.max - o.min > 10f) "%.0f".format(v) else "%.2f".format(v)

@Composable
fun OptRow(o: Opt) {
    val app = LocalApp.current
    val hap = LocalHapticFeedback.current
    when (o.kind) {
        K_TOGGLE -> Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 14.dp)) {
                Tx(app.tr(o.es, o.en), 16)
                if (o.dEs.isNotEmpty()) Tx(app.tr(o.dEs, o.dEn), 12, a = 0.5f)
            }
            GSwitch(app.on(o.id)) { want ->
                app.setVal(o.id, if (want) 1f else 0f)
                if (app.haptics) hap.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
        K_SLIDER -> Column(Modifier.fillMaxWidth()) {
            val v = app.v(o.id)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Tx(app.tr(o.es, o.en), 16)
                Tx(fmtVal(v, o), 14, a = 0.6f)
            }
            if (o.dEs.isNotEmpty()) Tx(app.tr(o.dEs, o.dEn), 12, a = 0.5f)
            GSliderRange(v, o.min, o.max) { app.setVal(o.id, it) }
        }
        K_CHOICE -> Column(Modifier.fillMaxWidth()) {
            Tx(app.tr(o.es, o.en), 16)
            Spacer(Modifier.height(10.dp))
            val labels = o.choices.map { app.tr(it.first, it.second) }
            val sel = app.v(o.id).toInt().coerceIn(0, labels.size - 1)
            if (labels.size <= 3) GSegmented(labels, sel) { app.setVal(o.id, it.toFloat()) }
            else ChoiceChips(labels, sel) { app.setVal(o.id, it.toFloat()) }
        }
        else -> Column(Modifier.fillMaxWidth()) {
            Tx(app.tr(o.es, o.en), 16)
            Spacer(Modifier.height(10.dp))
            TextBox(app.strs[o.id] ?: "", { app.setStr(o.id, it) }, app.tr("Escribe aquí…", "Type here…"))
        }
    }
}

@Composable
fun Chevron(open: Boolean, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val rot by animateFloatAsState(if (open) 180f else 0f, spring(0.7f, 400f), label = "chev")
    val c = cs.onSurface.copy(alpha = 0.6f)
    Canvas(modifier.size(18.dp).graphicsLayer { rotationZ = rot }) {
        val s = size.minDimension
        val p = Path().apply {
            moveTo(s * 0.2f, s * 0.38f)
            lineTo(s * 0.5f, s * 0.68f)
            lineTo(s * 0.8f, s * 0.38f)
        }
        drawPath(p, c, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
fun SecCard(sec: Sec) {
    val app = LocalApp.current
    val list = OPTS.filter { it.sec == sec.id }
    val master = sec.master?.let { OPT_BY_ID[it] }
    val rest = list.filter { it.id != sec.master }
    var open by remember { mutableStateOf(false) }
    GCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).bounceClick { open = !open }.padding(end = 10.dp)) {
                Tx(app.tr(sec.es, sec.en), 17, FontWeight.Normal)
                Spacer(Modifier.height(2.dp))
                Tx(app.tr(sec.dEs, sec.dEn), 12, a = 0.55f)
            }
            if (master != null) {
                GSwitch(app.on(master.id)) { want -> app.setVal(master.id, if (want) 1f else 0f) }
                Spacer(Modifier.width(6.dp))
            }
            Chevron(open, Modifier.bounceClick { open = !open }.padding(8.dp))
        }
        AnimatedVisibility(visible = open) {
            Column {
                Spacer(Modifier.height(16.dp))
                rest.forEachIndexed { i, o ->
                    if (i > 0) Spacer(Modifier.height(18.dp))
                    OptRow(o)
                }
            }
        }
    }
}

@Composable
fun ModuleBanner(catId: String) {
    val app = LocalApp.current
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    val pkg = if (catId == "glass") app.glassPkg else app.xmorphPkg
    val url = if (catId == "glass") "https://github.com/Mahmud0808/GlassLayer/releases"
    else "https://github.com/Mahmud0808/XMorphClock/releases"
    GCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Tx(if (pkg != null) app.tr("Módulo detectado", "Module detected") else app.tr("Módulo no detectado", "Module not detected"), 17, FontWeight.Normal)
                Spacer(Modifier.height(4.dp))
                Tx(
                    app.tr(
                        "Tus ajustes se guardan en VoidGlass. Más adelante los aplicaremos al módulo.",
                        "Your settings are saved in VoidGlass. We'll apply them to the module later."
                    ), 12, a = 0.55f
                )
            }
            Badge(if (pkg != null) app.tr("Instalado", "Installed") else app.tr("Falta", "Missing"), if (pkg != null) cs.primary else cs.error)
        }
        if (app.root != true) {
            Spacer(Modifier.height(10.dp))
            Tx(app.tr("Sin root: los cambios se guardan pero no se aplican.", "No root: changes are saved but not applied."), 12, FontWeight.Medium, color = cs.error)
        }
        Spacer(Modifier.height(14.dp))
        Pill(
            if (pkg != null) app.tr("Abrir módulo", "Open module") else app.tr("Descargar módulo", "Download module"),
            Modifier.fillMaxWidth(), pkg == null
        ) { if (pkg != null) launchPkg(ctx, pkg) else openUrl(ctx, url) }
    }
}

@Composable
fun CategoryScreen(catId: String, onBack: () -> Unit) {
    val app = LocalApp.current
    val cat = CATS.first { it.id == catId }
    val secs = SECS.filter { it.cat == catId }
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
        Row(Modifier.padding(top = 12.dp)) { BackPill(onBack) }
    }
    Column(Modifier.padding(horizontal = 24.dp).padding(top = 64.dp).verticalScroll(rememberScrollState())) {
        Header(app.tr(cat.es, cat.en), app.tr(cat.dEs, cat.dEn))
        if (cat.soon) {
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
            Appear(0) { Column { ModuleBanner(catId); Spacer(Modifier.height(14.dp)) } }
            secs.forEachIndexed { i, s -> Appear(i + 1) { Column { SecCard(s); Spacer(Modifier.height(14.dp)) } } }
        }
        Spacer(Modifier.height(24.dp))
    }
}
