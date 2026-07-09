// 1. DEFINICIÓN DEL PAQUETE (Ubicación de este archivo en la estructura del proyecto)
package com.duoc.pokecrud.data.local

// 2. IMPORTACIONES DE LIBRERÍAS (Traemos las herramientas de Android, Room y Corrutinas)
import android.content.Context // Permite interactuar con el sistema operativo (acceder a archivos, carpetas, etc.)
import androidx.room.Database // Anotación para marcar que esta clase es una Base de Datos de Room
import androidx.room.Room // Objeto de Room para construir e inicializar bases de datos
import androidx.room.RoomDatabase // Clase base de la que deben heredar todas las bases de datos de Room
import androidx.sqlite.db.SupportSQLiteDatabase // Clase que da acceso directo a la base de datos interna de SQLite
import kotlinx.coroutines.CoroutineScope // Define el "alcance" o ciclo de vida de una Corrutina (hilo secundario)
import kotlinx.coroutines.Dispatchers // Permite elegir en qué hilo se ejecutará la tarea (Main, IO, Default)
import kotlinx.coroutines.launch // Lanza/inicia la corrutina de forma asíncrona

// 3. CONFIGURACIÓN DE LA BASE DE DATOS (Anotación con metadatos indispensables para Room)
@Database(
    entities = [ProductoEntity::class], // Arreglo/Lista de todas las tablas que manejará la BD. Aquí agregas más si creas más entidades.
    version = 1,                        // Número de versión. Si agregas o borras columnas en tus tablas a futuro, debes subirlo (2, 3, etc.).
    exportSchema = false                // Deshabilita la exportación del diseño de la BD a un archivo JSON en tu PC (ahorra espacio y configuración).
)
// Definimos la clase abstracta. Es abstracta porque Room se encargará de escribir el código real por debajo.
abstract class AppDatabase : RoomDatabase() {

    // Declaramos la función para obtener el DAO. Room la implementará automáticamente al compilar.
    abstract fun productoDao(): ProductoDao

    // 4. PATRÓN SINGLETON (Bloque estático para asegurar que solo exista UNA copia de la base de datos en toda la app)
    companion object {

        // @Volatile asegura que cualquier cambio en la variable sea visible al instante por todos los hilos del procesador.
        // Evita que un hilo guarde la base de datos en caché y otro hilo intente crear una copia duplicada.
        @Volatile
        private var INSTANCE: AppDatabase? = null // Al inicio es nula porque la base de datos no ha sido creada.

        // Función pública que llamará tu app (desde repositorios o viewmodels) para obtener la base de datos.
        fun getInstance(context: Context): AppDatabase {

            // PASO A: Comprobamos si la instancia ya existe en memoria. Si existe, la devuelve altiro y se salta todo lo demás.
            return INSTANCE ?: synchronized(this) {

                // PASO B: 'synchronized' bloquea este trozo de código. Si dos hilos llaman a la vez, solo uno pasa y el otro espera.
                // Esto previene que se creen dos bases de datos idénticas al mismo tiempo.

                // PASO C: Configuramos el constructor (Builder) de Room para armar la base de datos desde cero.
                val instance = Room.databaseBuilder(
                    context.applicationContext, // Usamos el contexto global de la App (evita fugas de memoria si una pantalla se destruye).
                    AppDatabase::class.java,    // Le decimos a Room cuál es la clase abstracta que debe usar de plantilla.
                    "productos_db"              // Nombre físico que tendrá el archivo de la base de datos guardado en el celular.
                )
                    // Estrategia de Migración Destructiva: Si subes la versión de la BD (ej: de 1 a 2) y no programas una migración formal,
                    // Room borrará todas las tablas viejas y las creará de cero limpias, evitando que la app se caiga (crash).
                    // ¡Ah, excelente ojo! Lo que pasa es que a partir de las versiones más recientes de Room (Room 2.8+), el método .fallbackToDestructiveMigration() sin parámetros fue marcado como deprecado (deprecated).
                    .fallbackToDestructiveMigration(dropAllTables = true)

                    // Añadimos un Callback (un escuchador de eventos) para capturar el ciclo de vida de la BD.
                    .addCallback(object : RoomDatabase.Callback() {

                        // 'onCreate' se gatilla ÚNICAMENTE la primera vez en la historia de la app que la base de datos se crea en el cel.
                        // No se volverá a ejecutar en futuras aperturas de la app a menos que el usuario borre los datos del teléfono.
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db) // Llama al comportamiento por defecto del sistema de Android.

                            // SEED / PRECARGA DE DATOS: Como escribir en la BD toma tiempo, no podemos hacerlo en el hilo de la pantalla.
                            // Creamos una corrutina en el hilo de Entrada/Salida (Dispatchers.IO) diseñado para la base de datos.
                            CoroutineScope(Dispatchers.IO).launch {

                                // Volvemos a llamar a getInstance(context) de forma segura. Como ya estamos dentro del proceso final,
                                // garantizamos que la base de datos ya responderá para insertar nuestro producto inicial.
                                getInstance(context).productoDao().insertar(
                                    ProductoEntity(
                                        nombre = "Mouse",   // Nombre del producto semilla
                                        precio = 12900.0,   // Precio en formato Double
                                        stock = 12          // Cantidad disponible inicial
                                    )
                                )
                            }
                        }
                    })
                    // PASO D: Construimos oficialmente el objeto final de la base de datos con toda la configuración previa.
                    .build()

                // PASO E: Guardamos la base de datos recién creada en nuestra variable global 'INSTANCE' para que la próxima vez
                // que alguien llame a 'getInstance', entre directamente en el PASO A y no tenga que recrear todo el archivo.
                INSTANCE = instance

                // Retornamos el valor final de la instancia creada
                instance
            }
        }
    }
}