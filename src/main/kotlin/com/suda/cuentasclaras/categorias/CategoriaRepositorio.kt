package com.suda.cuentasclaras.categorias

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CategoriaRepositorio : JpaRepository<Categoria, UUID> {
    fun findByIdAndUsuarioId(id: UUID, usuarioId: UUID): Categoria?
    fun findByUsuarioIdOrderByTipoAscNombreAsc(usuarioId: UUID): List<Categoria>
    fun findFirstByUsuarioIdAndNombreIgnoreCaseAndTipo(usuarioId: UUID, nombre: String, tipo: TipoCategoria): Categoria?
}