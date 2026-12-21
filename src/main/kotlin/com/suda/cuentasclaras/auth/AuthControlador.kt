package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.usuarios.UsuarioRespuesta
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/auth")
class AuthControlador(
    private val registroServicio: RegistroServicio,
    private val inicioSesionServicio: InicioSesionServicio,
    private val sesionServicio: SesionServicio,
) {

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    fun registrar(@Valid @RequestBody solicitud: SolicitudRegistro): UsuarioRespuesta =
        registroServicio.registrar(solicitud)

    @PostMapping("/inicio-sesion")
    fun iniciarSesion(
        @Valid @RequestBody solicitud: SolicitudInicioSesion,
        peticion: HttpServletRequest,
    ): RespuestaTokens =
        inicioSesionServicio.iniciarSesion(solicitud, peticion.remoteAddr, peticion.getHeader(HttpHeaders.USER_AGENT))

    @PostMapping("/refrescar")
    fun refrescar(
        @Valid @RequestBody solicitud: SolicitudTokenRefresco,
        peticion: HttpServletRequest,
    ): RespuestaTokens =
        sesionServicio.renovar(solicitud.tokenRefresco, peticion.remoteAddr, peticion.getHeader(HttpHeaders.USER_AGENT))

    @PostMapping("/cerrar-sesion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cerrarSesion(@Valid @RequestBody solicitud: SolicitudTokenRefresco, peticion: HttpServletRequest) {
        sesionServicio.cerrar(solicitud.tokenRefresco, peticion.remoteAddr)
    }
}