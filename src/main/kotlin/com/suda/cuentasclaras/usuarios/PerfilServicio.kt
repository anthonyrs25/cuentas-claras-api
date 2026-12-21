package com.suda.cuentasclaras.usuarios

import com.suda.cuentasclaras.auditoria.AccionAuditoria
import com.suda.cuentasclaras.auditoria.AuditoriaServicio
import com.suda.cuentasclaras.auth.SesionServicio
import com.suda.cuentasclaras.compartido.error.ClaveActualIncorrecta
import com.suda.cuentasclaras.compartido.error.RecursoNoEncontrado
import org.springframework.data.repository.findByIdOrNull
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class PerfilServicio(
    private val usuarioRepositorio: UsuarioRepositorio,
    private val codificadorClaves: PasswordEncoder,
    private val sesionServicio: SesionServicio,
    private val auditoriaServicio: AuditoriaServicio,
) {

    @Transactional(readOnly = true)
    fun obtener(usuarioId: UUID): UsuarioRespuesta = buscar(usuarioId).aRespuesta()

    @Transactional
    fun cambiarClave(usuarioId: UUID, solicitud: SolicitudCambioClave, ip: String?) {
        val usuario = buscar(usuarioId)
        if (!codificadorClaves.matches(solicitud.claveActual, usuario.claveHash)) {
            throw ClaveActualIncorrecta()
        }
        usuario.claveHash = codificadorClaves.encode(solicitud.claveNueva)
            ?: error("No se pudo cifrar la contraseña")
        sesionServicio.cerrarTodas(usuarioId)
        auditoriaServicio.registrar(usuarioId, AccionAuditoria.CAMBIO_CLAVE, ip)
    }

    private fun buscar(usuarioId: UUID): Usuario =
        usuarioRepositorio.findByIdOrNull(usuarioId) ?: throw RecursoNoEncontrado("El usuario no existe")
}