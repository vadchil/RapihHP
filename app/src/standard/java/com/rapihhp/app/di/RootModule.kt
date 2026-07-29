package com.rapihhp.app.di

import com.rapihhp.app.core.root.RootGateway
import com.rapihhp.app.data.root.StandardRootGateway
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RootModule {
    @Provides
    @Singleton
    fun provideRootGateway(): RootGateway = StandardRootGateway()
}
