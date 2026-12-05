package com.voidglass.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.catalog.components.LiquidBottomTabs
import com.kyant.backdrop.catalog.components.LiquidButton
import com.kyant.backdrop.catalog.components.LiquidSlider
import com.kyant.backdrop.catalog.components.LiquidToggle

val LocalBackdrop = staticCompositionLocalOf<Backdrop> { error("no backdrop") }

@Composable
fun Pill(text: String, modifier: Modifier = Modifier, primary: Boolean = false, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    LiquidButton(
        onClick = onClick,
        backdrop = LocalBackdrop.current,
        modifier = modifier,
        tint = if (primary) cs.primary else Color.Unspecified
    ) {
        Tx(text, 16, FontWeight.Medium, sp = 0.5f, color = if (primary) Color.White else cs.onSurface)
    }
}

@Composable
fun GCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val glass = LocalGlass.current
    val m = if (onClick != null) modifier.bounceClick(onClick) else modifier
    Column(m.fillMaxWidth().then(glass(28.dp)).padding(20.dp), content = content)
}

@Composable
fun Badge(text: String, color: Color, onClick: (() -> Unit)? = null) {
    val m = if (onClick != null) Modifier.bounceClick(onClick) else Modifier
    Box(
        m.clip(CircleShape).background(color.copy(alpha = 0.16f)).padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) { Tx(text, 12, FontWeight.Medium, sp = 0.5f, color = color) }
}

@Composable
fun GSwitch(on: Boolean, onChange: (Boolean) -> Unit) {
    val cur = rememberUpdatedState(on)
    val cb = rememberUpdatedState(onChange)
    LiquidToggle(
        selected = { cur.value },
        onSelect = { cb.value(it) },
        backdrop = LocalBackdrop.current
    )
}

@Composable
fun GSlider(value: Float, max: Float, onChange: (Float) -> Unit) {
    val cur = rememberUpdatedState(value)
    val cb = rememberUpdatedState(onChange)
    LiquidSlider(
        value = { cur.value },
        onValueChange = { cb.value(it) },
        valueRange = 0f..max,
        visibilityThreshold = max / 1000f,
        backdrop = LocalBackdrop.current,
        modifier = Modifier.padding(vertical = 10.dp)
    )
}

@Composable
fun GSegmented(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    val idx by animateFloatAsState(selected.toFloat(), spring(0.7f, 420f), label = "seg")
    BoxWithConstraints(Modifier.fillMaxWidth().height(50.dp).then(glass(25.dp))) {
        val w = maxWidth / items.size
        Box(
            Modifier.offset(x = w * idx).width(w).fillMaxHeight().padding(5.dp)
                .clip(CircleShape).background(cs.primary.copy(alpha = 0.2f))
        )
        Row(Modifier.matchParentSize()) {
            items.forEachIndexed { i, s ->
                Box(
                    Modifier.weight(1f).fillMaxHeight().clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null
                    ) { onSelect(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Tx(s, 14, if (i == selected) FontWeight.Normal else FontWeight.Light, a = if (i == selected) 1f else 0.6f)
                }
            }
        }
    }
}

@Composable
fun GTabs(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val cur = rememberUpdatedState(selected)
    val cb = rememberUpdatedState(onSelect)
    LiquidBottomTabs(
        selectedTabIndex = { cur.value },
        onTabSelected = { cb.value(it) },
        backdrop = LocalBackdrop.current,
        tabsCount = items.size,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        items.forEachIndexed { i, s ->
            Box(
                Modifier.weight(1f).fillMaxHeight().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null
                ) { cb.value(i) },
                contentAlignment = Alignment.Center
            ) { Tx(s, 13, FontWeight.Medium, sp = 0.5f) }
        }
    }
}

@Composable
fun Overlay(onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val p by animateFloatAsState(if (shown) 1f else 0f, spring(0.75f, 300f), label = "ov")
    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f * p.coerceIn(0f, 1f))).clickable(
            interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss
        ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.padding(32.dp).fillMaxWidth()
                .graphicsLayer { alpha = p.coerceIn(0f, 1f); scaleX = 0.9f + 0.1f * p; scaleY = 0.9f + 0.1f * p }
                .then(glass(32.dp))
                .background(cs.surface.copy(alpha = 0.6f), RoundedCornerShape(32.dp))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }
        ) { content() }
    }
}
