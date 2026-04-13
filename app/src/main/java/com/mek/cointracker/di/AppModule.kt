package com.mek.cointracker.di

import com.google.gson.Gson
import com.mek.cointracker.core.util.Constants
import com.mek.cointracker.data.remote.api.CoinApi
import com.mek.cointracker.data.remote.websocket.CoinSocketDataSource
import com.mek.cointracker.data.repository.CoinRepositoryImpl
import com.mek.cointracker.data.repository.WatchlistRepositoryImpl
import com.mek.cointracker.domain.repository.CoinRepository
import com.mek.cointracker.domain.repository.WatchlistRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideCoinApi(retrofit: Retrofit): CoinApi {
        return retrofit.create(CoinApi::class.java)
    }
    @Provides
    @Singleton
    fun provideWatchlistRepository(): WatchlistRepository {
        return WatchlistRepositoryImpl()
    }

    @Provides
    @Singleton
    fun provideCoinRepository(
        api: CoinApi,
        socketDataSource: CoinSocketDataSource
    ): CoinRepository {
        return CoinRepositoryImpl(api, socketDataSource)
    }
}