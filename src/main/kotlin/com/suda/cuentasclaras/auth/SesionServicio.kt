package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.auditoria.AccionAuditoria
import com.suda.cuentasclaras.auditoria.AuditoriaServicio
import com.suda.cuentasclaras.compartido.error.RecursoNoEncontrado
import com.suda.cuentasclaras.compartido.error.TokenRefrescoInvalido
import com.suda.cuentasclaras.compartido.seguridad.PropiedadesJwt
import com.suda.cuentasclaras.usuarios.Usuario
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.OffsetDateTime
import java.util.Base64
import java.util.HexFormat
import java.util.UUID

@Service
class SesionServicio(
    private val tokenRefrescoRepositorio: TokenRefrescoRepositorio,
    private val tokenServicio: TokenServicio,
    private val auditoriaServicio: AuditoriaServicio,
    private val propiedades: PropiedadesJwt,
) {

    private val aleatorio = SecureRandom()

    @Transactional
    fun abrir(usuario: Usuario, dispositivo: String?): RespuestaTokens {
        val tokenRefresco = generarTokenAleatorio()
        tokenRefrescoRepositorio.save(
            TokenRefresco(
                usuario = usuario,
                tokenHash = resumir(tokenRefresco),
                dispositivo = dispositivo?.take(255),
                expiraEn = OffsetDateTime.now().plus(propiedades.duracionRefresco),
            ),
        )
        return RespuestaTokens(
            tokenAcceso = tokenServicio.generarTokenAcceso(usuario),
            tokenRefresco = tokenRefresco,
            expiraEn = tokenServicio.segundosVigenciaAcceso,
        )
    }

    @Transactional
    fun renovar(tokenRefresco: String, ip: String?, dispositivo: String?): RespuestaTokens {
        val actual = tokenRefrescoRepositorio.findByTokenHash(resumir(tokenRefresco))
            ?.takeIf { it.estaVigente() && it.usuario.estaActivo() }
            ?: throw TokenRefrescoInvalido()
        actual.revocar()
        auditoriaServicio.registrar(actual.usuario.id, AccionAuditoria.REFRESCO, ip)
        return abrir(actual.usuario, dispositivo ?: actual.dispositivo)
    }

    @Transactional
    fun cerrar(tokenRefresco: String, ip: String?) {
        val sesion = tokenRefrescoRepositorio.findByTokenHash(resumir(tokenRefresco)) ?: return
        sesion.revocar()
        auditoriaServicio.registrar(sesion.usuario.id, AccionAuditoria.LOGOUT, ip)
    }

    @Transactional(readOnly = true)
    fun listarActivas(usuarioId: UUID): List<SesionRespuesta> =
        tokenRefrescoRepositorio
            .findByUsuarioIdAndRevocadoEnIsNullAndExpiraEnAfterOrderByCreadoEnDesc(usuarioId, OffsetDateTime.now())
            .map { it.aSesionRespuesta() }

    @Transactional
    fun cerrarSesionPropia(usuarioId: UUID, sesionId: UUID) {
        val sesion = tokenRefrescoRepositorio.findByIdAndUsuarioId(sesionId, usuarioId)
            ?: throw RecursoNoEncontrado("La sesión no existe")
        sesion.revocar()
    }

    @Transactional
    fun cerrarTodas(usuarioId: UUID) {
        tokenRefrescoRepositorio.findByUsuarioIdAndRevocadoEnIsNull(usuarioId).forEach { it.revocar() }
    }

    private fun generarTokenAleatorio(): String {
        val bytes = ByteArray(32).also { aleatorio.nextBytes(it) }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun resumir(token: String): String =
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.toByteArray()))
}