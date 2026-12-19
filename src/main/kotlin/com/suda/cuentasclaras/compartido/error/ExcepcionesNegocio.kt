package com.suda.cuentasclaras.compartido.error

import org.springframework.http.HttpStatus

sealed class ExcepcionNegocio(
    val estado: HttpStatus,
    val codigo: String,
    mensaje: String,
) : RuntimeException(mensaje)

class RecursoNoEncontrado(mensaje: String = "El recurso solicitado no existe") :
    ExcepcionNegocio(HttpStatus.NOT_FOUND, "RECURSO_NO_ENCONTRADO", mensaje)

class ConflictoDeDatos(mensaje: String) :
    ExcepcionNegocio(HttpStatus.CONFLICT, "CONFLICTO_DE_DATOS", mensaje)

class CredencialesInvalidas :
    ExcepcionNegocio(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", "Correo o contraseña incorrectos")

class DemasiadosIntentos :
    ExcepcionNegocio(
        HttpStatus.TOO_MANY_REQUESTS, "DEMASIADOS_INTENTOS",
        "Demasiados intentos fallidos. Intenta de nuevo en 15 minutos",
    )