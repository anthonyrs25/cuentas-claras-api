package com.suda.cuentasclaras.auth

import com.suda.cuentasclaras.compartido.error.ConflictoDeDatos
import com.suda.cuentasclaras.roles.RolRepositorio
import com.suda.cuentasclaras.usuarios.Usuario
import com.suda.cuentasclaras.usuarios.UsuarioRepositorio
import com.suda.cuentasclaras.usuarios.UsuarioRespuesta
import com.suda.cuentasclaras.usuarios.aRespuesta
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

private const val ROL_POR_DEFECTO = "USUARIO"

@Service
class RegistroServicio(
    private val usuarioRepositorio: UsuarioRepositorio,
    private val rolRepositorio: RolRepositorio,
    private val codificadorClaves: PasswordEncoder,
) {

    @Transactional
    fun registrar(solicitud: SolicitudRegistro): UsuarioRespuesta {
        val correo = solicitud.correo.trim().lowercase()
        if (usuarioRepositorio.existsByCorreo(correo)) {
            throw ConflictoDeDatos("El correo ya está registrado")
        }

        val rol = rolRepositorio.findByNombre(ROL_POR_DEFECTO)
            ?: error("No existe el rol $ROL_POR_DEFECTO; revisa la migración V2")
        val claveHash = codificadorClaves.encode(solicitud.clave)
            ?: error("No se pudo cifrar la contraseña")

        val usuario = Usuario(
            correo = correo,
            claveHash = claveHash,
            nombre = solicitud.nombre.trim(),
            apellido = solicitud.apellido.trim(),
        )
        usuario.roles.add(rol)

        return usuarioRepositorio.save(usuario).aRespuesta()
    }
}