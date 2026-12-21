package com.suda.cuentasclaras.compartido

import org.springframework.data.domain.Page

data class PaginaRespuesta<T>(
    val contenido: List<T>,
    val pagina: Int,
    val tamanio: Int,
    val totalElementos: Long,
    val totalPaginas: Int,
)

fun <E : Any, T> Page<E>.aPagina(convertir: (E) -> T): PaginaRespuesta<T> =
    PaginaRespuesta(content.map(convertir), number, size, totalElements, totalPages)