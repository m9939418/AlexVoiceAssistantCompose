package com.alex.yang.alexvoiceassistantcompose.core.di

import android.content.Context
import com.alex.yang.alexvoiceassistantcompose.core.stt.Speech2TextManager
import com.alex.yang.alexvoiceassistantcompose.core.tts.TextToSpeechManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/6.
 *
 *
 */
@Module
@InstallIn(SingletonComponent::class)
object VoiceModule {
    @Provides
    @Singleton
    fun provideSpeech2TextManager(@ApplicationContext context: Context) =
        Speech2TextManager(context)

    @Provides
    @Singleton
    fun provideText2Speech(@ApplicationContext context: Context) =
        TextToSpeechManager(context)
}