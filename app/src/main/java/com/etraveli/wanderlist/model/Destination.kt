package com.etraveli.wanderlist.model

import kotlinx.serialization.Serializable

/**
 * A place you could travel to. A `data class` gives us equals(), hashCode(),
 * toString() and copy() for free.
 *
 * @Serializable lets us turn it into JSON text, which is how we save it in the cache (exercise 7).
 */
@Serializable
data class Destination(
    val iso2: String,
    val name: String,
    val capital: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
) {
    /** Free flag images, no API key needed. */
    val flagUrl: String
        get() = "https://flagcdn.com/w320/${iso2.lowercase()}.png"

    fun describe(): String = "$name - capital $capital ($region)"
}
