package com.suda.cuentasclaras.movimientos

import com.suda.cuentasclaras.compartido.PaginaRespuesta
import com.suda.cuentasclaras.compartido.seguridad.usuarioId
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.time.LocalDate
import java.util.UUID

@RestController
@RequestMapping("/api/movimientos")
class MovimientoControlador(private val movimientoServicio: MovimientoServicio) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('movimientos:crear')")
    fun registrar(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody solicitud: SolicitudMovimiento): MovimientoRespuesta =
        movimientoServicio.registrar(jwt.usuarioId(), solicitud)

    @GetMapping
    @PreAuthorize("hasAuthority('movimientos:leer')")
    fun historial(
        @AuthenticationPrincipal jwt: Jwt,
        @RequestParam(required = false) cuentaId: UUID?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) desde: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) hasta: LocalDate?,
        @PageableDefault(size = 20) paginacion: Pageable,
    ): PaginaRespuesta<MovimientoRespuesta> =
        movimientoServicio.historial(jwt.usuarioId(), cuentaId, desde, hasta, paginacion)

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('movimientos:leer')")
    fun obtener(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): MovimientoRespuesta =
        movimientoServicio.obtener(jwt.usuarioId(), id)

    @PostMapping("/{id}/anular")
    @PreAuthorize("hasAuthority('movimientos:actualizar')")
    fun anular(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): MovimientoRespuesta =
        movimientoServicio.anular(jwt.usuarioId(), id)
}