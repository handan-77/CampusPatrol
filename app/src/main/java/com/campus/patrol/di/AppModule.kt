package com.campus.patrol.di

import android.content.Context
import androidx.room.Room
import com.campus.patrol.data.local.PatrolDatabase
import com.campus.patrol.data.local.UserPrefs
import com.campus.patrol.data.remote.DeviceApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /** 后端基础地址：模拟器 10.0.2.2，真机换局域网 IP（与网络安全白名单一致） */
    private const val BASE_URL = "http://10.0.2.2:8080/"

    @Provides @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .build()

    @Provides @Singleton
    fun provideDeviceApi(json: Json, client: OkHttpClient): DeviceApi =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(DeviceApi::class.java)

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): PatrolDatabase =
        Room.databaseBuilder(ctx, PatrolDatabase::class.java, "patrol.db").build()

    @Provides @Singleton
    fun provideRecordDao(db: PatrolDatabase) = db.recordDao()

    @Provides @Singleton
    fun provideTrackDao(db: PatrolDatabase) = db.trackDao()

    @Provides @Singleton
    fun provideUserPrefs(@ApplicationContext ctx: Context) = UserPrefs(ctx)
}
