package com.suda.cuentasclaras.usuarios

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SolicitudCambioClave(
    @field:NotBlank(message = "La contraseña actual es obligatoria")
    val claveActual: String = "",

    @field:Size(min = 15, max = 64, message = "La nueva contraseña debe tener entre 15 y 64 caracteres")
    val claveNueva: String = "",
)