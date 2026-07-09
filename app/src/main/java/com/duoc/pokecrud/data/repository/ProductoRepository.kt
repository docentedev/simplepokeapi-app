package com.duoc.pokecrud.data.repository

import com.duoc.pokecrud.data.local.ProductoDao
import com.duoc.pokecrud.data.local.ProductoEntity
import kotlinx.coroutines.flow.Flow

class ProductoRepository(private val dao: ProductoDao) {
    val productos: Flow<List<ProductoEntity>> = dao.obtenerTodos()

    suspend fun obtenerPorId(id: Int): ProductoEntity? = dao.obtenerPodId(id)

    suspend fun guardar(p: ProductoEntity) = dao.insertar(p)

    suspend fun actuazliar(p: ProductoEntity) = dao.actualizar(p)

    suspend fun eliminar(p: ProductoEntity) = dao.eliminar(p)
}