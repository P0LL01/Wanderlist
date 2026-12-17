package com.etraveli.wanderlist.model

import androidx.annotation.StringRes
import com.etraveli.wanderlist.R

import java.util.concurrent.locks.Condition


// WEatherCondition class handles the different destination's conditions
enum class WeatherCondition {
    CLEAR, CLOUDY, FOGGY, RAIN, HEAVY_RAIN, DRIZZLE, OVERCAST,  SNOW, THUNDERSTORM, UNKNOWN
}
data class Weather(
    val temperatureCelsius: Double,
    @param:StringRes val descriptionRes: Int,
    val condition: WeatherCondition = WeatherCondition.UNKNOWN,
)

/**
 * Open-Meteo reports the weather as a "WMO code". This turns the code into words.
 * It returns the id of a string resource, so the screen can show it in the phone's language.
 */
@StringRes
fun weatherDescription(code: Int): Int = when (code) {
    0 -> R.string.weather_clear_sky
    1, 2 -> R.string.weather_partly_cloudy
    3 -> R.string.weather_overcast
    45, 48 -> R.string.weather_fog
    in 51..57 -> R.string.weather_drizzle
    in 61..67 -> R.string.weather_rain
    in 71..77 -> R.string.weather_snow
    in 80..82 -> R.string.weather_rain_showers
    in 95..99 -> R.string.weather_thunderstorm
    else -> R.string.weather_unknown
}
fun weatherCondition(code: Int): WeatherCondition = when (code) {
    0 -> WeatherCondition.CLEAR
    1, 2 -> WeatherCondition.CLOUDY
    3 -> WeatherCondition.OVERCAST
    45, 48 -> WeatherCondition.FOGGY
    in 51..57 -> WeatherCondition.DRIZZLE
    in 61..67 -> WeatherCondition.RAIN
    in 71..77 -> WeatherCondition.SNOW
    in 80..82 -> WeatherCondition.HEAVY_RAIN
    in 95..99 -> WeatherCondition.THUNDERSTORM
    else -> WeatherCondition.UNKNOWN
}
