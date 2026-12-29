package com.suda.cuentasclaras.cuentas

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.OffsetDateTime
import java.util.UUID

enum class TipoCuenta { EFECTIVO, DEBITO, AHORROS, TARJETA_CREDITO }

@Entity
@Table(name = "cuentas")
class Cuenta(
    @Column(name = "usuario_id", nullable = false, updatable = false)
    val usuarioId: UUID,

    @Column(nullable = false, length = 60)
    var nombre: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var tipo: TipoCuenta,

    @Column(name = "saldo_inicial", nullable = false, precision = 12, scale = 2)
    var saldoInicial: BigDecimal,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(name = "creado_en", nullable = false, updatable = false)
    val creadoEn: OffsetDateTime = OffsetDateTime.now()
}