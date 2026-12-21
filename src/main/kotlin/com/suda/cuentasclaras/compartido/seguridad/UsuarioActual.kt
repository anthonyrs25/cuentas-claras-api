package com.suda.cuentasclaras.compartido.seguridad

import org.springframework.security.oauth2.jwt.Jwt
import java.util.UUID

fun Jwt.usuarioId(): UUID = UUID.fromString(requireNotNull(subject) { "El token no tiene sujeto" })