package com.duoc.pokecrud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.duoc.pokecrud.data.local.AppDatabase
import com.duoc.pokecrud.data.repository.ProductoRepository
import com.duoc.pokecrud.navigation.NavGraph
import com.duoc.pokecrud.ui.theme.PokeCRUDTheme
import com.duoc.pokecrud.ui.viewmodel.ProductoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(this)
        val repository = ProductoRepository(db.productoDao())
        val viewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return ProductoViewModel(repository) as T
                }
            }
        )[ProductoViewModel::class.java]

        setContent {
            PokeCRUDTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController, viewModel = viewModel)
            }
        }
    }
}