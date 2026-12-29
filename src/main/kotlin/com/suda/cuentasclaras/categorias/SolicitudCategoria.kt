package com.suda.cuentasclaras.categorias

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class SolicitudCategoria(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(max = 60, message = "El nombre admite hasta 60 caracteres")
    val nombre: String = "",

    @field:NotNull(message = "El tipo es obligatorio (INGRESO o GASTO)")
    val tipo: TipoCategoria? = null,
)