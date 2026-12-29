package com.suda.cuentasclaras.cuentas

import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.math.BigDecimal

data class SolicitudCuenta(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(max = 60, message = "El nombre admite hasta 60 caracteres")
    val nombre: String = "",

    @field:NotNull(message = "El tipo de cuenta es obligatorio")
    val tipo: TipoCuenta? = null,

    @field:Digits(integer = 10, fraction = 2, message = "El saldo inicial admite hasta 2 decimales")
    val saldoInicial: BigDecimal = BigDecimal.ZERO,
)