package com.suda.cuentasclaras.usuarios

import com.suda.cuentasclaras.roles.Rol
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.Table
import java.time.OffsetDateTime
import java.util.UUID

enum class EstadoUsuario { ACTIVO, BLOQUEADO }

@Entity
@Table(name = "usuarios")
class Usuario(
    @Column(nullable = false, unique = true, length = 254)
    var correo: String,

    @Column(name = "clave_hash", nullable = false, length = 100)
    var claveHash: String,

    @Column(nullable = false, length = 80)
    var nombre: String,

    @Column(nullable = false, length = 80)
    var apellido: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var estado: EstadoUsuario = EstadoUsuario.ACTIVO,

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "usuarios_roles",
        joinColumns = [JoinColumn(name = "usuario_id")],
        inverseJoinColumns = [JoinColumn(name = "rol_id")],
    )
    val roles: MutableSet<Rol> = mutableSetOf(),
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    @Column(name = "creado_en", nullable = false, updatable = false)
    val creadoEn: OffsetDateTime = OffsetDateTime.now()

    fun estaActivo(): Boolean = estado == EstadoUsuario.ACTIVO
}