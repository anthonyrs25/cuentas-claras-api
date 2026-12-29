package com.suda.cuentasclaras.cuentas

import com.suda.cuentasclaras.compartido.seguridad.usuarioId
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/cuentas")
class CuentaControlador(private val cuentaServicio: CuentaServicio) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('cuentas:crear')")
    fun crear(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody solicitud: SolicitudCuenta): CuentaRespuesta =
        cuentaServicio.crear(jwt.usuarioId(), solicitud)

    @GetMapping
    @PreAuthorize("hasAuthority('cuentas:leer')")
    fun listar(@AuthenticationPrincipal jwt: Jwt): List<CuentaRespuesta> =
        cuentaServicio.listar(jwt.usuarioId())

    @GetMapping("/saldo-total")
    @PreAuthorize("hasAuthority('cuentas:leer')")
    fun saldoTotal(@AuthenticationPrincipal jwt: Jwt): SaldoTotalRespuesta =
        cuentaServicio.saldoTotal(jwt.usuarioId())

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('cuentas:leer')")
    fun obtener(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): CuentaRespuesta =
        cuentaServicio.obtener(jwt.usuarioId(), id)

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('cuentas:actualizar')")
    fun actualizar(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody solicitud: SolicitudCuenta,
    ): CuentaRespuesta = cuentaServicio.actualizar(jwt.usuarioId(), id, solicitud)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('cuentas:eliminar')")
    fun eliminar(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID) {
        cuentaServicio.eliminar(jwt.usuarioId(), id)
    }
}