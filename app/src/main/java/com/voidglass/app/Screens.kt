package com.voidglass.app

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun Welcome(onLang: () -> Unit, onNext: () -> Unit) {
    val app = LocalApp.current
    var intro by remember { mutableStateOf(true) }
    var hello by remember { mutableStateOf(LANGS[0].hello) }
    LaunchedEffect(Unit) {
        for (l in LANGS) { hello = l.hello; delay(550) }
        intro = false
    }
    LaunchedEffect(app.lang.code) { if (app.lang.code != "es") intro = false }
    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Tx(app.lang.name, 14, a = 0.6f, sp = 1f, modifier = Modifier.bounceClick(onLang).padding(10.dp))
        }
        Spacer(Modifier.weight(1f))
        BlackHole(Modifier.size(170.dp))
        Spacer(Modifier.height(24.dp))
        AnimatedContent(
            targetState = if (intro) hello else app.lang.hello,
            transitionSpec = {
                (fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 }) togetherWith
                    (fadeOut(tween(300)) + slideOutVertically(tween(300)) { -it / 3 })
            },
            label = "hello"
        ) { Tx(it, 46, FontWeight.Thin, sp = 2f) }
        Spacer(Modifier.height(8.dp))
        Tx("VoidGlass", 13, a = 0.5f, sp = 5f)
        Spacer(Modifier.weight(1f))
        Pill(app.lang.cont, Modifier.fillMaxWidth(), true, onNext)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun PermCard(p: PermItem, onAct: () -> Unit) {
    val app = LocalApp.current
    val cs = MaterialTheme.colorScheme
    GCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Tx(app.tr(p.es, p.en), 17)
                Spacer(Modifier.height(4.dp))
                Tx(app.tr(p.dEs, p.dEn), 12, a = 0.55f)
            }
            if (p.ok) Badge(app.tr("Activado", "Enabled"), cs.primary)
            else Badge(app.tr("Activar", "Enable"), cs.error, onAct)
        }
    }
}

@Composable
fun PermissionsScreen(tick: Int, onboarding: Boolean, onDone: () -> Unit) {
    val app = LocalApp.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val cs = MaterialTheme.colorScheme
    var local by remember { mutableStateOf(0) }
    val items = remember(tick, local, app.root) { permItems(ctx, app.root) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { local++ }
    val ok = items.count { it.ok }
    val prog by animateFloatAsState(ok / items.size.toFloat(), tween(700), label = "pg")

    fun recheck() {
        scope.launch {
            app.root = checkRoot()
            app.lsposed = if (app.root == true) checkLsposed() else false
            local++
        }
    }

    fun act(id: String) {
        if (id == "root") recheck()
        else if (id == "notif" && Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else openPerm(ctx, id)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(28.dp))
            Tx(app.tr("Permisos", "Permissions"), 36, FontWeight.Thin, sp = 2f)
            Spacer(Modifier.height(6.dp))
            Tx(
                if (ok == items.size) app.tr("Todo listo.", "All set.")
                else app.tr("$ok de ${items.size} listos · faltan ${items.size - ok}", "$ok of ${items.size} ready · ${items.size - ok} missing"),
                14, a = 0.6f
            )
            Spacer(Modifier.height(14.dp))
            Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(cs.onSurface.copy(alpha = 0.12f))) {
                Box(Modifier.fillMaxHeight().fillMaxWidth(prog).background(cs.primary, CircleShape))
            }
            Spacer(Modifier.height(24.dp))
            if (app.root == false) {
                Appear(0) {
                    Column {
                        GCard {
                            Tx(app.tr("Sin root", "No root"), 16, FontWeight.Medium, color = cs.error)
                            Spacer(Modifier.height(4.dp))
                            Tx(
                                app.tr(
                                    "No detecto acceso root. Sin él, casi todas las funciones no podrán aplicarse al sistema.",
                                    "Root access not detected. Without it, most features can't be applied to the system."
                                ), 13, a = 0.7f
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
            items.forEachIndexed { i, p ->
                Appear(i + 1) { Column { PermCard(p) { act(p.id) }; Spacer(Modifier.height(14.dp)) } }
            }
            Appear(items.size + 1) {
                GCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Tx("LSPosed", 17)
                            Spacer(Modifier.height(4.dp))
                            Tx(
                                app.tr(
                                    "Se detecta buscando el módulo en el gestor de root. Puede no detectarse según tu instalación.",
                                    "Detected by looking for the module in your root manager. It may not be detected depending on your setup."
                                ), 12, a = 0.55f
                            )
                        }
                        when (app.lsposed) {
                            true -> Badge(app.tr("Detectado", "Detected"), cs.primary)
                            false -> Badge(app.tr("No detectado", "Not detected"), cs.error)
                            null -> Badge("…", cs.onSurface)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
        Pill(app.tr("Verificar de nuevo", "Check again"), Modifier.fillMaxWidth()) { recheck() }
        Spacer(Modifier.height(10.dp))
        Pill(
            if (onboarding) app.tr("Continuar", "Continue") else app.tr("Listo", "Done"),
            Modifier.fillMaxWidth(), true, onDone
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun CreditRow(name: String, project: String, desc: String) {
    Column(Modifier.padding(bottom = 22.dp)) {
        Tx(name, 19)
        if (project.isNotEmpty()) Tx(project, 13, a = 0.6f, sp = 0.5f)
        Spacer(Modifier.height(2.dp))
        Tx(desc, 13, a = 0.45f)
    }
}

@Composable
fun Credits(last: Boolean, onDone: () -> Unit) {
    val app = LocalApp.current
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(28.dp))
            Tx(app.tr("Gracias", "Thanks"), 36, FontWeight.Thin, sp = 2f)
            Spacer(Modifier.height(6.dp))
            Tx(app.tr("VoidGlass existe gracias al trabajo de:", "VoidGlass exists thanks to the work of:"), 14, a = 0.6f)
            Spacer(Modifier.height(32.dp))
            CreditRow("Kyant0", "AndroidLiquidGlass",
                app.tr("El efecto liquid glass de toda esta app", "The liquid glass effect of this whole app"))
            CreditRow("Mahmud0808 (DrDisagree)", "GlassLayer · XMorphClock",
                app.tr("Liquid glass de sistema y relojes de bloqueo", "System liquid glass and lockscreen clocks"))
            CreditRow("LSPosed", "Xposed",
                app.tr("La base para modificar el sistema", "The base for modifying the system"))
            CreditRow("LineageOS", "",
                app.tr("El sistema donde nace todo esto", "The system where all this is born"))
            CreditRow("Material Design", "Google",
                app.tr("Los colores dinámicos de la interfaz", "The dynamic colors of the interface"))
            Spacer(Modifier.height(6.dp))
            GCard {
                Tx(app.tr("Beta temprana", "Early beta"), 17, FontWeight.Normal, sp = 1f)
                Spacer(Modifier.height(6.dp))
                Tx(
                    app.tr(
                        "Probada solo en Redmi 9 (Lancelot) con LineageOS 24.0, Android 17. En otros dispositivos puede fallar.",
                        "Tested only on Redmi 9 (Lancelot) with LineageOS 24.0, Android 17. It may fail on other devices."
                    ), 13, a = 0.65f
                )
            }
            Spacer(Modifier.height(20.dp))
        }
        Pill(if (last) app.tr("Entrar", "Enter") else app.tr("Volver", "Back"), Modifier.fillMaxWidth(), true, onDone)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun StatusRow(label: String, state: Boolean?, good: String, bad: String, onClick: (() -> Unit)? = null) {
    val cs = MaterialTheme.colorScheme
    val c = when (state) { true -> cs.primary; false -> cs.error; null -> cs.onSurface.copy(alpha = 0.4f) }
    val m = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Row(m.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(c, CircleShape))
        Spacer(Modifier.width(12.dp))
        Tx(label, 16, modifier = Modifier.weight(1f))
        Tx(when (state) { true -> good; false -> bad; null -> "…" }, 14, a = 0.8f, color = c)
    }
}

