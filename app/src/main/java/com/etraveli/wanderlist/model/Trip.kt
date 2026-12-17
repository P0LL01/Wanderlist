package com.etraveli.wanderlist.model

/** A trip you plan, with the destinations you added to it. */
data class Trip(
    val id: Long,
    val name: String,
    val createdAtMillis: Long,
    val destinations: List<Destination>,
)

/** Your own note about a destination. updatedAtMillis = null: we do not know when it was written. */
data class Note(
    val text: String,
    val updatedAtMillis: Long?,
)
