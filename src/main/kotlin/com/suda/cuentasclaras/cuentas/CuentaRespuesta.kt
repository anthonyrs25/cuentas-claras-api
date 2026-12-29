package com.suda.cuentasclaras.cuentas

import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID

data class CuentaRespuesta(
    val id: UUID,
    val nombre: String,
    val tipo: TipoCuenta,
    val saldoInicial: BigDecimal,
    val saldoActual: BigDecimal,
    val creadoEn: OffsetDateTime,
)

data class SaldoTotalRespuesta(
    val saldoTotal: BigDecimal,
    val cantidadCuentas: Int,
)

fun Cuenta.aCuentaRespuesta(saldoActual: BigDecimal) =
    CuentaRespuesta(requireNotNull(id), nombre, tipo, saldoInicial, saldoActual, creadoEn)