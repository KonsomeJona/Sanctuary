package com.takohi.sanctuary.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.takohi.sanctuary.R
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/** Une page d'assistant : une illustration animée, un titre, un texte, et éventuellement un contenu en plus. */
class WizardPage(
    val title: Int,
    val body: Int?,
    val art: @Composable (page: Int) -> Unit,
    val extra: @Composable (page: Int) -> Unit = {},
)

/**
 * Assistant en pages : glisser ou boutons, points de progression animés, « Passer » pour aller à la fin.
 * La page qui sort s'efface et rétrécit un peu, celle qui entre fait l'inverse.
 */
@Composable
fun Wizard(pages: List<WizardPage>, finishLabel: Int, onFinish: () -> Unit, modifier: Modifier = Modifier) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val last = pager.currentPage == pages.size - 1
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.End) {
            if (!last) TextButton({ scope.launch { pager.animateScrollToPage(pages.size - 1) } }) {
                Text(stringResource(R.string.w_skip))
            } else Spacer(Modifier.height(48.dp))
        }
        HorizontalPager(pager, Modifier.weight(1f)) { i ->
            val p = pages[i]
            Column(
                Modifier.fillMaxSize().pageTransition(pager, i).verticalScroll(rememberScrollState())
                    .padding(horizontal = 28.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // La clé = page courante : les apparitions repartent à chaque visite de la page.
                val key = if (pager.currentPage == i) i else -1
                p.art(key)
                Spacer(Modifier.height(22.dp))
                Text(stringResource(p.title), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                p.body?.let {
                    Spacer(Modifier.height(14.dp))
                    Text(stringResource(it), style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(12.dp))
                p.extra(key)
                Spacer(Modifier.height(12.dp))
            }
        }
        Dots(pager, Modifier.align(Alignment.CenterHorizontally), stringResource(R.string.w_step, pager.currentPage + 1, pages.size))
        Row(Modifier.fillMaxWidth().padding(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (pager.currentPage > 0)
                OutlinedButton({ scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }, Modifier.weight(1f)) {
                    Text(stringResource(R.string.w_back))
                }
            if (!last)
                Button({ scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }, Modifier.weight(1f)) {
                    Text(stringResource(R.string.w_next))
                }
            else Button(onFinish, Modifier.weight(1f)) { Text(stringResource(finishLabel)) }
        }
    }
}

private fun Modifier.pageTransition(pager: PagerState, page: Int) = graphicsLayer {
    val off = ((pager.currentPage - page) + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
    alpha = 1f - off * 0.6f
    val s = 1f - off * 0.08f
    scaleX = s; scaleY = s
}

@Composable
private fun Dots(pager: PagerState, modifier: Modifier, label: String) {
    Row(modifier.semantics(mergeDescendants = true) { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(pager.pageCount) { i ->
            val on = i == pager.currentPage
            val w = animateDpAsState(if (on) 22.dp else 8.dp, label = "w").value
            val col = animateColorAsState(if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, label = "c").value
            Box(Modifier.height(8.dp).width(w).clip(CircleShape).background(col))
        }
    }
}

/** Écran d'explication d'un problème : ce qui se passe, pourquoi, que faire, avec des boutons d'action. */
@Composable
fun ProblemScreen(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    error: Boolean,
    title: String,
    what: String,
    why: String?,
    todo: String?,
    tip: String? = null,
    waiting: Boolean = false,
    art: @Composable () -> Unit = {},
    actions: List<Pair<String, () -> Unit>>,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(12.dp))
        ProblemIcon(icon, error, waiting)
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        Text(what, style = MaterialTheme.typography.bodyLarge)
        art()
        why?.let { Section(stringResource(R.string.w_why), it) }
        todo?.let { Section(stringResource(R.string.w_todo), it) }
        tip?.let { Section(stringResource(R.string.w_tip), it) }
        Spacer(Modifier.height(20.dp))
        actions.forEachIndexed { i, (label, go) ->
            if (i == 0) Button(go, Modifier.fillMaxWidth()) { Text(label) }
            else OutlinedButton(go, Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(label) }
        }
    }
}

@Composable
private fun Section(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(top = 16.dp).clip(MaterialTheme.shapes.large)
        .background(MaterialTheme.colorScheme.surfaceVariant).padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
