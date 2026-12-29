package com.suda.cuentasclaras.pagos

import com.suda.cuentasclaras.categorias.TipoCategoria
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

data class PagoRecurrenteRespuesta(
    val id: UUID,
    val nombre: String,
    val monto: BigDecimal,
    val frecuencia: Frecuencia,
    val proximaFecha: LocalDate,
    val estado: EstadoPago,
    val cuentaId: UUID,
    val cuentaNombre: String,
    val categoriaId: UUID,
    val categoriaNombre: String,
    val tipo: TipoCategoria,
)

fun PagoRecurrente.aPagoRespuesta() = PagoRecurrenteRespuesta(
    id = requireNotNull(id),
    nombre = nombre,
    monto = monto,
    frecuencia = frecuencia,
    proximaFecha = proximaFecha,
    estado = estado,
    cuentaId = requireNotNull(cuenta.id),
    cuentaNombre = cuenta.nombre,
    categoriaId = requireNotNull(categoria.id),
    categoriaNombre = categoria.nombre,
    tipo = categoria.tipo,
)