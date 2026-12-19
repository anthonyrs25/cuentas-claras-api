package com.suda.cuentasclaras.roles

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface RolRepositorio : JpaRepository<Rol, UUID> {
    fun findByNombre(nombre: String): Rol?
}