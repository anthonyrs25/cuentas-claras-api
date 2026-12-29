package com.suda.cuentasclaras.categorias

import com.suda.cuentasclaras.compartido.seguridad.usuarioId
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/categorias")
class CategoriaControlador(private val categoriaServicio: CategoriaServicio) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('categorias:crear')")
    fun crear(@AuthenticationPrincipal jwt: Jwt, @Valid @RequestBody solicitud: SolicitudCategoria): CategoriaRespuesta =
        categoriaServicio.crear(jwt.usuarioId(), solicitud)

    @GetMapping
    @PreAuthorize("hasAuthority('categorias:leer')")
    fun listar(@AuthenticationPrincipal jwt: Jwt): List<CategoriaRespuesta> =
        categoriaServicio.listar(jwt.usuarioId())

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('categorias:leer')")
    fun obtener(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID): CategoriaRespuesta =
        categoriaServicio.obtener(jwt.usuarioId(), id)

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('categorias:actualizar')")
    fun actualizar(
        @AuthenticationPrincipal jwt: Jwt,
        @PathVariable id: UUID,
        @Valid @RequestBody solicitud: SolicitudCategoria,
    ): CategoriaRespuesta = categoriaServicio.actualizar(jwt.usuarioId(), id, solicitud)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('categorias:eliminar')")
    fun eliminar(@AuthenticationPrincipal jwt: Jwt, @PathVariable id: UUID) {
        categoriaServicio.eliminar(jwt.usuarioId(), id)
    }
}