package cz.utb.meteodenik.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PredpovedDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String = "",
    @SerialName("current_units") val jednotky: JednotkyDto? = null,
    @SerialName("current") val aktualne: AktualneDto
)

@Serializable
data class JednotkyDto(
    @SerialName("temperature_2m") val teplota: String = "°C",
    @SerialName("wind_speed_10m") val vitr: String = "km/h"
)

@Serializable
data class AktualneDto(
    val time: String,
    @SerialName("temperature_2m") val teplota: Double,
    @SerialName("relative_humidity_2m") val vlhkost: Int,
    @SerialName("weather_code") val kodPocasi: Int,
    @SerialName("wind_speed_10m") val vitr: Double
)
