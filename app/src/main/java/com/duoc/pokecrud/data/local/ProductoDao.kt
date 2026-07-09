package com.duoc.pokecrud.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {
    // ✅ Con Flow: Te da los datos actuales y se queda "abierta" esperando cambios.
    // Es en escencia un observable
    @Query("SELECT * FROM productos ORDER BY nombre ASC")
    fun obtenerTodos(): Flow<List<ProductoEntity>>

    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun obtenerPodId(id: Int): ProductoEntity?

    // El on conflict si da error, va a reemplazar por ejemplo el id con el siguiente de la secuencia
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(p: ProductoEntity): ProductoEntity?

    @Update
    suspend fun actualizar(p: ProductoEntity)

    @Delete
    suspend fun eliminar(p: ProductoEntity)
}