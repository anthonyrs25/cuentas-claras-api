package com.suda.cuentasclaras.compartido.seguridad

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "seguridad.jwt")
data class PropiedadesJwt(
    val secreto: String,
    val emisor: String,
    val duracionAcceso: Duration,
    val duracionRefresco: Duration,
) {
    init {
        require(secreto.toByteArray().size >= 32) { "JWT_SECRETO debe tener al menos 32 caracteres" }
    }
}