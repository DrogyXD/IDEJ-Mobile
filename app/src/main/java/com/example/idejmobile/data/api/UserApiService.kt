package com.example.idejmobile.data.api

import com.example.idejmobile.data.model.LoginResponse
import com.example.idejmobile.data.model.User
import retrofit2.Response
import retrofit2.http.*

interface UserApiService {

    @POST("login")
    suspend fun login(
        @Body loginData: Map<String, String>
    ): Response<LoginResponse>


    @GET("usuarios")
    suspend fun getUsers(): Response<List<User>>

    @POST("usuarios")
    suspend fun createUser(@Body user: User): Response<User>

    @PUT("usuarios/{id}")
    suspend fun updateUser(
        @Path("id") id: Int,
        @Body user: User
    ): Response<User>

    @DELETE("usuarios/{id}")
    suspend fun deleteUser(@Path("id") id: Int): Response<Unit>
}
