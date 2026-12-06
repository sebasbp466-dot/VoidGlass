package com.voidglass.app

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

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

fun findModules(ctx: Context): Pair<String?, String?> {
    val names = try {
        ctx.packageManager.getInstalledPackages(0).map { it.packageName }
    } catch (e: Exception) { emptyList() }
    val g = names.firstOrNull {
        val n = it.lowercase()
        n != ctx.packageName && (n.contains("glasslayer") || (n.contains("glass") && n.contains("layer")))
    }
    val x = names.firstOrNull {
        val n = it.lowercase()
        n.contains("xmorph") || n.contains("morphclock")
    }
    return g to x
}

fun launchPkg(ctx: Context, pkg: String) {
    ctx.packageManager.getLaunchIntentForPackage(pkg)?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(it)
    }
}

fun openUrl(ctx: Context, url: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) { }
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
    Column(modifier.bounceClick(onClick).then(glass(30.dp)).heightIn(min = 150.dp).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).then(glass(24.dp)), contentAlignment = Alignment.Center) {
                CatIcon(c.id, Modifier, cs.primary)
            }
            Spacer(Modifier.weight(1f))
            Badge(app.tr("Pronto", "Soon"), cs.primary)
        }
        Spacer(Modifier.height(20.dp))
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
fun BgSwatch(name: String, brush: Brush, selected: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(Modifier.bounceClick(onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(width = 70.dp, height = 96.dp).clip(shape).background(brush)
                .border(if (selected) 2.5.dp else 1.dp, if (selected) cs.primary else cs.onSurface.copy(alpha = 0.15f), shape)
        )
        Spacer(Modifier.height(8.dp))
        Tx(name, 12, if (selected) FontWeight.Medium else FontWeight.Light, a = if (selected) 1f else 0.65f)
    }
}

private val STARS = run {
    val r = java.util.Random(5)
    List(42) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.5f + r.nextFloat() * 1.2f, r.nextFloat()) }
}

private fun DrawScope.drawStars(ink: Color, maxY: Float) {
    STARS.forEach { s ->
        drawCircle(ink.copy(alpha = 0.15f + 0.35f * s[3]), s[2].dp.toPx(), Offset(s[0] * size.width, s[1] * size.height * maxY))
    }
}

@Composable
fun AuroraBackground(d: State<Float>, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val dark = LocalDark.current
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
        drawStars(ink, 1f)
    }
}

@Composable
fun SunsetBackground(d: State<Float>, modifier: Modifier = Modifier) {
    val dark = LocalDark.current
    val top = if (dark) Color(0xFF1B1035) else Color(0xFFFFE9D6)
    val mid = if (dark) Color(0xFF7B2D6B) else Color(0xFFFFC6DC)
    val bot = if (dark) Color(0xFFF2703F) else Color(0xFFD9C8FF)
    val sun = if (dark) Color(0xFFFFC857) else Color(0xFFFFB085)
    val ink = if (dark) Color.White else Color(0xFF3A2A4D)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = d.value
        drawRect(Brush.verticalGradient(listOf(top, mid, bot)))
        drawStars(ink, 0.45f)
        val c = Offset(w * 0.5f, h * (0.56f + 0.02f * t))
        val r = w * 0.27f
        drawCircle(Brush.verticalGradient(listOf(sun, bot), c.y - r, c.y + r), r, c)
        drawCircle(sun.copy(alpha = 0.25f), r * 1.35f, c, style = Stroke(1.5.dp.toPx()))
        val p1 = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.2f, h * 0.68f, w * 0.4f, h * 0.84f, w * 0.6f, h * 0.76f)
            cubicTo(w * 0.8f, h * 0.7f, w * 0.9f, h * 0.8f, w, h * 0.74f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(p1, top.copy(alpha = 0.55f))
        val p2 = Path().apply {
            moveTo(0f, h * 0.88f)
            cubicTo(w * 0.3f, h * 0.8f, w * 0.55f, h * 0.95f, w, h * 0.86f)
            lineTo(w, h); lineTo(0f, h); close()
        }
        drawPath(p2, top.copy(alpha = 0.9f))
    }
}

@Composable
fun OceanBackground(d: State<Float>, modifier: Modifier = Modifier) {
    val dark = LocalDark.current
    val top = if (dark) Color(0xFF031B34) else Color(0xFFE3F6FF)
    val bot = if (dark) Color(0xFF0E6BA8) else Color(0xFF8FD1F5)
    val wave = if (dark) Color(0xFF4FC3F7) else Color(0xFF0288D1)
    val ink = if (dark) Color.White else Color(0xFF0B3A5B)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = d.value
        drawRect(Brush.verticalGradient(listOf(top, bot)))
        drawCircle(ink.copy(alpha = 0.10f), w * 0.1f, Offset(w * 0.8f, h * (0.2f + 0.05f * t)), style = Stroke(1.5.dp.toPx()))
        drawCircle(ink.copy(alpha = 0.08f), w * 0.05f, Offset(w * 0.2f, h * (0.35f - 0.04f * t)), style = Stroke(1.5.dp.toPx()))
        drawCircle(ink.copy(alpha = 0.10f), w * 0.07f, Offset(w * 0.6f, h * (0.5f + 0.03f * t)), style = Stroke(1.5.dp.toPx()))
        val two = 2f * PI.toFloat()
        for (k in 0..3) {
            val amp = h * (0.018f + 0.006f * k)
            val base = h * (0.55f + 0.1f * k)
            val ph = t * two * (1f + 0.3f * k) + k
            val p = Path()
            p.moveTo(0f, h)
            var x = 0f
            while (x <= w + 12f) {
                p.lineTo(x, base + amp * sin(x / w * two * (1.5f + 0.4f * k) + ph))
                x += 12f
            }
            p.lineTo(w, h)
            p.close()
            drawPath(p, wave.copy(alpha = 0.18f + 0.1f * k))
        }
    }
}

@Composable
fun NeonBackground(d: State<Float>, modifier: Modifier = Modifier) {
    val dark = LocalDark.current
    val base = if (dark) Color(0xFF0A0A1A) else Color(0xFFF1E9FF)
    val pink = if (dark) Color(0xFFFF2E93) else Color(0xFFE0409A)
    val cyan = if (dark) Color(0xFF00E5FF) else Color(0xFF00A6C0)
    val ink = if (dark) Color.White else Color(0xFF2B1B4A)
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = d.value
        drawRect(base)
        drawRect(Brush.radialGradient(listOf(pink.copy(alpha = 0.4f), Color.Transparent), Offset(w * 0.25f, h * 0.2f), w * 0.8f))
        drawRect(Brush.radialGradient(listOf(cyan.copy(alpha = 0.35f), Color.Transparent), Offset(w * 0.85f, h * 0.35f), w * 0.8f))
        drawStars(ink, 0.45f)
        val c = Offset(w * 0.5f, h * 0.3f)
        val r = w * 0.2f
        drawCircle(Brush.verticalGradient(listOf(pink, cyan), c.y - r, c.y + r), r, c)
        drawCircle(ink.copy(alpha = 0.25f), r * 1.25f, c, style = Stroke(1.dp.toPx()))
        val vp = Offset(w * 0.5f, h * 0.5f)
        for (i in -10..10) {
            drawLine(pink.copy(alpha = 0.4f), vp, Offset(w * 0.5f + i * w * 0.18f, h), strokeWidth = 1.dp.toPx())
        }
        for (k in 1..10) {
            val kk = (k - 1 + t) / 10f
            val y = h * 0.5f + h * 0.5f * kk * kk
            drawLine(cyan.copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), strokeWidth = 1.dp.toPx())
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
        3 -> SunsetBackground(d, modifier)
        4 -> OceanBackground(d, modifier)
        5 -> NeonBackground(d, modifier)
        else -> AuroraBackground(d, modifier)
    }
}
