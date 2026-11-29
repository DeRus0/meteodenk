package cz.utb.meteodenik.di

import cz.utb.meteodenik.BuildConfig
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SitModul {

    private const val URL_PREDPOVED = "https://api.open-meteo.com/"
    private const val URL_GEOKODOVANI = "https://geocoding-api.open-meteo.com/"

    @Provides
    @Singleton
    fun poskytniJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun poskytniKlienta(): OkHttpClient {
        val logovani = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        return OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(logovani)
            .build()
    }

    @Provides
    @Singleton
    @Named("predpoved")
    fun poskytniRetrofitPredpovedi(klient: OkHttpClient, json: Json): Retrofit =
        vytvorRetrofit(URL_PREDPOVED, klient, json)

    @Provides
    @Singleton
    @Named("geokodovani")
    fun poskytniRetrofitGeokodovani(klient: OkHttpClient, json: Json): Retrofit =
        vytvorRetrofit(URL_GEOKODOVANI, klient, json)

    @Provides
    @Singleton
    fun poskytniMeteoApi(@Named("predpoved") retrofit: Retrofit): MeteoApi =
        retrofit.create(MeteoApi::class.java)

    @Provides
    @Singleton
    fun poskytniGeoApi(@Named("geokodovani") retrofit: Retrofit): GeoApi =
        retrofit.create(GeoApi::class.java)

    private fun vytvorRetrofit(url: String, klient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(url)
            .client(klient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
}
