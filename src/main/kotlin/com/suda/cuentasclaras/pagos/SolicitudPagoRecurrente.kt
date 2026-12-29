package com.suda.cuentasclaras.pagos

import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class SolicitudPagoRecurrente(
    @field:NotNull(message = "La cuenta es obligatoria")
    val cuentaId: UUID? = null,

    @field:NotNull(message = "La categoría es obligatoria")
    val categoriaId: UUID? = null,

    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(max = 80, message = "El nombre admite hasta 80 caracteres")
    val nombre: String = "",

    @field:NotNull(message = "El monto es obligatorio")
    @field:DecimalMin(value = "0.01", message = "El monto debe ser mayor que cero")
    @field:Digits(integer = 10, fraction = 2, message = "El monto admite hasta 2 decimales")
    val monto: BigDecimal? = null,

    @field:NotNull(message = "La frecuencia es obligatoria (SEMANAL, QUINCENAL o MENSUAL)")
    val frecuencia: Frecuencia? = null,

    @field:NotNull(message = "La próxima fecha es obligatoria")
    val proximaFecha: LocalDate? = null,
)