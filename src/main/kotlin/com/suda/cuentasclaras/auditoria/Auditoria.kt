package com.suda.cuentasclaras.auditoria

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.UUID

enum class AccionAuditoria { LOGIN, LOGOUT, LOGIN_FALLIDO, REFRESCO, CAMBIO_CLAVE, BLOQUEO }

@Entity
@Table(name = "auditorias")
class Auditoria(
    @Column(name = "usuario_id")
    val usuarioId: UUID?,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    val accion: AccionAuditoria,

    @Column(length = 45)
    val ip: String?,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(nullable = false, updatable = false)
    val fecha: OffsetDateTime = OffsetDateTime.now()
}