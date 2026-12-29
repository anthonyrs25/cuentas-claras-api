package com.suda.cuentasclaras.categorias

import com.suda.cuentasclaras.compartido.error.ConflictoDeDatos
import com.suda.cuentasclaras.compartido.error.RecursoNoEncontrado
import com.suda.cuentasclaras.movimientos.MovimientoRepositorio
import com.suda.cuentasclaras.pagos.PagoRecurrenteRepositorio
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class CategoriaServicio(
    private val categoriaRepositorio: CategoriaRepositorio,
    private val movimientoRepositorio: MovimientoRepositorio,
    private val pagoRecurrenteRepositorio: PagoRecurrenteRepositorio,
) {

    @Transactional
    fun crear(usuarioId: UUID, solicitud: SolicitudCategoria): CategoriaRespuesta {
        val nombre = solicitud.nombre.trim()
        val tipo = requireNotNull(solicitud.tipo)
        exigirNombreDisponible(usuarioId, nombre, tipo, excluirId = null)
        return categoriaRepositorio.save(Categoria(usuarioId, nombre, tipo)).aCategoriaRespuesta()
    }

    @Transactional(readOnly = true)
    fun listar(usuarioId: UUID): List<CategoriaRespuesta> =
        categoriaRepositorio.findByUsuarioIdOrderByTipoAscNombreAsc(usuarioId).map { it.aCategoriaRespuesta() }

    @Transactional(readOnly = true)
    fun obtener(usuarioId: UUID, id: UUID): CategoriaRespuesta = buscarPropia(usuarioId, id).aCategoriaRespuesta()

    @Transactional
    fun actualizar(usuarioId: UUID, id: UUID, solicitud: SolicitudCategoria): CategoriaRespuesta {
        val categoria = buscarPropia(usuarioId, id)
        val nombre = solicitud.nombre.trim()
        val tipo = requireNotNull(solicitud.tipo)
        if (tipo != categoria.tipo && estaEnUso(id)) {
            throw ConflictoDeDatos("No se puede cambiar el tipo de una categoría que ya tiene movimientos o pagos")
        }
        exigirNombreDisponible(usuarioId, nombre, tipo, excluirId = id)
        categoria.nombre = nombre
        categoria.tipo = tipo
        return categoria.aCategoriaRespuesta()
    }

    @Transactional
    fun eliminar(usuarioId: UUID, id: UUID) {
        val categoria = buscarPropia(usuarioId, id)
        if (estaEnUso(id)) {
            throw ConflictoDeDatos("No se puede eliminar una categoría que ya tiene movimientos o pagos")
        }
        categoriaRepositorio.delete(categoria)
    }

    fun buscarPropia(usuarioId: UUID, id: UUID): Categoria =
        categoriaRepositorio.findByIdAndUsuarioId(id, usuarioId) ?: throw RecursoNoEncontrado("La categoría no existe")

    private fun estaEnUso(id: UUID): Boolean =
        movimientoRepositorio.existsByCategoriaId(id) || pagoRecurrenteRepositorio.existsByCategoriaId(id)

    private fun exigirNombreDisponible(usuarioId: UUID, nombre: String, tipo: TipoCategoria, excluirId: UUID?) {
        val existente = categoriaRepositorio.findFirstByUsuarioIdAndNombreIgnoreCaseAndTipo(usuarioId, nombre, tipo)
        if (existente != null && existente.id != excluirId) {
            throw ConflictoDeDatos("Ya tienes una categoría con ese nombre")
        }
    }
}