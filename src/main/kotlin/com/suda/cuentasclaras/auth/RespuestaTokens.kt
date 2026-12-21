package com.suda.cuentasclaras.auth

data class RespuestaTokens(
    val tokenAcceso: String,
    val tipo: String = "Bearer",
    val expiraEn: Long,
)