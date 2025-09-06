package com.hanifnugraha.smartremoteac.di

import android.content.Context
import androidx.bluetooth.BluetoothLe
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BluetoothModule {

    @Provides
    @Singleton
    fun provideBluetoothLe(@ApplicationContext context: Context): BluetoothLe {
        return BluetoothLe(context)
    }
}