package com.suda.cuentasclaras.pagos

import com.suda.cuentasclaras.compartido.seguridad.usuarioId
import com.suda.cuentasclaras.movimientos.MovimientoRespuesta
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/pagos-recurrentes")
class PagoRecurrenteControlador(private val pagoServicio: PagoRecurrenteServicio) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('pagos_recurrentes:crear')")
    fun crear(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody solicitud: SolicitudPagoRecurrente,
    ): PagoRecurrenteRespuesta = pagoServicio.crear(jwt.usuarioId(), solicitud)

    @GetMapping
    @PreAuthorize("hasAuthority('pagos_recurrentes:leer')")
    fun listar(@AuthenticationPrincipal jwt: Jwt): List<PagoRecurrenteRespuesta> =
        pagoServicio.listar(jwt.usuarioId())

    @GetMapping("/proximos")
    @PreAuthorize("hasAuthority('pagos_recurrentes:leer')")
    fun proximos(@AuthenticationPrincipal jwt: Jwt): List<PagoRecurrenteRespuesta> =
        pagoServicio.proximos(jwt.usuarioId())

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('pagos_recurrentes:leer')")
    fun obtener(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): PagoRecurrenteRespuesta =
        pagoServicio.obtener(jwt.usuarioId(), id)

    @PostMapping("/{id}/confirmar")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('pagos_recurrentes:actualizar')")
    fun confirmar(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): MovimientoRespuesta =
        pagoServicio.confirmar(jwt.usuarioId(), id)

    @PostMapping("/{id}/omitir")
    @PreAuthorize("hasAuthority('pagos_recurrentes:actualizar')")
    fun omitir(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): PagoRecurrenteRespuesta =
        pagoServicio.omitir(jwt.usuarioId(), id)

    @PostMapping("/{id}/pausar")
    @PreAuthorize("hasAuthority('pagos_recurrentes:actualizar')")
    fun pausar(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): PagoRecurrenteRespuesta =
        pagoServicio.pausar(jwt.usuarioId(), id)

    @PostMapping("/{id}/reactivar")
    @PreAuthorize("hasAuthority('pagos_recurrentes:actualizar')")
    fun reactivar(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): PagoRecurrenteRespuesta =
        pagoServicio.reactivar(jwt.usuarioId(), id)

    @PostMapping("/{id}/finalizar")
    @PreAuthorize("hasAuthority('pagos_recurrentes:actualizar')")
    fun finalizar(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): PagoRecurrenteRespuesta =
        pagoServicio.finalizar(jwt.usuarioId(), id)
}