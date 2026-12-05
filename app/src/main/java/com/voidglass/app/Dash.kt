package com.voidglass.app

import android.app.ActivityManager
import android.content.Context
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

data class SysInfo(
    val battery: Int, val ram: Float, val ramText: String,
    val storage: Float, val storText: String, val kernel: String
)

fun readSysInfo(ctx: Context): SysInfo {
    val bat = try {
        (ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager)
            .getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    } catch (e: Exception) { 0 }
    val mi = ActivityManager.MemoryInfo()
    (ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(mi)
    val gb = 1073741824.0
    val used = mi.totalMem - mi.availMem
    val st = StatFs(Environment.getDataDirectory().path)
    val total = st.blockCountLong * st.blockSizeLong
    val free = st.availableBlocksLong * st.blockSizeLong
    return SysInfo(
        bat.coerceIn(0, 100),
        (used.toFloat() / mi.totalMem.toFloat()).coerceIn(0f, 1f),
        "%.1f / %.1f GB".format(used / gb, mi.totalMem / gb),
        ((total - free).toFloat() / total.toFloat()).coerceIn(0f, 1f),
        "%.0f / %.0f GB".format((total - free) / gb, total / gb),
        System.getProperty("os.version") ?: ""
    )
}

@Composable
fun Ring(fraction: Float, value: String, label: String, sub: String, modifier: Modifier = Modifier) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val prog by animateFloatAsState(fraction, tween(1000, easing = FastOutSlowInEasing), label = "ring")
    Column(
        modifier.then(glass(30.dp)).padding(vertical = 18.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(74.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val sw = 7.dp.toPx()
                val tl = Offset(sw / 2, sw / 2)
                val sz = Size(size.width - sw, size.height - sw)
                drawArc(cs.onSurface.copy(alpha = 0.12f), 0f, 360f, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
                rotate(-90f) {
                    drawArc(
                        Brush.sweepGradient(listOf(cs.primary, cs.tertiary, cs.primary)),
                        0f, 360f * prog, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round)
                    )
                }
            }
            Tx(value, 15, FontWeight.Normal)
        }
        Spacer(Modifier.height(10.dp))
        Tx(label, 13, FontWeight.Normal)
        Tx(sub, 10, a = 0.5f, align = TextAlign.Center)
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp)) {
        Tx(label, 16)
        Tx(value, 14, a = 0.55f, modifier = Modifier.weight(1f).padding(start = 16.dp), align = TextAlign.End)
    }
}

@Composable
fun CatCard2(c: Cat, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val app = LocalApp.current
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val n = OPTS.count { it.cat == c.id }
    Column(modifier.bounceClick(onClick).then(glass(30.dp)).heightIn(min = 158.dp).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).then(glass(24.dp)), contentAlignment = Alignment.Center) {
                CatIcon(c.id, Modifier, cs.primary)
            }
            Spacer(Modifier.weight(1f))
            if (n == 0) Badge(app.tr("Pronto", "Soon"), cs.primary)
        }
        Spacer(Modifier.height(22.dp))
        Tx(app.tr(c.es, c.en), 17, FontWeight.Normal)
        Spacer(Modifier.height(4.dp))
        Tx(app.tr(c.dEs, c.dEn), 12, a = 0.55f)
    }
}

@Composable
fun EmptyState(catId: String, text: String) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().then(glass(36.dp)).padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.size(104.dp).then(glass(52.dp)), contentAlignment = Alignment.Center) {
            CatIcon(catId, Modifier.size(46.dp), cs.primary)
        }
        Spacer(Modifier.height(20.dp))
        Tx(text, 15, a = 0.7f, align = TextAlign.Center)
    }
}

@Composable
fun AuroraBackground(d: State<Float>, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val dark = LocalDark.current
    val stars = remember {
        val r = java.util.Random(5)
        List(42) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.5f + r.nextFloat() * 1.2f, r.nextFloat()) }
    }
    val c1 = cs.primary
    val c2 = cs.tertiary
    val c3 = cs.secondary
    val c4 = cs.inversePrimary
    val ink = cs.onSurface
    val a = if (dark) 0.55f else 0.85f
    val bg0 = cs.primaryContainer
    val bg1 = cs.tertiaryContainer
    val base = cs.background
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = d.value
        drawRect(Brush.linearGradient(listOf(bg0.copy(alpha = a), base, bg1.copy(alpha = a))))
        drawRect(Brush.radialGradient(listOf(c1.copy(alpha = 0.45f), Color.Transparent), Offset(w * (0.2f + 0.2f * t), h * 0.15f), w * 0.9f))
        drawRect(Brush.radialGradient(listOf(c2.copy(alpha = 0.40f), Color.Transparent), Offset(w * (0.9f - 0.2f * t), h * 0.55f), w * 0.85f))
        fun orb(cx: Float, cy: Float, r: Float, x1: Color, x2: Color) {
            drawCircle(
                Brush.linearGradient(listOf(x1.copy(alpha = 0.95f), x2.copy(alpha = 0.95f)), Offset(cx - r, cy - r), Offset(cx + r, cy + r)),
                r, Offset(cx, cy)
            )
        }
        orb(w * (0.22f + 0.16f * t), h * (0.17f + 0.03f * t), w * 0.24f, c1, c2)
        orb(w * (0.86f - 0.18f * t), h * (0.44f + 0.05f * t), w * 0.18f, c2, c3)
        orb(w * (0.28f + 0.26f * t), h * (0.80f - 0.05f * t), w * 0.27f, c3, c1)
        rotate(-20f + 30f * t, Offset(w * 0.72f, h * 0.9f)) {
            drawRoundRect(
                Brush.linearGradient(listOf(c4, c2)),
                Offset(w * 0.72f - w * 0.26f, h * 0.9f - w * 0.07f), Size(w * 0.52f, w * 0.14f), CornerRadius(w * 0.07f)
            )
        }
        for (i in 1..3) {
            drawCircle(ink.copy(alpha = 0.07f), w * (0.35f + 0.22f * i), Offset(w * 0.5f, h * 0.5f), style = Stroke(1.dp.toPx()))
        }
        stars.forEach { s ->
            drawCircle(ink.copy(alpha = 0.15f + 0.35f * s[3]), s[2].dp.toPx(), Offset(s[0] * w, s[1] * h))
        }
    }
}

@Composable
fun AppBackground(d: State<Float>, modifier: Modifier = Modifier) {
    val app = LocalApp.current
    val cs = MaterialTheme.colorScheme
    val dark = LocalDark.current
    when (app.bgMode) {
        1 -> VoidBackground(d, modifier)
        2 -> Box(modifier.background(cs.primaryContainer.copy(alpha = if (dark) 0.35f else 0.55f)))
        else -> AuroraBackground(d, modifier)
    }
}
