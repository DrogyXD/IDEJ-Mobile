package com.example.idejmobile.data.api

import com.example.idejmobile.data.model.Alumno
import retrofit2.Response
import retrofit2.http.*

interface AlumnoApiService {

    @GET("alumnos")
    suspend fun getAll(): Response<List<Alumno>>

    @GET("alumnos/{id}")
    suspend fun getOne(@Path("id") id: Int): Response<Alumno>

    @POST("alumnos")
    suspend fun create(
        @Body data: Map<String, @JvmSuppressWildcards Any>
    ): Response<Alumno>

    @PUT("alumnos/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body data: Map<String, @JvmSuppressWildcards Any>
    ): Response<Alumno>

    @DELETE("alumnos/{id}")
    suspend fun delete(@Path("id") id: Int): Response<Unit>

    @GET("alumnos/buscar/{matricula}")
    suspend fun buscarPorMatricula(@Path("matricula") matricula: String): Response<Alumno?>
}
