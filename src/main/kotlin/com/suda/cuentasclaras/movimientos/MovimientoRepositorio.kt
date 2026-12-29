package com.suda.cuentasclaras.movimientos

import com.suda.cuentasclaras.categorias.TipoCategoria
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

interface MovimientoRepositorio : JpaRepository<Movimiento, UUID> {

    @Query(
        "select m from Movimiento m join fetch m.cuenta c join fetch m.categoria " +
                "where m.id = :id and c.usuarioId = :usuarioId",
    )
    fun buscarPropio(@Param("id") id: UUID, @Param("usuarioId") usuarioId: UUID): Movimiento?

    @Query(
        value = "select m from Movimiento m join fetch m.cuenta c join fetch m.categoria " +
                "where c.usuarioId = :usuarioId and m.fecha between :desde and :hasta " +
                "order by m.fecha desc, m.creadoEn desc",
        countQuery = "select count(m) from Movimiento m " +
                "where m.cuenta.usuarioId = :usuarioId and m.fecha between :desde and :hasta",
    )
    fun historial(
        @Param("usuarioId") usuarioId: UUID,
        @Param("desde") desde: LocalDate,
        @Param("hasta") hasta: LocalDate,
        paginacion: Pageable,
    ): Page<Movimiento>

    @Query(
        value = "select m from Movimiento m join fetch m.cuenta c join fetch m.categoria " +
                "where c.id = :cuentaId and m.fecha between :desde and :hasta " +
                "order by m.fecha desc, m.creadoEn desc",
        countQuery = "select count(m) from Movimiento m " +
                "where m.cuenta.id = :cuentaId and m.fecha between :desde and :hasta",
    )
    fun historialDeCuenta(
        @Param("cuentaId") cuentaId: UUID,
        @Param("desde") desde: LocalDate,
        @Param("hasta") hasta: LocalDate,
        paginacion: Pageable,
    ): Page<Movimiento>

    @Query(
        "select sum(m.monto) from Movimiento m " +
                "where m.cuenta.id = :cuentaId and m.categoria.tipo = :tipo and m.anuladoEn is null",
    )
    fun sumarPorTipo(@Param("cuentaId") cuentaId: UUID, @Param("tipo") tipo: TipoCategoria): BigDecimal?

    fun existsByCuentaId(cuentaId: UUID): Boolean
    fun existsByCategoriaId(categoriaId: UUID): Boolean
}