package com.app.jetpack.di

import android.content.Context
import com.app.jetpack.application.MySharePreferences
import com.app.jetpack.remote.ApiNetwork
import com.app.jetpack.remote.interceptor.NetworkConnectionInterceptor
import com.app.jetpack.remote.repository.SignInRepository
import com.app.jetpack.remote.repository.UserRepository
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
    fun provideNetworkConnectionInterceptor(
        @ApplicationContext context: Context
    ): NetworkConnectionInterceptor = NetworkConnectionInterceptor(context)

    @Provides
    @Singleton
    fun provideApiNetwork(
        @ApplicationContext context: Context,
        interceptor: NetworkConnectionInterceptor
    ): ApiNetwork = ApiNetwork(context, interceptor)

    @Provides
    @Singleton
    fun provideUserRepository(apiNetwork: ApiNetwork): SignInRepository = SignInRepository(apiNetwork)
    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): MySharePreferences = MySharePreferences(context)

}