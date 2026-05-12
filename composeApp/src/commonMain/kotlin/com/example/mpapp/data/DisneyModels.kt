package com.example.mpapp.data

import kotlinx.serialization.Serializable

@Serializable
data class DisneyCharacter(
    val _id: Int,
    val name: String,
    val imageUrl: String? = null
)

@Serializable
data class DisneyResponse(
    val data: List<DisneyCharacter>
)
