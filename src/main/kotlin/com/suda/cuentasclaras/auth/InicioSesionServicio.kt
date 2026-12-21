package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.auditoria.AccionAuditoria
import com.suda.cuentasclaras.auditoria.AuditoriaServicio
import com.suda.cuentasclaras.compartido.error.CredencialesInvalidas
import com.suda.cuentasclaras.compartido.error.DemasiadosIntentos
import com.suda.cuentasclaras.usuarios.UsuarioRepositorio
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration

private const val MAXIMO_INTENTOS_FALLIDOS = 5L
private val VENTANA_BLOQUEO: Duration = Duration.ofMinutes(15)

@Service
class InicioSesionServicio(
    private val usuarioRepositorio: UsuarioRepositorio,
    private val codificadorClaves: PasswordEncoder,
    private val sesionServicio: SesionServicio,
    private val auditoriaServicio: AuditoriaServicio,
) {

    private val hashFicticio: String by lazy {
        codificadorClaves.encode("clave-ficticia-para-igualar-tiempos") ?: ""
    }

    @Transactional
    fun iniciarSesion(solicitud: SolicitudInicioSesion, ip: String?, dispositivo: String?): RespuestaTokens {
        val usuario = usuarioRepositorio.findByCorreo(solicitud.correo.trim().lowercase())

        if (usuario == null) {
            codificadorClaves.matches(solicitud.clave, hashFicticio)
            auditoriaServicio.registrar(null, AccionAuditoria.LOGIN_FALLIDO, ip)
            throw CredencialesInvalidas()
        }

        val usuarioId = requireNotNull(usuario.id)
        if (auditoriaServicio.intentosFallidosRecientes(usuarioId, VENTANA_BLOQUEO) >= MAXIMO_INTENTOS_FALLIDOS) {
            throw DemasiadosIntentos()
        }

        if (!codificadorClaves.matches(solicitud.clave, usuario.claveHash) || !usuario.estaActivo()) {
            auditoriaServicio.registrar(usuarioId, AccionAuditoria.LOGIN_FALLIDO, ip)
            throw CredencialesInvalidas()
        }

        auditoriaServicio.registrar(usuarioId, AccionAuditoria.LOGIN, ip)
        return sesionServicio.abrir(usuario, dispositivo)
    }
}