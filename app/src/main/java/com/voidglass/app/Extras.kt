package com.voidglass.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidSlider

@Composable
fun VoidBackground(d: State<Float>, modifier: Modifier = Modifier) {
    val cs = MaterialTheme.colorScheme
    val dark = LocalDark.current
    val stars = remember {
        val r = java.util.Random(11)
        List(54) { floatArrayOf(r.nextFloat(), r.nextFloat(), 0.5f + r.nextFloat() * 1.4f, r.nextFloat()) }
    }
    val c1 = cs.primary
    val c2 = cs.tertiary
    val c3 = cs.secondary
    val ink = cs.onSurface
    val glowA = if (dark) 0.40f else 0.34f
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = d.value
        drawRect(Brush.radialGradient(listOf(c1.copy(alpha = glowA), Color.Transparent), Offset(w * (0.15f + 0.25f * t), h * 0.14f), w * 0.95f))
        drawRect(Brush.radialGradient(listOf(c2.copy(alpha = glowA), Color.Transparent), Offset(w * (0.95f - 0.25f * t), h * 0.62f), w * 0.9f))
        drawRect(Brush.radialGradient(listOf(c3.copy(alpha = glowA * 0.8f), Color.Transparent), Offset(w * (0.2f + 0.3f * t), h * 0.98f), w * 0.8f))
        val c = Offset(w * 0.76f, h * 0.26f)
        for (i in 1..5) {
            drawCircle(ink.copy(alpha = 0.07f - 0.008f * i), w * (0.14f + 0.12f * i), c, style = Stroke(1.dp.toPx()))
        }
        rotate(-24f + 10f * t, c) {
            drawOval(
                c2.copy(alpha = 0.55f), Offset(c.x - w * 0.34f, c.y - w * 0.07f),
                Size(w * 0.68f, w * 0.14f), style = Stroke(2.dp.toPx())
            )
        }
        drawCircle(Color.Black.copy(alpha = 0.9f), w * 0.085f, c)
        drawCircle(ink.copy(alpha = 0.6f), w * 0.085f, c, style = Stroke(1.5.dp.toPx()))
        stars.forEach { s ->
            drawCircle(ink.copy(alpha = 0.18f + 0.4f * s[3]), s[2].dp.toPx(), Offset(s[0] * w, s[1] * h))
        }
    }
}

@Composable
fun CatIcon(id: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurface) {
    Canvas(modifier.size(28.dp)) {
        val s = size.minDimension
        val sw = 1.8.dp.toPx()
        val st = Stroke(sw, cap = StrokeCap.Round)
        when (id) {
            "sys" -> {
                drawCircle(color, s * 0.38f, style = st)
                drawCircle(color, s * 0.12f)
            }
            "lock" -> {
                drawRoundRect(color, Offset(s * 0.2f, s * 0.45f), Size(s * 0.6f, s * 0.42f), CornerRadius(s * 0.1f), style = st)
                drawArc(color, 180f, 180f, false, Offset(s * 0.33f, s * 0.12f), Size(s * 0.34f, s * 0.6f), style = st)
            }
            "status" -> {
                drawRoundRect(color, Offset(s * 0.08f, s * 0.3f), Size(s * 0.84f, s * 0.4f), CornerRadius(s * 0.14f), style = st)
                drawCircle(color, s * 0.05f, Offset(s * 0.3f, s * 0.5f))
                drawCircle(color, s * 0.05f, Offset(s * 0.5f, s * 0.5f))
                drawCircle(color, s * 0.05f, Offset(s * 0.7f, s * 0.5f))
            }
            "icons" -> {
                for (i in 0..1) for (j in 0..1) {
                    drawRoundRect(
                        color, Offset(s * (0.12f + 0.42f * i), s * (0.12f + 0.42f * j)),
                        Size(s * 0.34f, s * 0.34f), CornerRadius(s * 0.1f), style = st
                    )
                }
            }
            "fonts" -> {
                drawLine(color, Offset(s * 0.14f, s * 0.86f), Offset(s * 0.46f, s * 0.14f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.46f, s * 0.14f), Offset(s * 0.78f, s * 0.86f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.27f, s * 0.62f), Offset(s * 0.65f, s * 0.62f), strokeWidth = sw, cap = StrokeCap.Round)
            }
            else -> {
                val p = Path().apply {
                    moveTo(s * 0.08f, s * 0.6f)
                    cubicTo(s * 0.28f, s * 0.1f, s * 0.5f, s * 0.1f, s * 0.5f, s * 0.5f)
                    cubicTo(s * 0.5f, s * 0.9f, s * 0.72f, s * 0.9f, s * 0.92f, s * 0.4f)
                }
                drawPath(p, color, style = st)
            }
        }
    }
}

@Composable
fun Header(title: String, sub: String? = null) {
    Column(Modifier.padding(top = 20.dp, bottom = 22.dp)) {
        Tx(title, 38, FontWeight.Thin, sp = 1.5f)
        if (sub != null) {
            Spacer(Modifier.height(6.dp))
            Tx(sub, 14, a = 0.55f)
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Tx(text.uppercase(), 11, FontWeight.Medium, a = 0.5f, sp = 3f, modifier = Modifier.padding(start = 6.dp, bottom = 12.dp, top = 8.dp))
}

@Composable
fun StatChip(label: String, state: Boolean?, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val c = when (state) { true -> cs.primary; false -> cs.error; null -> cs.onSurface.copy(alpha = 0.4f) }
    val m = if (onClick != null) modifier.bounceClick(onClick) else modifier
    Row(
        m.then(glass(22.dp)).padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(7.dp).background(c, CircleShape))
        Spacer(Modifier.width(8.dp))
        Tx(label, 12, FontWeight.Normal)
    }
}

@Composable
fun BackPill(onClick: () -> Unit) {
    LiquidButton(onClick = onClick, backdrop = LocalBackdrop.current) {
        Tx("‹", 28, FontWeight.Light)
    }
}

@Composable
fun GSliderRange(value: Float, min: Float, max: Float, onChange: (Float) -> Unit) {
    val cur = rememberUpdatedState(value)
    val cb = rememberUpdatedState(onChange)
    LiquidSlider(
        value = { cur.value },
        onValueChange = { cb.value(it) },
        valueRange = min..max,
        visibilityThreshold = (max - min) / 1000f,
        backdrop = LocalBackdrop.current,
        modifier = Modifier.padding(vertical = 10.dp)
    )
}

@Composable
fun QuickTile(title: String, on: Boolean, sub: String, cat: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(if (on) cs.primary.copy(alpha = 0.22f) else Color.Transparent, label = "tile")
    Column(
        modifier.bounceClick(onClick).then(glass(28.dp)).background(bg, RoundedCornerShape(28.dp)).padding(18.dp)
    ) {
        CatIcon(cat, Modifier, if (on) cs.primary else cs.onSurface.copy(alpha = 0.8f))
        Spacer(Modifier.height(20.dp))
        Tx(title, 16, FontWeight.Normal)
        Spacer(Modifier.height(2.dp))
        Tx(sub, 12, a = 0.55f)
    }
}

@Composable
fun CatCard(c: Cat, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val app = LocalApp.current
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val n = OPTS.count { it.cat == c.id && !it.slider && app.on(it.id) }
    Column(modifier.bounceClick(onClick).then(glass(28.dp)).heightIn(min = 150.dp).padding(20.dp)) {
        CatIcon(c.id, Modifier, if (n > 0) cs.primary else cs.onSurface)
        Spacer(Modifier.height(26.dp))
        Tx(app.tr(c.es, c.en), 17, FontWeight.Normal)
        Spacer(Modifier.height(4.dp))
        Tx(if (n > 0) app.tr("$n activas", "$n on") else app.tr(c.dEs, c.dEn), 12, a = 0.55f)
    }
}

@Composable
fun LookCard(l: Look, active: Boolean, brush: Brush, onClick: () -> Unit) {
    val app = LocalApp.current
    val glass = LocalGlass.current
    Column(Modifier.width(156.dp).bounceClick(onClick).then(glass(28.dp)).padding(10.dp)) {
        Box(Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(20.dp)).background(brush)) {
            Box(
                Modifier.align(Alignment.Center).size(width = 64.dp, height = 24.dp)
                    .clip(CircleShape).background(Color.White.copy(alpha = 0.35f))
            )
            if (active) Tx("✓", 18, FontWeight.Medium, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp), color = Color.White)
        }
        Spacer(Modifier.height(10.dp))
        Tx(app.tr(l.es, l.en), 15, FontWeight.Normal, modifier = Modifier.padding(horizontal = 6.dp))
        Tx(app.tr(l.dEs, l.dEn), 11, a = 0.55f, modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 4.dp))
    }
}
