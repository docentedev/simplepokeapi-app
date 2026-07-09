package com.duoc.pokecrud.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val precio: Double,
    val stock: Int,
    // URI de la imagen seleccionada desde la galeria del dispositivo.
    // Es nullable porque es opcional: un producto puede no tener foto.
    val imagenUri: String? = null
)
