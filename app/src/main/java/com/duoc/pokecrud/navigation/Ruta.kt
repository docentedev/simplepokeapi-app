package com.duoc.pokecrud.navigation

// Una 'sealed class' (clase sellada) representa una jerarquía cerrada.
// Le dice al compilador: "Solo existen estas pantallas en mi app y ninguna más".
// Esto evita errores en tiempo de desarrollo y permite un control total de las rutas de navegación.
sealed class Ruta(val ruta: String) {

    // PANTALLA PRINCIPAL / LISTADO
    // Es un 'object' porque es una ruta estática (no necesita parámetros ni datos extras para abrirse).
    object Lista : Ruta("lista")

    // PANTALLA DE FORMULARIO (Crear / Editar)
    // Usa un argumento OPCIONAL mediante la sintaxis de URL: "?id={id}".
    // Si no se pasa un ID, la app asume que es un producto "Nuevo". Si se pasa, es para "Editar".
    object Formulario : Ruta("formulario?id={id}") {
        // Constante para reutilizar el nombre del argumento en el NavHost sin equivocarse al escribirlo.
        const val ARG_ID = "id"

        // Función limpia para ir al Formulario en modo "Crear Nuevo" (sin parámetros).
        fun nuevo() = "formulario"

        // Función para ir al Formulario en modo "Editar", construyendo la ruta dinámica con el ID correspondiente.
        fun editar(id: Int) = "formulario?id=$id"
    }

    // PANTALLA DE DETALLE (Ver información completa)
    // Usa un argumento OBLIGATORIO mediante la sintaxis: "/{id}".
    // Compose Navigation exigirá que este parámetro exista sí o sí para poder abrir esta pantalla.
    object Detalle : Ruta("detalle/{id}") {
        // Constante para recuperar el ID dentro de la pantalla de destino de forma segura.
        const val ARG_ID = "id"

        // Función constructora que genera la ruta exacta (ej: "detalle/5") para navegar hacia este destino.
        fun conId(id: Int) = "detalle/$id"
    }
}