package com.suda.cuentasclaras.movimientos

import com.suda.cuentasclaras.categorias.Categoria
import com.suda.cuentasclaras.compartido.error.ConflictoDeDatos
import com.suda.cuentasclaras.cuentas.Cuenta
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

@Entity
@Table(name = "movimientos")
class Movimiento(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_id", nullable = false, updatable = false)
    val cuenta: Cuenta,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false, updatable = false)
    val categoria: Categoria,

    @Column(nullable = false, precision = 12, scale = 2, updatable = false)
    val monto: BigDecimal,

    @Column(nullable = false, updatable = false)
    val fecha: LocalDate,

    @Column(length = 255, updatable = false)
    val descripcion: String?,

    @Column(name = "pago_recurrente_id", updatable = false)
    val pagoRecurrenteId: UUID? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(name = "creado_en", nullable = false, updatable = false)
    val creadoEn: OffsetDateTime = OffsetDateTime.now()

    @Column(name = "anulado_en")
    var anuladoEn: OffsetDateTime? = null

    fun estaAnulado(): Boolean = anuladoEn != null

    fun anular() {
        if (estaAnulado()) throw ConflictoDeDatos("El movimiento ya está anulado")
        anuladoEn = OffsetDateTime.now()
    }
}