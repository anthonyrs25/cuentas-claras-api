package com.suda.cuentasclaras.roles

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

enum class AccionPermiso { CREAR, LEER, ACTUALIZAR, ELIMINAR }

@Entity
@Table(name = "permisos")
class Permiso(
    @Column(nullable = false, length = 40)
    val recurso: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    val accion: AccionPermiso,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    fun comoAutoridad(): String = "$recurso:${accion.name.lowercase()}"
}