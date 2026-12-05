package com.voidglass.app

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow

@Composable
fun rememberKyantGlass(backdrop: Backdrop): G {
    val app = LocalApp.current
    val dark = LocalDark.current
    val bl = app.blur
    val ln = app.lens
    val tint = tintFor(dark, app.tint)
    return remember(backdrop, bl, ln, tint, dark) {
        val g: G = { r: Dp ->
            Modifier.drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(r) },
                effects = {
                    vibrancy()
                    blur(bl.coerceAtLeast(0.5f).dp.toPx())
                    lens(ln.coerceAtLeast(1f).dp.toPx(), (ln * 2f).coerceAtLeast(2f).dp.toPx())
                },
                highlight = { Highlight.Default },
                shadow = { Shadow(radius = 10.dp, color = Color.Black.copy(alpha = if (dark) 0.25f else 0.10f)) },
                innerShadow = { InnerShadow(radius = 6.dp, alpha = 0.25f) },
                onDrawSurface = { drawRect(Brush.verticalGradient(listOf(tint.copy(alpha = (tint.alpha * 1.6f).coerceAtMost(1f)), tint.copy(alpha = tint.alpha * 0.6f)))) }
            )
        }
        g
    }
}
