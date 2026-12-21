package com.suda.cuentasclaras.usuarios

import com.suda.cuentasclaras.auditoria.AuditoriaRespuesta
import com.suda.cuentasclaras.auditoria.AuditoriaServicio
import com.suda.cuentasclaras.auth.SesionRespuesta
import com.suda.cuentasclaras.auth.SesionServicio
import com.suda.cuentasclaras.compartido.PaginaRespuesta
import com.suda.cuentasclaras.compartido.seguridad.usuarioId
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/usuarios/yo")
class PerfilControlador(
    private val perfilServicio: PerfilServicio,
    private val sesionServicio: SesionServicio,
    private val auditoriaServicio: AuditoriaServicio,
) {

    @GetMapping
    fun obtenerPerfil(@AuthenticationPrincipal jwt: Jwt): UsuarioRespuesta =
        perfilServicio.obtener(jwt.usuarioId())

    @PutMapping("/clave")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cambiarClave(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody solicitud: SolicitudCambioClave,
        peticion: HttpServletRequest,
    ) {
        perfilServicio.cambiarClave(jwt.usuarioId(), solicitud, peticion.remoteAddr)
    }

    @GetMapping("/sesiones")
    fun listarSesiones(@AuthenticationPrincipal jwt: Jwt): List<SesionRespuesta> =
        sesionServicio.listarActivas(jwt.usuarioId())

    @DeleteMapping("/sesiones/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cerrarSesion(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID) {
        sesionServicio.cerrarSesionPropia(jwt.usuarioId(), id)
    }

    @GetMapping("/actividad")
    fun verActividad(
        @AuthenticationPrincipal jwt: Jwt,
        @PageableDefault(size = 20) paginacion: Pageable,
    ): PaginaRespuesta<AuditoriaRespuesta> =
        auditoriaServicio.actividadDe(jwt.usuarioId(), paginacion)
}