package com.suda.cuentasclaras.auth

import org.springframework.data.jpa.repository.JpaRepository
import java.time.OffsetDateTime
import java.util.UUID

interface TokenRefrescoRepositorio : JpaRepository<TokenRefresco, UUID> {
    fun findByTokenHash(tokenHash: String): TokenRefresco?
    fun findByIdAndUsuarioId(id: UUID, usuarioId: UUID): TokenRefresco?
    fun findByUsuarioIdAndRevocadoEnIsNull(usuarioId: UUID): List<TokenRefresco>
    fun findByUsuarioIdAndRevocadoEnIsNullAndExpiraEnAfterOrderByCreadoEnDesc(
        usuarioId: UUID,
        ahora: OffsetDateTime,
    ): List<TokenRefresco>
}