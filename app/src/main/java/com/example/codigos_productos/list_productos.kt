package com.example.codigos_productos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.example.codigos_productos.models.Categorias
import com.example.codigos_productos.models.Productos
class list_productos : AppCompatActivity() {

    private lateinit var firebase: FirebaseFirestore
    private lateinit var lvProductos: ListView

    private val listaProductos = mutableListOf<Productos>()
    private val listaIds = mutableListOf<String>()
    private val listaRegistro = mutableListOf<String>()
    private lateinit var adaptador: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list_productos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        firebase = FirebaseFirestore.getInstance()

        lvProductos = findViewById(R.id.listviewProductos)
        adaptador = ArrayAdapter(this, android.R.layout.simple_list_item_1, listaRegistro)
        lvProductos.adapter = adaptador

        cargarProductos()

        lvProductos.setOnItemLongClickListener { _, _, position, _ ->
            val documentoId = listaIds[position]
            val producto = listaProductos[position]

            AlertDialog.Builder(this)
                .setTitle("¿Qué acción deseas realizar?")
                .setPositiveButton("Eliminar") { _, _ ->
                    AlertDialog.Builder(this)
                        .setTitle("¿Seguro de eliminar?")
                        .setPositiveButton("Eliminar") { _, _ ->
                            eliminarProducto(documentoId)
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
                .setNegativeButton("Editar") { _, _ ->
                    val intentEditar = Intent(this, crud_productos::class.java)
                    intentEditar.putExtra("documentoId", documentoId)
                    startActivity(intentEditar)
                }

                    //ABRIR URL DESDE BOTON
                .setNeutralButton("Abrir URL") { _, _ ->
                    val url = producto.url
                    if (!url.isNullOrBlank()) {
                        try {
                            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url))
                            startActivity(intent)
                        } catch (e: Exception) {
                            mostrarMensaje("Error", "No se pudo abrir la URL.")
                        }
                    } else {
                        mostrarMensaje("Aviso", "Este producto no tiene URL registrada.")
                    }
                }
                .show()

            true
        }
    }
    private fun eliminarProducto(documentoId: String) {
        firebase.collection("Productos")
            .document(documentoId)
            .delete()
            .addOnSuccessListener {
                mostrarMensaje("Éxito", "Producto eliminado.")
                cargarProductos()
            }
            .addOnFailureListener {
                mostrarMensaje("Error", "No se pudo eliminar el Producto.")
            }
    }
    private fun cargarProductos() {
        firebase.collection("Productos")
            .get()
            .addOnSuccessListener { cargas ->
                listaProductos.clear()
                listaIds.clear()
                listaRegistro.clear()

                for (i in cargas) {
                    val j = i.toObject(Productos::class.java)
                    listaProductos.add(j)
                    listaIds.add(i.id)

                    val codigo = (i.get("codigo") as? Long)?.toInt() ?: 0
                    val nombre = i.get("nombre")?.toString() ?: "—"
                    val precio = (i.get("precio") as? Long)?.toInt() ?: 0
                    val url = i.get("url")?.toString() ?: "—"
                    val idCategoria = i.get("idCategoria")?.toString() ?: "—"

                    listaRegistro.add("Nombre: $nombre | Código: $codigo | Precio: $$precio | URL: $url | ID Cat: $idCategoria")
                }

                adaptador.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                mostrarMensaje("Error", e.message ?: "No se pudieron cargar los Productos")
            }
    }

    //redirecciones
    fun crud_productos(view: View){
        var crud_prod= Intent(this, crud_productos::class.java)
        startActivity(crud_prod)
    }
    //redirecciones
    fun menu(view: View){
        var menus= Intent(this, MainActivity::class.java)
        startActivity(menus)
    }
    private fun mostrarMensaje(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}