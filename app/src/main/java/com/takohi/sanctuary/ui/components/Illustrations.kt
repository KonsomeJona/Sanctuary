package com.takohi.sanctuary.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * Illustrations animées des assistants. Purement décoratives : le texte à côté dit tout,
 * donc elles sont retirées de la lecture d'écran (clearAndSetSemantics).
 */

/** Fait apparaître les éléments un par un ; repart de zéro quand `key` change (nouvelle page). */
@Composable
private fun rememberStagger(count: Int, stepMs: Long = 160, key: Any = Unit): Int {
    var shown by remember(key) { mutableIntStateOf(0) }
    LaunchedEffect(key) {
        for (i in 1..count) { delay(stepMs); shown = i }
    }
    return shown
}

@Composable
private fun AppDot(icon: ImageVector, visible: Boolean, tint: Color, bg: Color, badge: Boolean) {
    AnimatedVisibility(visible, enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn()) {
        Box(Modifier.size(40.dp)) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(bg), contentAlignment = Alignment.Center) {
                Icon(icon, null, Modifier.size(20.dp), tint = tint)
            }
            if (badge) Box(
                Modifier.align(Alignment.BottomEnd).size(16.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center,
            ) { Icon(Icons.Outlined.Work, null, Modifier.size(10.dp), tint = MaterialTheme.colorScheme.onPrimary) }
        }
    }
}

@Composable
private fun SpaceBox(label: String, icons: List<ImageVector>, shown: Int, offset: Int, sanctuary: Boolean, modifier: Modifier) {
    val c = MaterialTheme.colorScheme
    Column(
        modifier.clip(RoundedCornerShape(20.dp))
            .background(if (sanctuary) c.primaryContainer else c.surfaceVariant).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center,
            color = if (sanctuary) c.onPrimaryContainer else c.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        icons.chunked(2).forEachIndexed { r, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEachIndexed { i, ic ->
                    AppDot(ic, shown > offset + r * 2 + i, if (sanctuary) c.primary else c.secondary, c.surface, sanctuary)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Deux espaces séparés par un mur qui respire, apps qui apparaissent une à une. */
@Composable
fun TwoSpacesArt(personal: String, sanctuary: String, key: Any = Unit) {
    val shown = rememberStagger(8, key = key)
    val pulse by rememberInfiniteTransition(label = "mur").animateFloat(
        0.35f, 1f, infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "a")
    Row(Modifier.fillMaxWidth().height(190.dp).clearAndSetSemantics { },
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        SpaceBox(personal, listOf(Icons.Outlined.Photo, Icons.Outlined.ChatBubbleOutline, Icons.Outlined.MusicNote, Icons.Outlined.Mail),
            shown, 0, false, Modifier.weight(1f).fillMaxHeight())
        Box(Modifier.width(28.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
            Box(Modifier.width(4.dp).fillMaxHeight().alpha(pulse).clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary))
            Box(Modifier.size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Lock, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
        SpaceBox(sanctuary, listOf(Icons.Outlined.ChatBubbleOutline, Icons.Outlined.Mail, Icons.Outlined.Folder, Icons.Outlined.Public),
            shown, 4, true, Modifier.weight(1f).fillMaxHeight())
    }
}

/** Android en socle, deux profils posés dessus, chacun avec sa clé, son stockage, ses comptes ; une donnée rebondit sur le mur. */
@Composable
fun HowItWorksArt(personal: String, sanctuary: String, android: String, key: Any = Unit) {
    val shown = rememberStagger(3, 300, key)
    val c = MaterialTheme.colorScheme
    val t = rememberInfiniteTransition(label = "rebond")
    // Une donnée part du profil personnel, frappe le mur et revient : rien ne passe.
    val x by t.animateFloat(0f, 1f, infiniteRepeatable(keyframes {
        durationMillis = 2400
        0f at 0; 1f at 900 using FastOutSlowInEasing; 1f at 1100; 0f at 2000 using FastOutSlowInEasing; 0f at 2400
    }), label = "x")
    Column(Modifier.fillMaxWidth().height(200.dp).clearAndSetSemantics { }, verticalArrangement = Arrangement.Bottom) {
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(personal to false, sanctuary to true).forEachIndexed { i, (label, s) ->
                AnimatedVisibility(shown > i, Modifier.weight(1f).fillMaxHeight(),
                    enter = slideInVertically { it / 2 } + fadeIn()) {
                    Column(Modifier.clip(RoundedCornerShape(18.dp)).background(if (s) c.primaryContainer else c.surfaceVariant)
                        .padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(Icons.Outlined.Key, Icons.Outlined.Folder, Icons.Outlined.Person).forEach {
                                Icon(it, null, Modifier.size(22.dp), tint = if (s) c.primary else c.secondary)
                            }
                        }
                        if (!s) Box(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                            Box(Modifier.offset(x = (x * 60).dp).size(12.dp).clip(CircleShape)
                                .background(if (x > 0.95f) c.error else c.secondary))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        AnimatedVisibility(shown > 2, enter = slideInVertically { it } + fadeIn()) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.secondaryContainer).padding(10.dp),
                contentAlignment = Alignment.Center) {
                Text(android, style = MaterialTheme.typography.labelLarge, color = c.onSecondaryContainer)
            }
        }
    }
}

/** Liste d'avantages qui se cochent une à une. */
@Composable
fun CheckListArt(items: List<String>, key: Any = Unit) {
    val shown = rememberStagger(items.size, 420, key)
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items.forEachIndexed { i, text ->
            AnimatedVisibility(shown > i, enter = slideInHorizontally { -it / 3 } + fadeIn()) {
                Row(verticalAlignment = Alignment.Top) {
                    val s by animateFloatAsState(if (shown > i) 1f else 0f, spring(Spring.DampingRatioMediumBouncy), label = "c")
                    Icon(Icons.Outlined.CheckCircle, null, Modifier.size(24.dp).scale(s), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text(text, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/** Boucle : les apps sont là, le cadenas se ferme, elles disparaissent, puis tout revient. */
@Composable
fun LockArt() {
    val c = MaterialTheme.colorScheme
    val p by rememberInfiniteTransition(label = "verrou").animateFloat(0f, 1f,
        infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "p")
    // 0-0.3 ouvert, 0.3-0.45 fermeture, 0.45-0.8 verrouillé, 0.8-1 réouverture
    val locked = p in 0.38f..0.85f
    val appsAlpha = when {
        p < 0.3f -> 1f
        p < 0.45f -> 1f - (p - 0.3f) / 0.15f
        p < 0.8f -> 0f
        else -> (p - 0.8f) / 0.2f
    }
    val bounce by animateFloatAsState(if (locked) 1.15f else 1f, spring(Spring.DampingRatioHighBouncy), label = "b")
    Column(Modifier.fillMaxWidth().height(190.dp).clearAndSetSemantics { },
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(Modifier.size(78.dp).scale(bounce).clip(CircleShape).background(if (locked) c.primary else c.primaryContainer),
            contentAlignment = Alignment.Center) {
            Icon(if (locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen, null, Modifier.size(40.dp),
                tint = if (locked) c.onPrimary else c.primary)
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.alpha(appsAlpha).scale(0.85f + 0.15f * appsAlpha), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(Icons.Outlined.ChatBubbleOutline, Icons.Outlined.Mail, Icons.Outlined.Folder, Icons.Outlined.Public).forEach {
                AppDot(it, true, c.primary, c.surfaceVariant, true)
            }
        }
    }
}

/** Quatre raccourcis, mis en avant à tour de rôle. */
@Composable
fun ShortcutsArt(labels: List<String>) {
    val icons = listOf(Icons.Outlined.Tune, Icons.Outlined.TouchApp, Icons.Outlined.Notifications, Icons.Outlined.Timer)
    val step by rememberInfiniteTransition(label = "raccourcis").animateFloat(0f, 4f,
        infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "s")
    val active = step.toInt().coerceIn(0, 3)
    val c = MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth().height(150.dp).clearAndSetSemantics { },
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        icons.forEachIndexed { i, ic ->
            val on = i == active
            val s by animateFloatAsState(if (on) 1.18f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "t$i")
            Column(Modifier.width(76.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(54.dp).scale(s).clip(RoundedCornerShape(16.dp))
                    .background(if (on) c.primary else c.surfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(ic, null, Modifier.size(28.dp), tint = if (on) c.onPrimary else c.onSurfaceVariant)
                }
                Spacer(Modifier.height(8.dp))
                Text(labels[i], style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center,
                    color = if (on) c.primary else c.onSurfaceVariant)
            }
        }
    }
}

/** Trois étapes reliées par une ligne qui se remplit. */
@Composable
fun StepsArt(labels: List<String>) {
    val c = MaterialTheme.colorScheme
    val fill by rememberInfiniteTransition(label = "etapes").animateFloat(0f, 1f,
        infiniteRepeatable(tween(3600, easing = LinearEasing)), label = "f")
    Column(Modifier.fillMaxWidth().clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(0.dp)) {
        labels.forEachIndexed { i, label ->
            val reached = fill * labels.size > i
            val s by animateFloatAsState(if (reached) 1f else 0.8f, spring(Spring.DampingRatioMediumBouncy), label = "e$i")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(34.dp).scale(s).clip(CircleShape).background(if (reached) c.primary else c.surfaceVariant),
                    contentAlignment = Alignment.Center) {
                    Text("${i + 1}", color = if (reached) c.onPrimary else c.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
                Spacer(Modifier.width(14.dp))
                Text(label, style = MaterialTheme.typography.bodyLarge)
            }
            if (i < labels.size - 1) Box(Modifier.padding(start = 16.dp).width(2.dp).height(18.dp)
                .background(if (fill * labels.size > i + 1) c.primary else c.outlineVariant))
        }
    }
}

/** Icône qui secoue la tête une fois à l'arrivée (écrans d'erreur), ou qui tourne doucement (attente). */
@Composable
fun ProblemIcon(icon: ImageVector, error: Boolean, waiting: Boolean = false) {
    val c = MaterialTheme.colorScheme
    var shake by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { if (error) for (i in 1..6) { delay(70); shake = if (i == 6) 0 else if (i % 2 == 0) 1 else -1 } }
    val angle by animateFloatAsState(shake * 12f, tween(70), label = "r")
    val spin by rememberInfiniteTransition(label = "spin").animateFloat(0f, 360f,
        infiniteRepeatable(tween(2400, easing = LinearEasing)), label = "s")
    Box(Modifier.size(88.dp).rotate(if (waiting) spin else angle).clip(CircleShape)
        .background(if (error) c.errorContainer else c.primaryContainer), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(44.dp).rotate(if (waiting) -spin else 0f),
            tint = if (error) c.onErrorContainer else c.primary)
    }
}

/** Grand cercle coché qui s'ouvre en onde (fin de création). */
@Composable
fun SuccessArt() {
    val c = MaterialTheme.colorScheme
    val t = rememberInfiniteTransition(label = "onde")
    // Lus seulement au dessin (graphicsLayer) : l'onde ne recompose pas l'écran à chaque image.
    val r = t.animateFloat(0.6f, 1.4f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing)), label = "r")
    val a = t.animateFloat(0.5f, 0f, infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing)), label = "a")
    var go by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { delay(120); go = 1 }
    val s by animateFloatAsState(go.toFloat(), spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow), label = "s")
    Box(Modifier.fillMaxWidth().height(170.dp).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(120.dp).graphicsLayer { scaleX = r.value; scaleY = r.value; alpha = a.value }
            .clip(CircleShape).background(c.primary))
        Box(Modifier.size(96.dp).scale(s).clip(CircleShape).background(c.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.CheckCircle, null, Modifier.size(56.dp), tint = c.primary)
        }
    }
}

/** Petite icône d'app « Travail » qui clignote doucement, pour montrer où chercher. */
@Composable
fun FindItArt(workTab: String) {
    val c = MaterialTheme.colorScheme
    val glow = rememberInfiniteTransition(label = "glow").animateFloat(1f, 1.12f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "g")
    Column(Modifier.fillMaxWidth().clearAndSetSemantics { }, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.clip(RoundedCornerShape(50)).background(c.surfaceVariant).padding(4.dp)) {
            Box(Modifier.clip(RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text("…", color = c.onSurfaceVariant)
            }
            Box(Modifier.graphicsLayer { scaleX = glow.value; scaleY = glow.value }.clip(RoundedCornerShape(50)).background(c.primary).padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(workTab, color = c.onPrimary, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(14.dp))
        Box(Modifier.graphicsLayer { scaleX = glow.value; scaleY = glow.value }) { AppDot(Icons.Outlined.Lock, true, c.primary, c.primaryContainer, true) }
    }
}

