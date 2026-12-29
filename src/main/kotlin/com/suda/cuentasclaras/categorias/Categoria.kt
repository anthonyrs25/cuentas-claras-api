package com.suda.cuentasclaras.categorias

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

enum class TipoCategoria { INGRESO, GASTO }

@Entity
@Table(name = "categorias")
class Categoria(
    @Column(name = "usuario_id", nullable = false, updatable = false)
    val usuarioId: UUID,

    @Column(nullable = false, length = 60)
    var nombre: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    var tipo: TipoCategoria,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null
}