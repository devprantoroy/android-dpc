package com.emm.dpc.di

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import com.emm.dpc.receiver.EmmDeviceAdminReceiver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDevicePolicyManager(@ApplicationContext context: Context): DevicePolicyManager {
        return context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    }

    @Provides
    @Singleton
    fun provideAdminComponent(@ApplicationContext context: Context): ComponentName {
        return ComponentName(context, EmmDeviceAdminReceiver::class.java)
    }
}
