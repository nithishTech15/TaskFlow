package com.taskflow.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface TaskApiService {

    @GET("todos")
    suspend fun getTodos(
        @Query("userId") userId: Int = 1,
        @Query("_limit") limit: Int = 12,
    ): List<TodoDto>
}
