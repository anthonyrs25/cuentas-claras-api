package com.suda.cuentasclaras.pagos

import com.suda.cuentasclaras.categorias.Categoria
import com.suda.cuentasclaras.compartido.error.ConflictoDeDatos
import com.suda.cuentasclaras.cuentas.Cuenta
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

enum class Frecuencia {
    SEMANAL, QUINCENAL, MENSUAL;

    fun siguienteFecha(desde: LocalDate): LocalDate = when (this) {
        SEMANAL -> desde.plusWeeks(1)
        QUINCENAL -> desde.plusDays(15)
        MENSUAL -> desde.plusMonths(1)
    }
}

enum class EstadoPago { ACTIVO, PAUSADO, FINALIZADO }

@Entity
@Table(name = "pagos_recurrentes")
class PagoRecurrente(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_id", nullable = false)
    val cuenta: Cuenta,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id", nullable = false)
    val categoria: Categoria,

    @Column(nullable = false, length = 80)
    val nombre: String,

    @Column(nullable = false, precision = 12, scale = 2)
    val monto: BigDecimal,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    val frecuencia: Frecuencia,

    @Column(name = "proxima_fecha", nullable = false)
    var proximaFecha: LocalDate,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    var estado: EstadoPago = EstadoPago.ACTIVO

    fun confirmar(): LocalDate {
        exigirEstado(EstadoPago.ACTIVO, "confirmar")
        val fechaCuota = proximaFecha
        proximaFecha = frecuencia.siguienteFecha(proximaFecha)
        return fechaCuota
    }

    fun omitir() {
        exigirEstado(EstadoPago.ACTIVO, "omitir")
        proximaFecha = frecuencia.siguienteFecha(proximaFecha)
    }

    fun pausar() {
        exigirEstado(EstadoPago.ACTIVO, "pausar")
        estado = EstadoPago.PAUSADO
    }

    fun reactivar() {
        exigirEstado(EstadoPago.PAUSADO, "reactivar")
        estado = EstadoPago.ACTIVO
    }

    fun finalizar() {
        if (estado == EstadoPago.FINALIZADO) throw ConflictoDeDatos("El pago recurrente ya está finalizado")
        estado = EstadoPago.FINALIZADO
    }

    private fun exigirEstado(esperado: EstadoPago, accion: String) {
        if (estado != esperado) throw ConflictoDeDatos("Solo se puede $accion un pago en estado $esperado")
    }
}