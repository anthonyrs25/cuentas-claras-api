package com.suda.cuentasclaras.movimientos

import com.suda.cuentasclaras.categorias.TipoCategoria
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

data class MovimientoRespuesta(
    val id: UUID,
    val cuentaId: UUID,
    val cuentaNombre: String,
    val categoriaId: UUID,
    val categoriaNombre: String,
    val tipo: TipoCategoria,
    val monto: BigDecimal,
    val fecha: LocalDate,
    val descripcion: String?,
    val pagoRecurrenteId: UUID?,
    val anulado: Boolean,
    val anuladoEn: OffsetDateTime?,
    val creadoEn: OffsetDateTime,
)

fun Movimiento.aMovimientoRespuesta() = MovimientoRespuesta(
    id = requireNotNull(id),
    cuentaId = requireNotNull(cuenta.id),
    cuentaNombre = cuenta.nombre,
    categoriaId = requireNotNull(categoria.id),
    categoriaNombre = categoria.nombre,
    tipo = categoria.tipo,
    monto = monto,
    fecha = fecha,
    descripcion = descripcion,
    pagoRecurrenteId = pagoRecurrenteId,
    anulado = estaAnulado(),
    anuladoEn = anuladoEn,
    creadoEn = creadoEn,
)