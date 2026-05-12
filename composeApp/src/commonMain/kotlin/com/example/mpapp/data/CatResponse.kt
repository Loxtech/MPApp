package com.example.mpapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Datamodel for svaret fra Cat API'et.
// Vi bruger SerialName og valgfrie felter for at håndtere inkonsistens i API'et.
@Serializable
data class CatResponse(
    @SerialName("_id") val _id: String? = null,
    val id: String? = null,
    val mimetype: String? = null,
    val tags: List<String>? = null
) {
    // Returnerer det ID der er tilgængeligt, uanset om API'et bruger 'id' eller '_id'
    val realId: String get() = _id ?: id ?: ""
}
