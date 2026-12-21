package com.suda.cuentasclaras.auth

import jakarta.validation.constraints.NotBlank

data class SolicitudTokenRefresco(
    @field:NotBlank(message = "El token de refresco es obligatorio")
    val tokenRefresco: String = "",
)