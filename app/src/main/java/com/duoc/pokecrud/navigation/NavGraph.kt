package com.duoc.pokecrud.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.duoc.pokecrud.ui.screens.PantallaDetalle
import com.duoc.pokecrud.ui.screens.PantallaFormulario
import com.duoc.pokecrud.ui.screens.PantallaLista
import com.duoc.pokecrud.ui.viewmodel.ProductoViewModel

// NavGraph es el "mapa" de navegación de la app.
// Define qué pantallas existen, cómo se llegan y qué parámetros reciben.
// Es el equivalente al Router en React o al NavController en XML.
@Composable
fun NavGraph(
    // NavHostController: objeto que controla la navegación (avanzar, retroceder, etc.).
    // Se crea en MainActivity y se pasa hacia abajo para que todas las pantallas puedan navegar.
    navController: NavHostController,
    // El ViewModel se pasa a todas las pantallas desde aquí para que compartan el mismo estado.
    viewModel: ProductoViewModel
) {
    // NavHost: el contenedor que renderiza la pantalla activa según la ruta actual.
    // startDestination: la pantalla que se muestra al abrir la app.
    NavHost(
        navController = navController,
        startDestination = Ruta.Lista.ruta
    ) {
        // RUTA: Lista de productos
        // No recibe argumentos porque es la pantalla principal sin parámetros.
        composable(Ruta.Lista.ruta) {
            PantallaLista(
                viewModel = viewModel,
                // Lambda que navega al formulario en modo CREAR (sin id).
                alAgragar = { navController.navigate(Ruta.Formulario.nuevo()) },
                // Lambda que navega al detalle pasando el id del producto tocado.
                alDetalle = { id -> navController.navigate(Ruta.Detalle.conId(id)) },
                // Lambda que navega directo al formulario en modo EDITAR desde la lista.
                alEditar  = { id -> navController.navigate(Ruta.Formulario.editar(id)) }
            )
        }

        // RUTA: Formulario (crear o editar)
        // El argumento 'id' es OPCIONAL (nullable). Si no viene → modo crear. Si viene → modo editar.
        composable(
            route = Ruta.Formulario.ruta,
            arguments = listOf(navArgument(Ruta.Formulario.ARG_ID) {
                nullable = true       // Le dice a Navigation que este parámetro puede no estar en la URL.
                defaultValue = null   // Valor por defecto si no se pasa: null (modo crear).
                type = NavType.StringType // Se recibe como String y luego se convierte a Int para ser nullable.
            })
        ) { backStackEntry ->
            // backStackEntry: contiene los argumentos que llegaron con la ruta.
            // Leemos el id como String y lo convertimos a Int (o null si no existe o no es número).
            val idStr = backStackEntry.arguments?.getString(Ruta.Formulario.ARG_ID)
            PantallaFormulario(
                viewModel = viewModel,
                id = idStr?.toIntOrNull(), // null = crear nuevo, número = editar existente
                // popBackStack(): equivalente al botón "atrás", vuelve a la pantalla anterior.
                alVolver = { navController.popBackStack() }
            )
        }

        // RUTA: Detalle de un producto
        // El argumento 'id' es OBLIGATORIO. Navigation no permite abrir esta pantalla sin él.
        composable(
            route = Ruta.Detalle.ruta,
            arguments = listOf(navArgument(Ruta.Detalle.ARG_ID) {
                type = NavType.IntType // Se recibe directamente como Int, sin conversión manual.
            })
        ) { backStackEntry ->
            // !! (non-null assertion): aquí es seguro porque Navigation garantiza que el argumento existe.
            val id = backStackEntry.arguments!!.getInt(Ruta.Detalle.ARG_ID)
            PantallaDetalle(
                viewModel = viewModel,
                id = id,
                alVolver = { navController.popBackStack() },
                // Navega al formulario en modo EDITAR pasando el id del producto actual.
                alEditar = { navController.navigate(Ruta.Formulario.editar(it)) }
            )
        }
    }
}
