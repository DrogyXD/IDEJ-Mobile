package com.example.idejmobile.data.api

import com.example.idejmobile.data.model.CargoModel
import com.example.idejmobile.data.model.PagoModel
import com.example.idejmobile.data.model.ReporteResponse
import retrofit2.Response
import retrofit2.http.*

interface ReporteApiService {

    // Dashboard financiero general
    @GET("reportes")
    suspend fun getReportes(
        @Query("ciclo_id") cicloId: Int? = null,
        @Query("programa_id") programaId: Int? = null,
        @Query("grupo_id") grupoId: Int? = null,
        @Query("fecha_desde") desde: String? = null,
        @Query("fecha_hasta") hasta: String? = null,
        @Query("estatus_cargo") estatus: String? = null
    ): Response<ReporteResponse>

    // CARGOS POR ALUMNO
    @GET("reportes/cargos/alumno/{matricula}")
    suspend fun buscarCargosPorAlumno(
        @Path("matricula") matricula: String
    ): Response<List<CargoModel>>

    // PAGOS POR ALUMNO
    @GET("reportes/pagos/alumno/{matricula}")
    suspend fun buscarPagosPorAlumno(
        @Path("matricula") matricula: String
    ): Response<List<PagoModel>>

    // ADEUDOS POR ALUMNO
    @GET("reportes/adeudos/alumno/{matricula}")
    suspend fun buscarAdeudosPorAlumno(
        @Path("matricula") matricula: String
    ): Response<List<CargoModel>>

    @GET("reportes/cargos")
    suspend fun getCargos(): Response<List<CargoModel>>

    @GET("reportes/pagos")
    suspend fun getPagos(): Response<List<PagoModel>>

    @GET("reportes/adeudos")
    suspend fun getAdeudos(): Response<List<CargoModel>>

}
