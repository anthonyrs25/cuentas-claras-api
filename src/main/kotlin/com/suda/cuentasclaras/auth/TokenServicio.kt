package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.compartido.seguridad.PropiedadesJwt
import com.suda.cuentasclaras.usuarios.Usuario
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class TokenServicio(
    private val codificadorJwt: JwtEncoder,
    private val propiedades: PropiedadesJwt,
) {

    val segundosVigenciaAcceso: Long
        get() = propiedades.duracionAcceso.toSeconds()

    fun generarTokenAcceso(usuario: Usuario): String {
        val ahora = Instant.now()
        val datos = JwtClaimsSet.builder()
            .issuer(propiedades.emisor)
            .subject(requireNotNull(usuario.id).toString())
            .issuedAt(ahora)
            .expiresAt(ahora.plus(propiedades.duracionAcceso))
            .claim("autoridades", autoridadesDe(usuario))
            .build()
        val cabecera = JwsHeader.with(MacAlgorithm.HS256).build()
        return codificadorJwt.encode(JwtEncoderParameters.from(cabecera, datos)).tokenValue
    }

    private fun autoridadesDe(usuario: Usuario): List<String> {
        val roles = usuario.roles.map { "ROLE_${it.nombre}" }
        val permisos = usuario.roles.flatMap { it.permisos }.map { it.comoAutoridad() }
        return (roles + permisos).distinct()
    }
}