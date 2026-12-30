package com.suda.cuentasclaras.pagos

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate

class FrecuenciaTest {

    @Test
    fun `semanal avanza siete dias`() {
        assertEquals(LocalDate.of(2027, 1, 8), Frecuencia.SEMANAL.siguienteFecha(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun `quincenal avanza quince dias`() {
        assertEquals(LocalDate.of(2027, 1, 16), Frecuencia.QUINCENAL.siguienteFecha(LocalDate.of(2027, 1, 1)))
    }

    @Test
    fun `mensual respeta el ultimo dia de un mes corto`() {
        // 31 de enero + 1 mes = 28 de febrero, no 3 de marzo
        assertEquals(LocalDate.of(2027, 2, 28), Frecuencia.MENSUAL.siguienteFecha(LocalDate.of(2027, 1, 31)))
    }
}