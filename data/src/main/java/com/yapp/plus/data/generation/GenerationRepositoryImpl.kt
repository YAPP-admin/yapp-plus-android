package com.yapp.plus.data.generation

import com.yapp.plus.core.network.NetworkRequestResult
import com.yapp.plus.core.network.invokeRequest
import com.yapp.plus.domain.generation.model.GenerationFailure
import com.yapp.plus.domain.generation.repository.GenerationRepository
import com.yapp.plus.domain.result.YappResult

internal class GenerationRepositoryImpl(
    private val source: GenerationDataSource,
) : GenerationRepository {
    override suspend fun fetchGenerations() =
        when (val result = invokeRequest { source.fetchGenerations() }) {
            is NetworkRequestResult.Success ->
                YappResult.Success(result.data.generations.map(GenerationResponse::toDomain))
            is NetworkRequestResult.Error -> YappResult.Failure(GenerationFailure.Unavailable)
        }
}
