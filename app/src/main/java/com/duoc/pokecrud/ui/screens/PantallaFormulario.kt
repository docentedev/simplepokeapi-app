package com.duoc.pokecrud.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.duoc.pokecrud.data.local.ProductoEntity
import com.duoc.pokecrud.ui.theme.PokeCRUDTheme
import com.duoc.pokecrud.ui.viewmodel.ProductoViewModel

// PantallaFormulario sirve tanto para CREAR como para EDITAR un producto.
// La diferencia está en el parámetro 'id': null = crear, número = editar.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormulario(
    viewModel: ProductoViewModel,
    // id es nullable (Int?): si es null la pantalla está en modo CREAR.
    // Si tiene un número, está en modo EDITAR y ese número identifica al producto a modificar.
    id: Int?,
    // Lambda sin parámetros que se llama para volver a la pantalla anterior.
    alVolver: () -> Unit
) {
    // Estado local de cada campo del formulario.
    // 'remember' hace que el valor sobreviva a recomposiciones (rerenders de Compose).
    // 'mutableStateOf' convierte la variable en observable: cuando cambia, Compose redibuja el campo.
    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock  by remember { mutableStateOf("") }
    // URI de la imagen seleccionada. Empieza en null (sin foto).
    var imagenUri by remember { mutableStateOf<String?>(null) }

    // Launcher del selector de galeria del sistema.
    // Cuando el usuario elige una imagen, 'uri' llega con la direccion local del archivo.
    // Si cancela, llega null y no hacemos nada.
    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) imagenUri = uri.toString()
    }

    // LaunchedEffect: bloque de código asíncrono que se ejecuta una vez cuando 'id' cambia.
    // Si id es null (modo crear), no hace nada y los campos quedan vacíos.
    // Si id tiene un número (modo editar), consulta la BD y rellena los campos con los datos actuales.
    LaunchedEffect(id) {
        if (id != null) {
            val producto = viewModel.obtenerPorId(id)
            if (producto != null) {
                nombre = producto.nombre
                precio = producto.precio.toString()
                stock  = producto.stock.toString()
                    imagenUri = producto.imagenUri
            }
        }
    }

    // Estado que controla si el diálogo de confirmación de eliminación está visible.
    var mostrarConfirm by remember { mutableStateOf(false) }

    // El título cambia dinámicamente según el modo en que se abrió la pantalla.
    val titulo = if (id == null) "Nuevo producto" else "Editar producto"

    // Diálogo de confirmación para eliminar desde el formulario de edición.
    if (mostrarConfirm && id != null) {
        AlertDialog(
            onDismissRequest = { mostrarConfirm = false },
            title = { Text("Eliminar producto") },
            text  = { Text("¿Seguro que quieres eliminar \"$nombre\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirm = false
                    viewModel.eliminar(
                        ProductoEntity(
                            id     = id,
                            nombre = nombre,
                            precio = precio.toDoubleOrNull() ?: 0.0,
                            stock  = stock.toIntOrNull() ?: 0
                        )
                    )
                    alVolver()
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    // El ícono de eliminar solo aparece en modo EDITAR (cuando hay un id real).
                    // En modo CREAR no tiene sentido eliminar algo que aún no existe.
                    if (id != null) {
                        // Al tocar solo abre el diálogo, el borrado real ocurre al confirmar.
                        IconButton(onClick = { mostrarConfirm = true }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // OutlinedTextField: campo de texto con borde. Cada uno está ligado a su variable de estado.
            // 'onValueChange' se llama en cada tecla presionada y actualiza el estado local.
            // SELECTOR DE FOTO
            // Muestra la imagen seleccionada o un placeholder con icono de camara si no hay ninguna.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            ) {
                if (imagenUri != null) {
                    // AsyncImage (Coil): carga la imagen desde la URI local de forma asincrona.
                    AsyncImage(
                        model = imagenUri,
                        contentDescription = "Foto del producto",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // Placeholder cuando no hay imagen seleccionada.
                    IconButton(
                        onClick = {
                            galeriaLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(180.dp)
                    ) {
                        Icon(
                            Icons.Filled.AddPhotoAlternate,
                            contentDescription = "Agregar foto",
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
            // Boton para cambiar la foto (visible solo si ya hay una seleccionada).
            if (imagenUri != null) {
                TextButton(
                    onClick = {
                        galeriaLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Text(" Cambiar foto")
                }
            }
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = stock,
                onValueChange = { stock = it },
                label = { Text("Stock") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        // Construimos la entidad con los valores actuales del formulario.
                        // id ?: 0 → si es modo crear (id == null) usamos 0 para que Room
                        // lo trate como nuevo registro y genere el id automáticamente (autoGenerate).
                        // toDoubleOrNull() ?: 0.0 → si el texto no es un número válido, usamos 0.0 como fallback.
                        viewModel.guardarProducto(
                            ProductoEntity(
                                id     = id ?: 0,
                                nombre = nombre,
                                precio = precio.toDoubleOrNull() ?: 0.0,
                                stock  = stock.toIntOrNull() ?: 0,
                                imagenUri = imagenUri
                            )
                        )
                        alVolver()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Guardar")
                }
                Button(
                    onClick = alVolver,
                    modifier = Modifier.weight(1f),
                    // Usamos el color secundario del tema para diferenciarlo visualmente del botón Guardar.
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text("Cancelar")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Formulario nuevo")
@Composable
private fun PantallaFormularioNuevoPreview() {
    PokeCRUDTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Nuevo producto") },
                    navigationIcon = {
                        IconButton(onClick = {}) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = "", onValueChange = {}, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = "", onValueChange = {}, label = { Text("Precio") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = "", onValueChange = {}, label = { Text("Stock") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Guardar") }
                    Button(onClick = {}, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) { Text("Cancelar") }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "Formulario editar")
@Composable
private fun PantallaFormularioEditarPreview() {
    PokeCRUDTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Editar producto") },
                    navigationIcon = {
                        IconButton(onClick = {}) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    },
                    actions = {
                        IconButton(onClick = {}) {
                            Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(value = "Pikachu", onValueChange = {}, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = "9990.0", onValueChange = {}, label = { Text("Precio") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = "5", onValueChange = {}, label = { Text("Stock") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Guardar") }
                    Button(onClick = {}, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) { Text("Cancelar") }
                }
            }
        }
    }
}
