package com.suda.cuentasclaras.auth

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class SolicitudRegistro(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(max = 80, message = "El nombre admite hasta 80 caracteres")
    val nombre: String = "",

    @field:NotBlank(message = "El apellido es obligatorio")
    @field:Size(max = 80, message = "El apellido admite hasta 80 caracteres")
    val apellido: String = "",

    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    @field:Size(max = 254, message = "El correo admite hasta 254 caracteres")
    val correo: String = "",

    @field:Size(min = 15, max = 64, message = "La contraseña debe tener entre 15 y 64 caracteres")
    val clave: String = "",
)