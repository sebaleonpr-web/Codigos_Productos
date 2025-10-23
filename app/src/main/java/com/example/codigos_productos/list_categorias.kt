package com.example.codigos_productos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.example.codigos_productos.models.Categorias

class list_categorias : AppCompatActivity() {

    private lateinit var firebase: FirebaseFirestore
    private lateinit var lvCategorias: ListView


    private val listaCategorias = mutableListOf<Categorias>()
    private val listaIds = mutableListOf<String>()
    private val listaRegistro = mutableListOf<String>()
    private lateinit var adaptador: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list_categorias)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        firebase = FirebaseFirestore.getInstance()

        lvCategorias = findViewById(R.id.listviewCategorias)
        adaptador = ArrayAdapter(this, android.R.layout.simple_list_item_1, listaRegistro)
        lvCategorias.adapter = adaptador

        cargarCategoria()

        lvCategorias.setOnItemLongClickListener { _, _, position, _ -> val documentoId = listaIds[position]

            AlertDialog.Builder(this)
                .setTitle("¿Qué acción deseas realizar?")
                .setPositiveButton("Eliminar") { _, _ ->
                    AlertDialog.Builder(this)
                        .setTitle("¿Seguro de eliminar?")
                        .setPositiveButton("Eliminar") { _, _ ->
                            eliminarCategoria(documentoId)
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                }
                .setNegativeButton("Editar") { _, _ ->
                    val intentEditar = Intent(this, crud_categorias::class.java)
                    intentEditar.putExtra("documentoId", documentoId)
                    startActivity(intentEditar)
                }
                .setNeutralButton("Cancelar", null)
                .show()

            true
        }
    }


    //redirecciones
    fun crud_categorias(view: View) {
        var crud_cat = Intent(this, crud_categorias::class.java)
        startActivity(crud_cat)
    }

    //redirecciones
    fun menu(view: View) {
        var menus = Intent(this, MainActivity::class.java)
        startActivity(menus)
    }

    //Eliminar
    private fun eliminarCategoria(documentoId: String) {
        firebase.collection("Categorias")
            .document(documentoId)
            .delete()
            .addOnSuccessListener {
                mostrarMensaje("Éxito", "Categoria eliminado.")
                cargarCategoria()
            }
            .addOnFailureListener {
                mostrarMensaje("Error", "No se pudo eliminar la Categoria.")
            }
    }

    //Cargar
    private fun cargarCategoria() {
        firebase.collection("Categorias")
            .get()
            .addOnSuccessListener { Cargas ->
                listaCategorias.clear()
                listaIds.clear()
                listaRegistro.clear()

                for (i in Cargas) {
                    val j = i.toObject(Categorias::class.java)
                    listaCategorias.add(j)
                    listaIds.add(i.id)

                    val codigo = (i.get("codigo") as? Long)?.toInt() ?: 0
                    val nombre = i.get("nombre")?.toString() ?: "—"
                    listaRegistro.add(" $nombre |$codigo")
                }

                adaptador.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                mostrarMensaje("Error", e.message ?: "No se pudieron cargar las Categorias")
            }
    }


    private fun mostrarMensaje(titulo: String, mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensaje)
            .setPositiveButton("Aceptar", null)
            .show()
    }
}
