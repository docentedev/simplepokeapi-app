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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.pokecrud.data.local.ProductoEntity
import com.duoc.pokecrud.ui.theme.PokeCRUDTheme
import com.duoc.pokecrud.ui.viewmodel.ProductoViewModel

// todas las pantallas son funciones
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLista(
    /// quien orquesta el funcionamiento, manejo de la data, se paracion en capas
    viewModel: ProductoViewModel,
    // si no retorna nada es una arrow function vacia con Unit, algo como el return void
    alAgragar: () -> Unit,
    alDetalle: (Int) -> Unit,
    // Lambda para navegar directo al formulario en modo editar sin pasar por el detalle.
    alEditar: (Int) -> Unit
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
                        alTocar = { alDetalle(producto.id) },
                        alEditar = { alEditar(producto.id) },
                        alEliminar = { viewModel.eliminar(producto) }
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
    alEditar: () -> Unit,
    alEliminar: () -> Unit
) {
    // Estado que controla si el diálogo de confirmación está visible o no.
    var mostrarConfirm by remember { mutableStateOf(false) }

    // AlertDialog solo se muestra cuando el usuario toca el ícono de eliminar.
    // Requiere confirmación explícita antes de borrar el registro.
    if (mostrarConfirm) {
        AlertDialog(
            onDismissRequest = { mostrarConfirm = false },
            title = { Text("Eliminar producto") },
            text  = { Text("¿Seguro que quieres eliminar \"${producto.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirm = false
                    alEliminar()
                }) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirm = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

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
            IconButton(onClick = alEditar) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar")
            }
            // Al tocar eliminar solo abre el diálogo, no borra directamente.
            IconButton(onClick = { mostrarConfirm = true }) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
            }
        }
    }
}

@Preview(showBackground = true, name = "Tarjeta producto")
@Composable
private fun TarjetaProductoPreview() {
    PokeCRUDTheme {
        TarjetaProducto(
            producto = ProductoEntity(id = 1, nombre = "Pikachu", precio = 9990.0, stock = 5),
            alTocar = {},
            alEditar = {},
            alEliminar = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Lista vacía")
@Composable
private fun PantallaListaVaciaPreview() {
    PokeCRUDTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Catalogi de productos") }) },
            floatingActionButton = {
                FloatingActionButton(onClick = {}) {
                    Icon(Icons.Filled.Add, contentDescription = "Agregar producto")
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Text(text = "No hay productos", modifier = Modifier.padding(24.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Lista con items")
@Composable
private fun PantallaListaConItemsPreview() {
    val productos = listOf(
        ProductoEntity(id = 1, nombre = "Pikachu", precio = 9990.0, stock = 3),
        ProductoEntity(id = 2, nombre = "Charizard", precio = 19990.0, stock = 1),
        ProductoEntity(id = 3, nombre = "Bulbasaur", precio = 7990.0, stock = 10),
    )
    PokeCRUDTheme {
        Scaffold(
            topBar = { TopAppBar(title = { Text("Catalogi de productos") }) },
            floatingActionButton = {
                FloatingActionButton(onClick = {}) {
                    Icon(Icons.Filled.Add, contentDescription = "Agregar producto")
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(productos, key = { it.id }) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        alTocar = {},
                        alEditar = {},
                        alEliminar = {}
                    )
                }
            }
        }
    }
}