package com.takohi.sanctuary.ui.screens

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.takohi.sanctuary.R

/**
 * Tutoriel vidéo rangé dans l'app (res/raw, une version par langue) : il se lit sans Internet,
 * y compris dans le profil Sanctuary où ni navigateur ni YouTube ne sont forcément installés.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TutorialScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    BackHandler(onBack = onBack)
    var failed by remember { mutableStateOf(false) }
    var view by remember { mutableStateOf<VideoView?>(null) }
    DisposableEffect(Unit) { onDispose { view?.stopPlayback() } }
    Scaffold(topBar = {
        TopAppBar(title = { Text(stringResource(R.string.tuto_title)) }, navigationIcon = {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.a11y_back)) }
        })
    }) { pad ->
        Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text(stringResource(R.string.tuto_intro), style = MaterialTheme.typography.bodyMedium)
            if (failed)
                Text(stringResource(R.string.tuto_error), Modifier.padding(top = 16.dp), color = MaterialTheme.colorScheme.error)
            else AndroidView(
                factory = { c ->
                    VideoView(c).apply {
                        val controller = MediaController(c).also { it.setAnchorView(this) }
                        setMediaController(controller)
                        setVideoURI(Uri.parse("android.resource://${c.packageName}/${R.raw.tutorial}"))
                        setOnPreparedListener { start(); controller.show(3000) }
                        setOnErrorListener { _, _, _ -> failed = true; true }
                        view = this
                    }
                },
                modifier = Modifier.padding(top = 16.dp).fillMaxWidth().aspectRatio(540f / 1330f),
            )
        }
    }
}
