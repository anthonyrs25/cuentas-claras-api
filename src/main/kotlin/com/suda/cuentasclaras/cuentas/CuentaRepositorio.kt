package com.suda.cuentasclaras.cuentas

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CuentaRepositorio : JpaRepository<Cuenta, UUID> {
    fun findByIdAndUsuarioId(id: UUID, usuarioId: UUID): Cuenta?
    fun findByUsuarioIdOrderByCreadoEnAsc(usuarioId: UUID): List<Cuenta>
}