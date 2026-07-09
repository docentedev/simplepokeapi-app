package com.duoc.pokecrud.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.pokecrud.data.local.ProductoEntity
import com.duoc.pokecrud.ui.theme.PokeCRUDTheme
import com.duoc.pokecrud.ui.viewmodel.ProductoViewModel

// PantallaDetalle muestra la información completa de un producto en modo solo lectura.
// Para modificarlo, el usuario usa el FAB (botón flotante) que navega al formulario en modo editar.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalle(
    viewModel: ProductoViewModel,
    // id OBLIGATORIO: siempre se llega a esta pantalla con un id real desde la lista.
    id: Int,
    // Lambda para volver a la pantalla anterior (la lista).
    alVolver: () -> Unit,
    // Lambda que recibe el id y navega al formulario en modo editar.
    alEditar: (Int) -> Unit
) {
    // Estado local para guardar el producto una vez que se cargue desde la BD.
    // Empieza en null porque la carga es asíncrona (puede tardar un instante).
    var producto by remember { mutableStateOf<ProductoEntity?>(null) }

    // LaunchedEffect consulta la BD en cuanto la pantalla se abre.
    // Cuando el resultado llega, actualiza 'producto' y Compose redibuja automáticamente la UI.
    LaunchedEffect(id) {
        producto = viewModel.obtenerPorId(id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { alEditar(id) }) {
                Icon(Icons.Filled.Edit, contentDescription = "Editar")
            }
        }
    ) { padding ->
        // Copiamos 'producto' a una variable local 'p' para que el compilador de Kotlin
        // pueda garantizar que no es null dentro del bloque else (smart cast).
        // Si usáramos 'producto' directamente, podría cambiar a null entre la comprobación y el uso.
        val p = producto
        if (p == null) {
            // Estado de carga: se muestra brevemente mientras la BD responde.
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Text(text = "Cargando...", modifier = Modifier.padding(24.dp))
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Nombre", style = MaterialTheme.typography.labelSmall)
                        Text(text = p.nombre, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                // Imagen del producto (solo si tiene una foto guardada).
                if (p.imagenUri != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = p.imagenUri,
                            contentDescription = "Foto de ${p.nombre}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(200.dp)
                        )
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Precio", style = MaterialTheme.typography.labelSmall)
                        Text(text = "$${p.precio}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Stock", style = MaterialTheme.typography.labelSmall)
                        Text(text = "${p.stock} unidades", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Detalle producto")
@Composable
private fun PantallaDetallePreview() {
    val p = ProductoEntity(id = 1, nombre = "Pikachu", precio = 9990.0, stock = 5)
    PokeCRUDTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detalle") },
                    navigationIcon = {
                        IconButton(onClick = {}) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = {}) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar")
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Nombre", style = MaterialTheme.typography.labelSmall)
                        Text(text = p.nombre, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Precio", style = MaterialTheme.typography.labelSmall)
                        Text(text = "$${p.precio}", style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(text = "Stock", style = MaterialTheme.typography.labelSmall)
                        Text(text = "${p.stock} unidades", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}
