package com.suda.cuentasclaras.movimientos

import com.suda.cuentasclaras.categorias.Categoria
import com.suda.cuentasclaras.categorias.TipoCategoria
import com.suda.cuentasclaras.compartido.error.ConflictoDeDatos
import com.suda.cuentasclaras.cuentas.Cuenta
import com.suda.cuentasclaras.cuentas.TipoCuenta
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

class MovimientoTest {

    private val usuarioId = UUID.randomUUID()

    private fun gasto() = Movimiento(
        cuenta = Cuenta(usuarioId, "Ahorros", TipoCuenta.AHORROS, BigDecimal.ZERO),
        categoria = Categoria(usuarioId, "Alimentación", TipoCategoria.GASTO),
        monto = BigDecimal("120.50"),
        fecha = LocalDate.of(2027, 1, 10),
        descripcion = "Supermercado",
    )

    @Test
    fun `un movimiento nuevo no esta anulado`() {
        assertFalse(gasto().estaAnulado())
    }

    @Test
    fun `anular registra la fecha de anulacion`() {
        val movimiento = gasto()

        movimiento.anular()

        assertTrue(movimiento.estaAnulado())
        assertNotNull(movimiento.anuladoEn)
    }

    @Test
    fun `un movimiento no se puede anular dos veces`() {
        val movimiento = gasto()
        movimiento.anular()

        assertThrows<ConflictoDeDatos> { movimiento.anular() }
    }
}