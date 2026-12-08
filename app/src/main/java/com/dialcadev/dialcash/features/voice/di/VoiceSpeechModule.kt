package com.dialcadev.dialcash.features.voice.di

import com.dialcadev.dialcash.features.voice.data.speech.AndroidOnDeviceSpeechEngine
import com.dialcadev.dialcash.features.voice.domain.engines.SpeechToTextEngine
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class VoiceSpeechModule {
    @Binds
    @Singleton
    abstract fun bindSpeechToTextEngine(
        implementation: AndroidOnDeviceSpeechEngine
    ): SpeechToTextEngine
}