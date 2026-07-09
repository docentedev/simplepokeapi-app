package com.duoc.pokecrud.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.duoc.pokecrud.ui.screens.PantallaLista
import com.duoc.pokecrud.ui.viewmodel.ProductoViewModel

@Composable
fun NavGraph(
    navController: NavHostController,
    viewModel: ProductoViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Ruta.Lista.ruta
    ) {
        composable(Ruta.Lista.ruta) {
            PantallaLista(
                viewModel = viewModel,
                alAgragar = { navController.navigate(Ruta.Formulario.nuevo()) },
                alDetalle = { id -> navController.navigate(Ruta.Detalle.conId(id)) }
            )
        }

        // TODO: agregar composable(Ruta.Formulario.ruta) { PantallaFormulario(...) }
        // TODO: agregar composable(Ruta.Detalle.ruta) { PantallaDetalle(...) }
    }
}
