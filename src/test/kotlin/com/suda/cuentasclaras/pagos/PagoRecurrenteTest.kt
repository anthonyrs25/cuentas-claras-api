package com.suda.cuentasclaras.pagos

import com.suda.cuentasclaras.categorias.Categoria
import com.suda.cuentasclaras.categorias.TipoCategoria
import com.suda.cuentasclaras.compartido.error.ConflictoDeDatos
import com.suda.cuentasclaras.cuentas.Cuenta
import com.suda.cuentasclaras.cuentas.TipoCuenta
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class PagoRecurrenteTest {

    private val usuarioId = UUID.randomUUID()
    private val fechaInicial = LocalDate.of(2027, 1, 10)

    private fun pagoMensual() = PagoRecurrente(
        cuenta = Cuenta(usuarioId, "Ahorros", TipoCuenta.AHORROS, BigDecimal("100.00")),
        categoria = Categoria(usuarioId, "Internet", TipoCategoria.GASTO),
        nombre = "Internet",
        monto = BigDecimal("25.00"),
        frecuencia = Frecuencia.MENSUAL,
        proximaFecha = fechaInicial,
    )

    @Test
    fun `un pago nuevo nace activo`() {
        assertEquals(EstadoPago.ACTIVO, pagoMensual().estado)
    }

    @Test
    fun `confirmar devuelve la fecha de la cuota y avanza la proxima fecha`() {
        val pago = pagoMensual()

        val fechaCuota = pago.confirmar()

        assertEquals(fechaInicial, fechaCuota)
        assertEquals(LocalDate.of(2027, 2, 10), pago.proximaFecha)
    }

    @Test
    fun `omitir avanza la fecha sin cambiar el estado`() {
        val pago = pagoMensual()

        pago.omitir()

        assertEquals(LocalDate.of(2027, 2, 10), pago.proximaFecha)
        assertEquals(EstadoPago.ACTIVO, pago.estado)
    }

    @Test
    fun `un pago pausado no se puede confirmar`() {
        val pago = pagoMensual()
        pago.pausar()

        assertThrows<ConflictoDeDatos> { pago.confirmar() }
    }

    @Test
    fun `un pago pausado se puede reactivar`() {
        val pago = pagoMensual()
        pago.pausar()

        pago.reactivar()

        assertEquals(EstadoPago.ACTIVO, pago.estado)
    }

    @Test
    fun `no se puede reactivar un pago que ya esta activo`() {
        assertThrows<ConflictoDeDatos> { pagoMensual().reactivar() }
    }

    @Test
    fun `un pago finalizado no admite mas cambios`() {
        val pago = pagoMensual()
        pago.finalizar()

        assertThrows<ConflictoDeDatos> { pago.pausar() }
        assertThrows<ConflictoDeDatos> { pago.finalizar() }
    }
}