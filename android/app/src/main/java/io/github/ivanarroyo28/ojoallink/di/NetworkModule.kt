package io.github.ivanarroyo28.ojoallink.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.ivanarroyo28.ojoallink.BuildConfig
import io.github.ivanarroyo28.ojoallink.data.remote.OjoAlLinkApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Le enseña a Hilt a crear lo que necesita la red.
 * @Singleton: se crea una sola vez y toda la app usa la misma instancia.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // ignoreUnknownKeys: si la API agrega campos nuevos, la app los ignora en vez de fallar.
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            // El hosting gratis apaga la API si nadie la usa y tarda cerca de un minuto en despertar.
            .readTimeout(90, TimeUnit.SECONDS)
            .build()

    // La dirección de la API viene de BuildConfig, que se arma en app/build.gradle.kts.
    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideOjoAlLinkApi(retrofit: Retrofit): OjoAlLinkApi = retrofit.create(OjoAlLinkApi::class.java)
}
