package com.lovebutton.app

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.SoundPool
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.AudioAttributes as MediaAudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

@Composable
fun AudioExperience(showSettingsButton: Boolean = true, content: @Composable () -> Unit) {
    val context = LocalContext.current.applicationContext
    val lifecycleOwner = LocalContext.current as LifecycleOwner
    val controller = remember { AudioController(context) }
    var showSettings by remember { mutableStateOf(false) }

    DisposableEffect(controller, lifecycleOwner) {
        AudioEvents.attach(controller)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> controller.resumeForForeground()
                Lifecycle.Event.ON_STOP -> controller.pauseForBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        controller.start()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            AudioEvents.detach(controller)
            controller.release()
        }
    }

    Box {
        content()
        if (showSettingsButton) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 22.dp, end = 64.dp)
                    .zIndex(10f)
                    .width(42.dp)
                    .height(42.dp)
                    .clip(CircleShape)
                    .clickable { showSettings = true },
                contentAlignment = Alignment.Center
            ) {
                Text("♫", color = Color(0xFFD85C87), fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showSettings) {
        AudioSettingsDialog(controller = controller, onDismiss = { showSettings = false })
    }
}

@Composable
private fun AudioSettingsDialog(controller: AudioController, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Музыка и звуки") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Фоновая музыка", modifier = Modifier.weight(1f))
                    Switch(checked = controller.musicEnabled, onCheckedChange = controller::updateMusicEnabled)
                }
                Text("Громкость музыки")
                Slider(value = controller.musicVolume, onValueChange = controller::updateMusicVolume, valueRange = 0f..1f)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Звуковые эффекты", modifier = Modifier.weight(1f))
                    Switch(checked = controller.effectsEnabled, onCheckedChange = controller::updateEffectsEnabled)
                }
                Text("Громкость эффектов")
                Slider(value = controller.effectsVolume, onValueChange = controller::updateEffectsVolume, valueRange = 0f..1f)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Готово") } },
        properties = DialogProperties(usePlatformDefaultWidth = true)
    )
}

object AudioEvents {
    @Volatile private var controller: AudioController? = null
    internal fun attach(value: AudioController) { controller = value }
    internal fun detach(value: AudioController) { if (controller === value) controller = null }
    fun play(effect: String) { controller?.playEffect(effect) }
}

internal class AudioController(context: Context) {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences("love_button_audio", Context.MODE_PRIVATE)
    private val themePreferences: SharedPreferences =
        appContext.getSharedPreferences("love_button_local_data", Context.MODE_PRIVATE)

    var musicEnabled by mutableStateOf(preferences.getBoolean(KEY_MUSIC_ENABLED, true))
        private set
    var effectsEnabled by mutableStateOf(preferences.getBoolean(KEY_EFFECTS_ENABLED, true))
        private set
    var musicVolume by mutableFloatStateOf(preferences.getFloat(KEY_MUSIC_VOLUME, 0.62f).coerceIn(0f, 1f))
        private set
    var effectsVolume by mutableFloatStateOf(preferences.getFloat(KEY_EFFECTS_VOLUME, 0.82f).coerceIn(0f, 1f))
        private set

    private val player: ExoPlayer = ExoPlayer.Builder(appContext).build()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var fadeRunnable: Runnable? = null
    private val soundPool: SoundPool
    private val loadedSounds = mutableMapOf<String, Int>()
    private val readySounds = mutableSetOf<Int>()
    private var activeMusicResource = 0
    private var released = false

    private val preferenceListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == KEY_THEME && musicEnabled) playCurrentTheme()
    }

    init {
        player.setAudioAttributes(
            MediaAudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build(),
            true
        )
        player.setHandleAudioBecomingNoisy(true)
        player.repeatMode = Player.REPEAT_MODE_ONE
        player.volume = musicVolume

        val soundAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        soundPool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(soundAttributes).build()
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) readySounds.add(sampleId)
        }
        // The supplied heart-pulse and wish-reward recordings are reversed in the audio pack.
        // Keep the app's semantic event names stable while loading the matching recordings.
        val soundResources = mapOf(
            "heart_tap" to "heart_tap",
            "heart_pulse" to "jar_reward",
            "favorite_add" to "favorite_add",
            "favorite_remove" to "favorite_remove",
            "wish_add" to "wish_add",
            "wish_complete" to "wish_complete",
            "jar_open" to "jar_open",
            "jar_reward" to "heart_pulse"
        )
        soundResources.forEach { (eventName, resourceName) ->
            val resource = appContext.resources.getIdentifier(resourceName, "raw", appContext.packageName)
            if (resource != 0) loadedSounds[eventName] = soundPool.load(appContext, resource, 1)
        }
        themePreferences.registerOnSharedPreferenceChangeListener(preferenceListener)
    }

    fun start() { if (musicEnabled) playCurrentTheme() }

    fun updateMusicEnabled(enabled: Boolean) {
        musicEnabled = enabled
        preferences.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
        if (enabled) {
            player.volume = 0f
            playCurrentTheme()
        } else {
            fadeTo(0f) {
                player.pause()
                player.volume = musicVolume
            }
        }
    }

    fun updateEffectsEnabled(enabled: Boolean) {
        effectsEnabled = enabled
        preferences.edit().putBoolean(KEY_EFFECTS_ENABLED, enabled).apply()
    }

    fun updateMusicVolume(value: Float) {
        musicVolume = value.coerceIn(0f, 1f)
        preferences.edit().putFloat(KEY_MUSIC_VOLUME, musicVolume).apply()
        fadeRunnable?.let(mainHandler::removeCallbacks)
        fadeRunnable = null
        player.volume = musicVolume
    }

    fun updateEffectsVolume(value: Float) {
        effectsVolume = value.coerceIn(0f, 1f)
        preferences.edit().putFloat(KEY_EFFECTS_VOLUME, effectsVolume).apply()
    }

    fun playEffect(name: String) {
        if (!effectsEnabled || released) return
        val sample = loadedSounds[name] ?: return
        if (sample !in readySounds) return
        soundPool.play(sample, effectsVolume, effectsVolume, 1, 0, 1f)
    }

    fun pauseForBackground() {
        if (released) return
        fadeRunnable?.let(mainHandler::removeCallbacks)
        fadeRunnable = null
        player.pause()
        player.volume = musicVolume
    }

    fun resumeForForeground() {
        if (musicEnabled && !released) playCurrentTheme()
    }

    private fun playCurrentTheme() {
        if (released || !musicEnabled) return
        val theme = themePreferences.getString(KEY_THEME, "ROSE").orEmpty()
        val fileName = when (theme) {
            "NIGHT" -> "music_gothic"
            "PEACH" -> "music_love"
            else -> "music_tender"
        }
        val resource = appContext.resources.getIdentifier(fileName, "raw", appContext.packageName)
        if (resource == 0) return

        if (activeMusicResource != resource && player.isPlaying) {
            fadeTo(0f) {
                loadAndPlay(resource)
                fadeTo(musicVolume)
            }
        } else if (activeMusicResource != resource) {
            loadAndPlay(resource)
            player.volume = 0f
            player.play()
            fadeTo(musicVolume)
        } else if (!player.isPlaying) {
            player.volume = 0f
            player.play()
            fadeTo(musicVolume)
        } else {
            player.play()
        }
    }

    private fun loadAndPlay(resource: Int) {
        activeMusicResource = resource
        player.setMediaItem(
            MediaItem.fromUri(Uri.parse("android.resource://${appContext.packageName}/$resource"))
        )
        player.prepare()
    }

    private fun fadeTo(target: Float, onFinished: (() -> Unit)? = null) {
        fadeRunnable?.let(mainHandler::removeCallbacks)
        val start = player.volume
        var step = 0
        val steps = 8
        val task = object : Runnable {
            override fun run() {
                if (released) return
                step += 1
                val fraction = step.toFloat() / steps
                player.volume = start + (target - start) * fraction
                if (step < steps) {
                    mainHandler.postDelayed(this, 25L)
                } else {
                    fadeRunnable = null
                    onFinished?.invoke()
                }
            }
        }
        fadeRunnable = task
        mainHandler.post(task)
    }

    fun release() {
        if (released) return
        released = true
        themePreferences.unregisterOnSharedPreferenceChangeListener(preferenceListener)
        player.release()
        soundPool.release()
        loadedSounds.clear()
        readySounds.clear()
    }

    private companion object {
        const val KEY_THEME = "selected_theme"
        const val KEY_MUSIC_ENABLED = "music_enabled"
        const val KEY_EFFECTS_ENABLED = "effects_enabled"
        const val KEY_MUSIC_VOLUME = "music_volume"
        const val KEY_EFFECTS_VOLUME = "effects_volume"
    }
}
