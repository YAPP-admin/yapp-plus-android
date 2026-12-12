package com.yapp.plus.domain.generation.repository

import com.yapp.plus.domain.generation.model.Generation
import com.yapp.plus.domain.generation.model.GenerationFailure
import com.yapp.plus.domain.result.YappResult

interface GenerationRepository {
    suspend fun fetchGenerations(): YappResult<List<Generation>, GenerationFailure>
}
