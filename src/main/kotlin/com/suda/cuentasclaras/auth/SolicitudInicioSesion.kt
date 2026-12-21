package com.suda.cuentasclaras.auth

import jakarta.validation.constraints.NotBlank

data class SolicitudInicioSesion(
    @field:NotBlank(message = "El correo es obligatorio")
    val correo: String = "",

    @field:NotBlank(message = "La contraseña es obligatoria")
    val clave: String = "",
)