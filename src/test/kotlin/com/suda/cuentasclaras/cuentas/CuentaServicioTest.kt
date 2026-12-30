package com.suda.cuentasclaras.cuentas

import com.suda.cuentasclaras.categorias.TipoCategoria
import com.suda.cuentasclaras.compartido.error.RecursoNoEncontrado
import com.suda.cuentasclaras.movimientos.MovimientoRepositorio
import com.suda.cuentasclaras.pagos.PagoRecurrenteRepositorio
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import java.math.BigDecimal
import java.util.UUID

class CuentaServicioTest {

    private val usuarioId = UUID.randomUUID()
    private val cuentaId = UUID.randomUUID()

    private val cuentaRepositorio = mock(CuentaRepositorio::class.java)
    private val movimientoRepositorio = mock(MovimientoRepositorio::class.java)
    private val pagoRepositorio = mock(PagoRecurrenteRepositorio::class.java)

    private val servicio = CuentaServicio(cuentaRepositorio, movimientoRepositorio, pagoRepositorio)

    @Test
    fun `una cuenta ajena o inexistente responde 404`() {
        `when`(cuentaRepositorio.findByIdAndUsuarioId(cuentaId, usuarioId)).thenReturn(null)

        assertThrows<RecursoNoEncontrado> { servicio.obtener(usuarioId, cuentaId) }
    }

    @Test
    fun `el saldo es el inicial mas ingresos menos gastos`() {
        val cuenta = Cuenta(usuarioId, "Ahorros", TipoCuenta.AHORROS, BigDecimal("100.00"))
        cuenta.id = cuentaId
        `when`(cuentaRepositorio.findByIdAndUsuarioId(cuentaId, usuarioId)).thenReturn(cuenta)
        `when`(movimientoRepositorio.sumarPorTipo(cuentaId, TipoCategoria.INGRESO)).thenReturn(BigDecimal("500.00"))
        `when`(movimientoRepositorio.sumarPorTipo(cuentaId, TipoCategoria.GASTO)).thenReturn(BigDecimal("120.50"))

        val respuesta = servicio.obtener(usuarioId, cuentaId)

        assertEquals(BigDecimal("479.50"), respuesta.saldoActual)
    }
}