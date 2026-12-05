package com.voidglass.app

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

suspend fun grantAllWithRoot(ctx: Context): Boolean {
    val p = ctx.packageName
    return runRoot(
        listOf(
            "pm grant $p android.permission.POST_NOTIFICATIONS",
            "pm grant $p android.permission.WRITE_SECURE_SETTINGS",
            "appops set $p WRITE_SETTINGS allow",
            "appops set $p SYSTEM_ALERT_WINDOW allow",
            "appops set $p MANAGE_EXTERNAL_STORAGE allow",
            "dumpsys deviceidle whitelist +$p"
        ).joinToString("; ")
    )
}

@Composable
fun StepDots(step: Int, total: Int = 3) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.then(glass(18.dp)).padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(total) { i ->
            val w by animateDpAsState(if (i == step) 22.dp else 7.dp, spring(0.7f, 400f), label = "dot")
            Box(
                Modifier.height(7.dp).width(w).clip(CircleShape)
                    .background(if (i == step) cs.primary else cs.onSurface.copy(alpha = 0.3f))
            )
        }
    }
}

@Composable
fun FeatureTile(cat: String, label: String, modifier: Modifier = Modifier) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.then(glass(26.dp)).padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CatIcon(cat, Modifier, cs.primary)
        Spacer(Modifier.height(10.dp))
        Tx(label, 12, FontWeight.Normal, align = TextAlign.Center)
    }
}

@Composable
fun Welcome(onLang: () -> Unit, onNext: () -> Unit) {
    val app = LocalApp.current
    val glass = LocalGlass.current
    var intro by remember { mutableStateOf(true) }
    var hello by remember { mutableStateOf(LANGS[0].hello) }
    LaunchedEffect(Unit) {
        for (l in LANGS) { hello = l.hello; delay(450) }
        intro = false
    }
    LaunchedEffect(app.lang.code) { if (app.lang.code != "es") intro = false }
    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            StepDots(0)
            Spacer(Modifier.weight(1f))
            Box(Modifier.bounceClick(onLang).then(glass(20.dp)).padding(horizontal = 16.dp, vertical = 11.dp)) {
                Tx(app.lang.name, 13, FontWeight.Normal, sp = 0.5f)
            }
        }
        Spacer(Modifier.weight(1f))
        BlackHole(Modifier.size(240.dp))
        Spacer(Modifier.height(6.dp))
        AnimatedContent(
            targetState = if (intro) hello else app.lang.hello,
            transitionSpec = {
                (fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 3 }) togetherWith
                    (fadeOut(tween(250)) + slideOutVertically(tween(250)) { -it / 3 })
            },
            label = "hello"
        ) { Tx(it, 54, FontWeight.Thin, sp = 3f) }
        Spacer(Modifier.height(8.dp))
        AnimatedVisibility(visible = !intro, enter = fadeIn(tween(700)) + slideInVertically(tween(700)) { it / 2 }) {
            Tx(app.tr("Tu Android, a tu manera.", "Your Android, your way."), 16, a = 0.65f, sp = 1f)
        }
        Spacer(Modifier.weight(1f))
        AnimatedVisibility(visible = !intro, enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { it / 3 }) {
            Row(Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureTile("sys", app.tr("Cristal líquido", "Liquid glass"), Modifier.weight(1f))
                FeatureTile("status", app.tr("Control total", "Full control"), Modifier.weight(1f))
                FeatureTile("anim", app.tr("Fluidez", "Fluidity"), Modifier.weight(1f))
            }
        }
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
    val glass = LocalGlass.current
    var local by remember { mutableStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    val items = remember(tick, local, app.root) { permItems(ctx, app.root) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { local++ }
    val ok = items.count { it.ok }
    val prog by animateFloatAsState(ok / items.size.toFloat(), tween(800), label = "pg")

    fun grantAll() {
        scope.launch {
            busy = true
            app.root = checkRoot()
            if (app.root == true) {
                grantAllWithRoot(ctx)
                app.lsposed = checkLsposed()
            }
            busy = false
            local++
        }
    }

    fun act(id: String) {
        if (id == "root" || app.root == true) grantAll()
        else if (id == "notif" && Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        else openPerm(ctx, id)
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        if (onboarding) Row(Modifier.padding(top = 12.dp)) { StepDots(1) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Header(app.tr("Permisos", "Permissions"), app.tr("Lo necesario para que todo funcione.", "What's needed for everything to work."))
            Appear(0) {
                Column {
                    Column(Modifier.fillMaxWidth().then(glass(36.dp)).padding(22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                                Tx(app.tr("Activación automática", "One-tap setup"), 20, FontWeight.Normal)
                                Spacer(Modifier.height(4.dp))
                                Tx(
                                    app.tr(
                                        "Con root, VoidGlass se concede todos los permisos por ti.",
                                        "With root, VoidGlass grants itself every permission."
                                    ), 13, a = 0.6f
                                )
                            }
                            Badge("$ok / ${items.size}", if (ok == items.size) cs.primary else cs.onSurface)
                        }
                        Spacer(Modifier.height(16.dp))
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(cs.onSurface.copy(alpha = 0.12f))) {
                            Box(Modifier.fillMaxHeight().fillMaxWidth(prog).background(cs.primary, CircleShape))
                        }
                        Spacer(Modifier.height(18.dp))
                        Pill(
                            when {
                                ok == items.size -> app.tr("Todo activado ✓", "All enabled ✓")
                                busy -> app.tr("Activando…", "Enabling…")
                                app.root == true -> app.tr("Activar todo con root", "Enable all with root")
                                else -> app.tr("Conceder acceso root", "Grant root access")
                            },
                            Modifier.fillMaxWidth(), ok != items.size
                        ) { if (!busy && ok != items.size) grantAll() }
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
            if (app.root == false) {
                Appear(1) {
                    Column {
                        GCard {
                            Tx(app.tr("Sin root", "No root"), 16, FontWeight.Medium, color = cs.error)
                            Spacer(Modifier.height(4.dp))
                            Tx(
                                app.tr(
                                    "No detecto acceso root. Concédelo en tu gestor de root y vuelve a tocar el botón.",
                                    "Root access not detected. Grant it in your root manager and tap the button again."
                                ), 13, a = 0.7f
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
            items.forEachIndexed { i, p ->
                Appear(i + 2) { Column { PermCard(p) { act(p.id) }; Spacer(Modifier.height(14.dp)) } }
            }
            Appear(items.size + 2) {
                GCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Tx("LSPosed", 17)
                            Spacer(Modifier.height(4.dp))
                            Tx(
                                app.tr(
                                    "Se detecta buscando el módulo en tu gestor de root.",
                                    "Detected by looking for the module in your root manager."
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
        Pill(
            if (onboarding) app.tr("Continuar", "Continue") else app.tr("Listo", "Done"),
            Modifier.fillMaxWidth(), true, onDone
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun CreditRow(initial: String, name: String, project: String, desc: String) {
    val glass = LocalGlass.current
    val cs = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().padding(bottom = 14.dp).then(glass(28.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(48.dp).then(glass(24.dp)), contentAlignment = Alignment.Center) {
            Tx(initial, 20, FontWeight.Light, color = cs.primary)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Tx(name, 17, FontWeight.Normal)
            if (project.isNotEmpty()) Tx(project, 12, a = 0.6f, sp = 0.3f)
            Tx(desc, 12, a = 0.45f)
        }
    }
}

@Composable
fun Credits(last: Boolean, onDone: () -> Unit) {
    val app = LocalApp.current
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        if (last) Row(Modifier.padding(top = 12.dp)) { StepDots(2) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Header(app.tr("Gracias", "Thanks"), app.tr("VoidGlass existe gracias al trabajo de:", "VoidGlass exists thanks to the work of:"))
            Appear(0) {
                CreditRow("K", "Kyant0", "AndroidLiquidGlass",
                    app.tr("El efecto liquid glass de toda esta app", "The liquid glass effect of this whole app"))
            }
            Appear(1) {
                CreditRow("M", "Mahmud0808 (DrDisagree)", "GlassLayer · XMorphClock",
                    app.tr("Liquid glass de sistema y relojes de bloqueo", "System liquid glass and lockscreen clocks"))
            }
            Appear(2) {
                CreditRow("L", "LSPosed", "Xposed",
                    app.tr("La base para modificar el sistema", "The base for modifying the system"))
            }
            Appear(3) {
                CreditRow("L", "LineageOS", "",
                    app.tr("El sistema donde nace todo esto", "The system where all this is born"))
            }
            Appear(4) {
                CreditRow("G", "Material Design", "Google",
                    app.tr("Los colores dinámicos de la interfaz", "The dynamic colors of the interface"))
            }
            Appear(5) {
                Column {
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
            }
        }
        Pill(if (last) app.tr("Entrar", "Enter") else app.tr("Volver", "Back"), Modifier.fillMaxWidth(), true, onDone)
        Spacer(Modifier.height(10.dp))
    }
}
