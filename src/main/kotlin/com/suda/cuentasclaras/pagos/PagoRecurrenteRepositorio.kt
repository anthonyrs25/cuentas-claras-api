package com.suda.cuentasclaras.pagos

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.LocalDate
import java.util.UUID

interface PagoRecurrenteRepositorio : JpaRepository<PagoRecurrente, UUID> {

    @Query(
        "select p from PagoRecurrente p join fetch p.cuenta c join fetch p.categoria " +
                "where p.id = :id and c.usuarioId = :usuarioId",
    )
    fun buscarPropio(@Param("id") id: UUID, @Param("usuarioId") usuarioId: UUID): PagoRecurrente?

    @Query(
        "select p from PagoRecurrente p join fetch p.cuenta c join fetch p.categoria " +
                "where c.usuarioId = :usuarioId order by p.proximaFecha",
    )
    fun listarDe(@Param("usuarioId") usuarioId: UUID): List<PagoRecurrente>

    @Query(
        "select p from PagoRecurrente p join fetch p.cuenta c join fetch p.categoria " +
                "where c.usuarioId = :usuarioId and p.estado = :estado and p.proximaFecha <= :hasta " +
                "order by p.proximaFecha",
    )
    fun proximos(
        @Param("usuarioId") usuarioId: UUID,
        @Param("estado") estado: EstadoPago,
        @Param("hasta") hasta: LocalDate,
    ): List<PagoRecurrente>

    fun existsByCuentaId(cuentaId: UUID): Boolean
    fun existsByCategoriaId(categoriaId: UUID): Boolean
}