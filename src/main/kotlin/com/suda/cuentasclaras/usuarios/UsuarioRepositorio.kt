package com.suda.cuentasclaras.usuarios

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UsuarioRepositorio : JpaRepository<Usuario, UUID> {
    fun findByCorreo(correo: String): Usuario?
    fun existsByCorreo(correo: String): Boolean
}