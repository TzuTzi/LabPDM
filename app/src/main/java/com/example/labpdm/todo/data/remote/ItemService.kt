package com.example.labpdm.todo.data.remote

import com.example.labpdm.todo.data.Todo
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// the list endpoint is paged
data class TodoPage(
    val items: List<Todo>,
    val page: Int,
    val limit: Int,
    val total: Int,
    val hasMore: Boolean
)

interface ItemService {
    @GET("todo/todos")
    suspend fun find(@Query("page") page: Int, @Query("limit") limit: Int): TodoPage

    @GET("todo/todos/{id}")
    suspend fun read(@Path("id") itemId: String): Todo

    @POST("todo/todos")
    suspend fun create(@Body item: Todo): Todo

    @PUT("todo/todos/{id}")
    suspend fun update(@Path("id") itemId: String, @Body item: Todo): Todo
}
