package com.dialcadev.dialcash.features.voice.data.speech

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import com.dialcadev.dialcash.features.voice.domain.engines.SpeechAvailability
import com.dialcadev.dialcash.features.voice.domain.engines.SpeechError
import com.dialcadev.dialcash.features.voice.domain.engines.SpeechRecognitionEvent
import com.dialcadev.dialcash.features.voice.domain.engines.SpeechToTextEngine
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.sync.Mutex

@Singleton
class AndroidOnDeviceSpeechEngine @Inject constructor(
    @ApplicationContext private val context: Context
) : SpeechToTextEngine {

    private val sessionMutex = Mutex()

    override fun availability(): SpeechAvailability {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        val onDeviceAvailable =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) SpeechRecognizer.isOnDeviceRecognitionAvailable(context) else false

        return SpeechAvailabilityPolicy.evaluate(
            sdkInt = Build.VERSION.SDK_INT,
            hasAudioPermission = hasPermission,
            onDeviceAvailable = onDeviceAvailable
        )
    }

    override fun listen(
        locale: Locale
    ): Flow<SpeechRecognitionEvent> = callbackFlow {
        val channel = this
        if (!sessionMutex.tryLock()) {
            channel.trySend(
                SpeechRecognitionEvent.Error(
                    SpeechError.RECOGNIZER_BUSY
                )
            )
            channel.close()
            return@callbackFlow
        }
        when (availability()) {
            SpeechAvailability.Available -> Unit
            SpeechAvailability.UnsupportedApi -> {
                channel.trySend(
                    SpeechRecognitionEvent.Error(
                        SpeechError.RECOGNIZER_UNAVAILABLE
                    )
                )
                channel.close()
                return@callbackFlow
            }

            SpeechAvailability.PermissionRequired -> {
                channel.trySend(
                    SpeechRecognitionEvent.Error(
                        SpeechError.PERMISSION_DENIED
                    )
                )
                channel.close()
                return@callbackFlow
            }

            SpeechAvailability.OnDeviceServiceUnavailable -> {
                channel.trySend(
                    SpeechRecognitionEvent.Error(
                        SpeechError.RECOGNIZER_UNAVAILABLE
                    )
                )
                channel.close()
                return@callbackFlow
            }
        }
        val mainHandler = Handler(Looper.getMainLooper())
        var recognizer: SpeechRecognizer? = null
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) = Unit
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
            override fun onPartialResults(partialResults: Bundle?) {
                val text = extractText(partialResults) ?: return
                channel.trySend(
                    SpeechRecognitionEvent.PartialResult(text)
                )
            }

            override fun onResults(results: Bundle?) {
                val text = extractText(results)
                if (text.isNullOrBlank()) {
                    channel.trySend(
                        SpeechRecognitionEvent.Error(
                            SpeechError.NO_MATCH
                        )
                    )
                } else {
                    channel.trySend(
                        SpeechRecognitionEvent.FinalResult(text)
                    )
                }
                channel.close()
            }

            override fun onError(error: Int) {
                channel.trySend(
                    SpeechRecognitionEvent.Error(
                        mapError(error)
                    )
                )
                channel.close()
            }
        }
        mainHandler.post {
            try {
                val instance = createRecognizer()
                recognizer = instance
                instance.setRecognitionListener(listener)
                instance.startListening(
                    createRecognitionIntent(locale)
                )
            } catch (exception: SecurityException) {
                channel.trySend(
                    SpeechRecognitionEvent.Error(
                        SpeechError.PERMISSION_DENIED
                    )
                )
                channel.close()
            } catch (exception: Exception) {
                channel.trySend(
                    SpeechRecognitionEvent.Error(
                        SpeechError.RECOGNIZER_UNAVAILABLE
                    )
                )
                channel.close()
            }
        }
        awaitClose {
            mainHandler.post {
                try {
                    recognizer?.let { activeRecognizer ->
                        activeRecognizer.cancel()
                        activeRecognizer.destroy()
                    }
                } finally {
                    sessionMutex.unlock()
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private fun createRecognizer(): SpeechRecognizer {
        return SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
    }

    private fun createRecognitionIntent(locale: Locale): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                locale.toLanguageTag()
            )
            putExtra(
                RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                true
            )
            putExtra(
                RecognizerIntent.EXTRA_MAX_RESULTS,
                1
            )
            putExtra(
                RecognizerIntent.EXTRA_PREFER_OFFLINE,
                true
            )
        }
    }

    private fun extractText(bundle: Bundle?): String? {
        return bundle
            ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun mapError(error: Int): SpeechError {
        return when (error) {
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                SpeechError.PERMISSION_DENIED

            SpeechRecognizer.ERROR_NO_MATCH ->
                SpeechError.NO_MATCH

            SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                SpeechError.SPEECH_TIMEOUT

            SpeechRecognizer.ERROR_RECOGNIZER_BUSY ->
                SpeechError.RECOGNIZER_BUSY

            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
            SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
                SpeechError.LANGUAGE_UNAVAILABLE

            SpeechRecognizer.ERROR_CLIENT ->
                SpeechError.CLIENT_ERROR

            else ->
                SpeechError.UNKNOWN
        }
    }
}
