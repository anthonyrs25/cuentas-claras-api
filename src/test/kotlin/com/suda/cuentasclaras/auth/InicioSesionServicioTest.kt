package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.auditoria.AccionAuditoria
import com.suda.cuentasclaras.auditoria.AuditoriaServicio
import com.suda.cuentasclaras.compartido.error.CredencialesInvalidas
import com.suda.cuentasclaras.compartido.error.DemasiadosIntentos
import com.suda.cuentasclaras.usuarios.Usuario
import com.suda.cuentasclaras.usuarios.UsuarioRepositorio
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import java.time.Duration
import java.util.UUID

class InicioSesionServicioTest {

    private val correo = "ana@prueba.com"
    private val clave = "una frase larga de prueba"
    private val ip = "127.0.0.1"
    private val dispositivo = "JUnit"
    private val ventana = Duration.ofMinutes(15)

    private val codificador = BCryptPasswordEncoder(4)
    private val usuarioRepositorio = mock(UsuarioRepositorio::class.java)
    private val sesionServicio = mock(SesionServicio::class.java)
    private val auditoriaServicio = mock(AuditoriaServicio::class.java)

    private val servicio = InicioSesionServicio(usuarioRepositorio, codificador, sesionServicio, auditoriaServicio)

    private lateinit var usuario: Usuario

    @BeforeEach
    fun preparar() {
        usuario = Usuario(correo, codificador.encode(clave)!!, "Ana", "Pérez")
        usuario.id = UUID.randomUUID()
    }

    @Test
    fun `un correo inexistente responde con el mensaje generico y registra el fallo`() {
        `when`(usuarioRepositorio.findByCorreo(correo)).thenReturn(null)

        assertThrows<CredencialesInvalidas> {
            servicio.iniciarSesion(SolicitudInicioSesion(correo, clave), ip, dispositivo)
        }
        verify(auditoriaServicio).registrar(null, AccionAuditoria.LOGIN_FALLIDO, ip)
    }

    @Test
    fun `una clave incorrecta responde con el mismo mensaje generico`() {
        `when`(usuarioRepositorio.findByCorreo(correo)).thenReturn(usuario)
        `when`(auditoriaServicio.intentosFallidosRecientes(usuario.id!!, ventana)).thenReturn(0)

        assertThrows<CredencialesInvalidas> {
            servicio.iniciarSesion(SolicitudInicioSesion(correo, "otra frase incorrecta"), ip, dispositivo)
        }
        verify(auditoriaServicio).registrar(usuario.id, AccionAuditoria.LOGIN_FALLIDO, ip)
    }

    @Test
    fun `tras cinco fallos se bloquea aunque la clave sea correcta`() {
        `when`(usuarioRepositorio.findByCorreo(correo)).thenReturn(usuario)
        `when`(auditoriaServicio.intentosFallidosRecientes(usuario.id!!, ventana)).thenReturn(5)

        assertThrows<DemasiadosIntentos> {
            servicio.iniciarSesion(SolicitudInicioSesion(correo, clave), ip, dispositivo)
        }
        verify(sesionServicio, never()).abrir(usuario, dispositivo)
    }

    @Test
    fun `credenciales correctas abren la sesion y registran el acceso`() {
        val tokens = RespuestaTokens(tokenAcceso = "acceso", tokenRefresco = "refresco", expiraEn = 900)
        `when`(usuarioRepositorio.findByCorreo(correo)).thenReturn(usuario)
        `when`(auditoriaServicio.intentosFallidosRecientes(usuario.id!!, ventana)).thenReturn(0)
        `when`(sesionServicio.abrir(usuario, dispositivo)).thenReturn(tokens)

        val respuesta = servicio.iniciarSesion(SolicitudInicioSesion(correo, clave), ip, dispositivo)

        assertEquals(tokens, respuesta)
        verify(auditoriaServicio).registrar(usuario.id, AccionAuditoria.LOGIN, ip)
    }
}