package com.taskflow.data.remote

import com.google.gson.annotations.SerializedName

/** Matches the JSONPlaceholder `/todos` payload. Fields are nullable because Gson ignores Kotlin nullability. */
data class TodoDto(
    @SerializedName("userId")
    val userId: Long?,
    @SerializedName("id")
    val id: Long?,
    @SerializedName("title")
    val title: String?,
    @SerializedName("completed")
    val completed: Boolean?,
)
