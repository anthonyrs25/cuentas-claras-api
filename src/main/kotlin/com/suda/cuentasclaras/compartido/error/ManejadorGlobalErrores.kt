package com.suda.cuentasclaras.compartido.error

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.ErrorResponse
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class ManejadorGlobalErrores {

    private val log = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(ExcepcionNegocio::class)
    fun manejarNegocio(ex: ExcepcionNegocio): ResponseEntity<ErrorRespuesta> =
        ResponseEntity.status(ex.estado).body(ErrorRespuesta(ex.codigo, ex.message.orEmpty()))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun manejarValidacion(ex: MethodArgumentNotValidException): ResponseEntity<ErrorRespuesta> {
        val detalles = ex.bindingResult.fieldErrors
            .associate { it.field to (it.defaultMessage ?: "Valor no válido") }
        return ResponseEntity.badRequest()
            .body(ErrorRespuesta("DATOS_INVALIDOS", "Revisa los campos enviados", detalles))
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun manejarCuerpoIlegible(ex: HttpMessageNotReadableException): ResponseEntity<ErrorRespuesta> =
        ResponseEntity.badRequest()
            .body(ErrorRespuesta("CUERPO_INVALIDO", "El cuerpo de la solicitud no tiene un formato válido"))

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun manejarParametroInvalido(ex: MethodArgumentTypeMismatchException): ResponseEntity<ErrorRespuesta> =
        ResponseEntity.badRequest()
            .body(ErrorRespuesta("PARAMETRO_INVALIDO", "El parámetro '${ex.name}' no tiene un formato válido"))

    @ExceptionHandler(AuthenticationException::class)
    fun manejarNoAutenticado(ex: AuthenticationException): ResponseEntity<ErrorRespuesta> =
        ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(ErrorRespuesta("NO_AUTENTICADO", "Debes iniciar sesión o tu sesión ha expirado"))

    @ExceptionHandler(AccessDeniedException::class)
    fun manejarAccesoDenegado(ex: AccessDeniedException): ResponseEntity<ErrorRespuesta> =
        ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(ErrorRespuesta("ACCESO_DENEGADO", "No tienes permiso para realizar esta acción"))

    @ExceptionHandler(Exception::class)
    fun manejarInesperado(ex: Exception): ResponseEntity<ErrorRespuesta> {
        if (ex is ErrorResponse) {
            return ResponseEntity.status(ex.statusCode).body(
                ErrorRespuesta("SOLICITUD_NO_VALIDA", "La solicitud no se pudo procesar (HTTP ${ex.statusCode.value()})"),
            )
        }
        log.error("Error inesperado", ex)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorRespuesta("ERROR_INTERNO", "Ocurrió un error inesperado"))
    }
}