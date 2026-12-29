package com.suda.cuentasclaras.movimientos

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class SolicitudMovimiento(
    @field:NotNull(message = "La cuenta es obligatoria")
    val cuentaId: UUID? = null,

    @field:NotNull(message = "La categoría es obligatoria")
    val categoriaId: UUID? = null,

    @field:NotNull(message = "El monto es obligatorio")
    @field:DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero")
    @field:Digits(integer = 10, fraction = 2, message = "El monto admite hasta 2 decimales")
    val monto: BigDecimal? = null,

    @field:NotNull(message = "La fecha es obligatoria")
    val fecha: LocalDate? = null,

    @field:Size(max = 255, message = "La descripción admite hasta 255 caracteres")
    val descripcion: String? = null,
)