package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.compartido.error.CredencialesInvalidas
import com.suda.cuentasclaras.usuarios.UsuarioRepositorio
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class InicioSesionServicio(
    private val usuarioRepositorio: UsuarioRepositorio,
    private val codificadorClaves: PasswordEncoder,
    private val tokenServicio: TokenServicio,
) {

    private val hashFicticio: String by lazy {
        codificadorClaves.encode("clave-ficticia-para-igualar-tiempos") ?: ""
    }

    @Transactional(readOnly = true)
    fun iniciarSesion(solicitud: SolicitudInicioSesion): RespuestaTokens {
        val usuario = usuarioRepositorio.findByCorreo(solicitud.correo.trim().lowercase())

        if (usuario == null) {
            codificadorClaves.matches(solicitud.clave, hashFicticio)
            throw CredencialesInvalidas()
        }
        if (!codificadorClaves.matches(solicitud.clave, usuario.claveHash) || !usuario.estaActivo()) {
            throw CredencialesInvalidas()
        }

        return RespuestaTokens(
            tokenAcceso = tokenServicio.generarTokenAcceso(usuario),
            expiraEn = tokenServicio.segundosVigenciaAcceso,
        )
    }
}