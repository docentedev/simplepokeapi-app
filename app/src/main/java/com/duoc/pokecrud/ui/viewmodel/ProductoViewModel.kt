package com.duoc.pokecrud.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.duoc.pokecrud.data.local.ProductoEntity
import com.duoc.pokecrud.data.repository.ProductoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// El ViewModel actúa como puente entre la Base de Datos (Repository) y la Pantalla (UI).
// Sobrevive a rotaciones de pantalla y cambios de configuración para no perder los datos.
class ProductoViewModel(
    private val repository: ProductoRepository // Recibe el repositorio por constructor para interactuar con los datos
) : ViewModel() {

    // LISTA DE PRODUCTOS EN TIEMPO REAL (Reactiva)
    // Convertimos el Flow del repositorio en un 'StateFlow' para que Jetpack Compose pueda observar los cambios.
    val productos: StateFlow<List<ProductoEntity>> = repository.productos
        .stateIn(
            scope = viewModelScope, // Vincula el flujo al ciclo de vida del ViewModel. Si el ViewModel muere, el flujo se cierra.

            // WhileSubscribed(5000) es una optimización: si el usuario sale de la pantalla, espera 5 segundos
            // antes de detener la escucha de la BD. Esto evita reiniciar el flujo si la pantalla rota o cambia rápido.
            started = SharingStarted.WhileSubscribed(5000),

            initialValue = emptyList() // Estado inicial de la lista mientras la base de datos carga los datos reales
        )

    // CONSULTAR UN PRODUCTO POR ID (Operación One-shot / De una sola vez)
    // Es una función 'suspend' porque la pantalla (Compose) la llamará directamente dentro de su propio ciclo de vida asíncrono.
    suspend fun obtenerPorId(id: Int): ProductoEntity? {
        return repository.obtenerPorId(id)
    }

    // GUARDAR O ACTUALIZAR (Operación de escritura)
    fun guardarProducto(p: ProductoEntity) {
        // Usamos viewModelScope.launch para abrir una corrutina. Toda operación de escritura en la BD
        // debe ejecutarse en un hilo secundario para no bloquear ni congelar la interfaz de usuario (UI).
        viewModelScope.launch {
            // En Room, si el ID de una entidad es 0 (y está configurado como autoGenerate), significa que es un producto NUEVO.
            if (p.id == 0) {
                repository.guardar(p) // Inserta el nuevo registro
            } else {
                repository.actuazliar(p) // Si el ID ya existe (es distinto de 0), actualiza el registro existente
            }
        }
    }

    // ELIMINAR UN PRODUCTO
    fun eliminar(p: ProductoEntity) {
        // Al igual que al guardar, abrimos una corrutina para realizar
        viewModelScope.launch {
            repository.eliminar(p)
        }
    }
}

// se debe hacer un factory para enviar parametros pues el viewmodel no recibe parametros
// aqui el parametro es el repository
// se genera habitualmente aparte pues es generica para crear viewModels
class Factory(private val repository: ProductoRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProductoViewModel(repository) as T
    }
}