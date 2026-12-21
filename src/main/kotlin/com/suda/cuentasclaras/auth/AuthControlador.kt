package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.usuarios.UsuarioRespuesta
import jakarta.validation.Valid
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
) {

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    fun registrar(@Valid @RequestBody solicitud: SolicitudRegistro): UsuarioRespuesta =
        registroServicio.registrar(solicitud)

    @PostMapping("/inicio-sesion")
    fun iniciarSesion(@Valid @RequestBody solicitud: SolicitudInicioSesion): RespuestaTokens =
        inicioSesionServicio.iniciarSesion(solicitud)
}