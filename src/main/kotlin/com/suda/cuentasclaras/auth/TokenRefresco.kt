package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.usuarios.Usuario
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "tokens_refresco")
class TokenRefresco(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    val usuario: Usuario,

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    val tokenHash: String,

    @Column(length = 255)
    val dispositivo: String?,

    @Column(name = "expira_en", nullable = false)
    val expiraEn: OffsetDateTime,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(name = "revocado_en")
    var revocadoEn: OffsetDateTime? = null

    @Column(name = "creado_en", nullable = false, updatable = false)
    val creadoEn: OffsetDateTime = OffsetDateTime.now()

    fun estaVigente(): Boolean = revocadoEn == null && expiraEn.isAfter(OffsetDateTime.now())

    fun revocar() {
        if (revocadoEn == null) revocadoEn = OffsetDateTime.now()
    }
}