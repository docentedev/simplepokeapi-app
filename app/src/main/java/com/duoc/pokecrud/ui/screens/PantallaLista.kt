package com.duoc.pokecrud.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.pokecrud.data.local.ProductoEntity
import com.duoc.pokecrud.ui.viewmodel.ProductoViewModel

// todas las pantallas son funciones
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLista(
    /// quien orquesta el funcionamiento, manejo de la data, se paracion en capas
    viewModel: ProductoViewModel,
    // si no retorna nada es una arrow function vacia con Unit, algo como el return void
    alAgragar: () -> Unit,
    alDetalle: (Int) -> Unit
) {
    // observable
    val listaProductos by viewModel.productos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Catalogi de productos") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = alAgragar) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar producto")
            }
        }
    ) { padding ->

        if (listaProductos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Text(text = "No hay productos", modifier = Modifier.padding(24.dp))
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listaProductos, key = { it.id }) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        alTocar = {
                            alDetalle(producto.id)
                        },
                        alEliminar = {
                            viewModel.eliminar(producto)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaProducto(
    producto: ProductoEntity,
    alTocar: () -> Unit,
    alEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(end = 8.dp)
            ) {
                Text(text = producto.nombre)
                Text(text = "$${producto.precio} - stock ${producto.stock}")
            }
        }
        Row {
            IconButton(onClick = alTocar) {
                Icon(Icons.Filled.Info, contentDescription = "Ver detalle")
            }
            IconButton(onClick = alEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
            }
        }
    }
}