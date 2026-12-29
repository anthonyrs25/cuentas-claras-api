package com.suda.cuentasclaras.categorias

import java.util.UUID

data class CategoriaRespuesta(
    val id: UUID,
    val nombre: String,
    val tipo: TipoCategoria,
)

fun Categoria.aCategoriaRespuesta() = CategoriaRespuesta(requireNotNull(id), nombre, tipo)