package com.example.idejmobile.data.model

data class ReporteResponse(
    val cargos: List<CargoModel>,
    val pagos: List<PagoModel>,
    val totalCargos: Double,
    val totalAdeudo: Double,
    val totalPagos: Double,
    val labelsMeses: List<String>,
    val dataIngresos: List<Double>,
    val dataAdeudos: List<Double>
)

data class CargoModel(
    val alumno: String?,
    val programa: String?,
    val grupo: String?,
    val monto: Double,
    val fecha: String
)

data class PagoModel(
    val alumno: String?,
    val programa: String?,
    val grupo: String?,
    val monto: Double,
    val fecha: String
)


