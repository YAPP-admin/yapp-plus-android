package com.yapp.plus.data.generation

import com.yapp.plus.domain.generation.model.Generation
import kotlinx.serialization.Serializable

@Serializable
internal data class GenerationListResponse(
    val generations: List<GenerationResponse>,
)

@Serializable
internal data class GenerationResponse(
    val generationId: Long,
    val generationNumber: Int,
    val generationName: String,
) {
    fun toDomain(): Generation = Generation(generationId, generationNumber, generationName)
}
