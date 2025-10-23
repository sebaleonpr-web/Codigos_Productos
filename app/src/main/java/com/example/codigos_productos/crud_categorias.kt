package com.example.codigos_productos
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.firestore.FirebaseFirestore

class crud_categorias : AppCompatActivity() {

    private lateinit var firebase: FirebaseFirestore
    private lateinit var txtcodcategoria: EditText
    private lateinit var txtnombrecategoria: EditText
    private var documentoId: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crud_categorias)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firebase = FirebaseFirestore.getInstance()
        txtcodcategoria = findViewById(R.id.txt_codigo_categoria)
        txtnombrecategoria = findViewById(R.id.txt_nombre_categoria)

        val id = intent.getStringExtra("documentoId")
        if (id != null) {
            documentoId = id
            categoriacargaedit(id)
        }
    }
    ///////////////////////////////////////////////////////////////////////////////
    fun crearCategorias(view: View) {
        val codigo = txtcodcategoria.text.toString().trim()
        val nombre = txtnombrecategoria.text.toString().trim()

        if (codigo.isEmpty() || nombre.isEmpty()) {
            mostrarAlerta("Error", "Completa todos los campos")
            return
        }

        val cat = codigo.replace(",", ".").toDoubleOrNull()?.toInt()
        if (cat == null) {
            mostrarAlerta("Error", "El codigo solo puede contener numeros enteros")
            return
        }

        val data = hashMapOf(
            "nombre" to nombre,
            "codigo" to cat
        )

        //VERIFICADOR DE DUPLICADOS
        if (documentoId == null) {
            firebase.collection("Categorias")
                .whereEqualTo("nombre", nombre)
                .get()
                .addOnSuccessListener { coincidenciaNombre ->
                    if (!coincidenciaNombre.isEmpty){
                        mostrarAlerta("Error", "Ya existe una categoría con ese nombre.")
                        txtnombrecategoria.text.clear()
                    } else {
                        firebase.collection("Categorias")
                            .whereEqualTo("codigo", cat)
                            .get()
                            .addOnSuccessListener { coincidenciaCodigo ->
                                if (!coincidenciaCodigo.isEmpty) {
                                    mostrarAlerta("Error", "Ya existe una categoría con ese codigo.")
                                    txtcodcategoria.text.clear()
                                } else {
                                    // Crea
                                    firebase.collection("Categorias")
                                        .add(data)
                                        .addOnSuccessListener { ref ->
                                            documentoId = ref.id
                                            mostrarAlerta("Exito", "Categoría ${nombre} registrada")
                                            limpiarForm()
                                        }
                                        .addOnFailureListener { e ->
                                            mostrarAlerta("Error", e.message ?: "No se pudo registrar.")
                                        }
                                }
                            }
                            .addOnFailureListener { e ->
                                mostrarAlerta("Error", e.message ?: "Error al verificar duplicados")
                            }
                    }
                }
                .addOnFailureListener { e ->
                    mostrarAlerta("Error", e.message ?: "Error al verificar duplicados")
                }
            //Error si presiono boton editar
        } else {
            mostrarAlerta("Aviso", "Estás en modo edición. Usa Editar.")
        }
    }

    ///////////////////////////////////////////////////////////////////////////////


    fun editarCategorias(view: View) {
        val id = documentoId
        if (id == null) {
            mostrarAlerta("Aviso", "No hay Categorias para editar.")
            return
        }

        val codigo = txtcodcategoria.text.toString().trim()
        val nombre = txtnombrecategoria.text.toString().trim()

        if (codigo.isEmpty() || nombre.isEmpty()) {
            mostrarAlerta("Error", "Completa todos los campos.")
            return
        }

        val cat = codigo.replace(",", ".").toDoubleOrNull()?.toInt()
        if (cat == null) {
            mostrarAlerta("Error", "El codigo debe tener números enteros.")
            return
        }

        val data = hashMapOf(
            "nombre" to nombre,
            "codigo" to cat,
        )
        //Verificador de duplicados
        firebase.collection("Categorias")
            .whereEqualTo("nombre", nombre)
            .get()
            .addOnSuccessListener { coincidenciaNombre ->
                var existeNombre = false
                for (recorrido in coincidenciaNombre) {
                    if (recorrido.id != id) {
                        existeNombre = true
                    }
                }
                if (existeNombre) {
                    mostrarAlerta("Error", "Ya existe una categoría con ese nombre.")
                } else {
                    firebase.collection("Categorias")
                        .whereEqualTo("codigo", cat)
                        .get()
                        .addOnSuccessListener { coincidenciaCodigo ->
                            var existeCodigo = false
                            for (recorrido in coincidenciaCodigo) {
                                //Revisa si el codigo existe en la base de datos
                                //Se pasa por alto el que ya tengo escrito
                                if (recorrido.id != id) {
                                    existeCodigo = true
                                }
                            }
                            if (existeCodigo) {
                                mostrarAlerta("Error", "Ya existe una categoría con ese código.")
                            } else {
                                //Guarda el editado, solo presionando el Editar
                                firebase.collection("Categorias")
                                    .document(id)
                                    .set(data)
                                    .addOnSuccessListener {
                                        mostrarAlerta("Éxito", "Categoria ${nombre} modificada.")
                                        limpiarForm()
                                    }
                                    .addOnFailureListener { e ->
                                        mostrarAlerta("Error", e.message ?: "No se pudo modificar.")
                                    }
                            }
                        }
                }
            }
    }

    //UTILIDADES
    private fun categoriacargaedit(id: String) {
        firebase.collection("Categorias")
            .document(id)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val nombre = doc.getString("nombre") ?: ""
                    val codigo = doc.getDouble("codigo")?.toInt() ?: 0
                    txtnombrecategoria.setText(nombre)
                    txtcodcategoria.setText(codigo.toString())
                } else {
                    mostrarAlerta("Aviso", "No se encontró la categoría.")
                }
            }
            .addOnFailureListener { e ->
                mostrarAlerta("Error", e.message ?: "No se pudo cargar la categoria")
            }
    }

    ///////////////////////////////////////////////////////////////////////////////
    private fun limpiarForm() {
        txtcodcategoria.text.clear()
        txtnombrecategoria.text.clear()
    }
    ///////////////////////////////////////////////////////////////////////////////
    private fun mostrarAlerta(titulo: String, mensaje: String) {
        val b = AlertDialog.Builder(this)
        b.setTitle(titulo)
        b.setMessage(mensaje)
        b.setPositiveButton("Aceptar", null)
        b.create().show()
    }
    //redirecciones
    fun list_cat(view: View){
        var list_cat= Intent(this, list_categorias::class.java)
        startActivity(list_cat)
    }
    //redirecciones
    fun menu(view: View){
        var menus= Intent(this, MainActivity::class.java)
        startActivity(menus)
    }

}

