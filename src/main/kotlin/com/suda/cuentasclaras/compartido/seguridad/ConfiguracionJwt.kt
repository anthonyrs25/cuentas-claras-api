package com.suda.cuentasclaras.compartido.seguridad

import com.nimbusds.jose.jwk.source.ImmutableSecret
import com.nimbusds.jose.proc.SecurityContext
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtValidators
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

@Configuration
class ConfiguracionJwt(private val propiedades: PropiedadesJwt) {

    private val clave: SecretKey = SecretKeySpec(propiedades.secreto.toByteArray(), "HmacSHA256")

    @Bean
    fun codificadorJwt(): JwtEncoder = NimbusJwtEncoder(ImmutableSecret<SecurityContext>(clave))

    @Bean
    fun decodificadorJwt(): JwtDecoder {
        val decodificador = NimbusJwtDecoder.withSecretKey(clave)
            .macAlgorithm(MacAlgorithm.HS256)
            .build()
        decodificador.setJwtValidator(JwtValidators.createDefaultWithIssuer(propiedades.emisor))
        return decodificador
    }
}