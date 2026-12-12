package com.yapp.plus.data.generation

internal interface GenerationDataSource {
    suspend fun fetchGenerations(): GenerationListResponse
}
