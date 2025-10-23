package com.example.codigos_productos

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.codigos_productos.models.Categorias
import com.google.firebase.firestore.FirebaseFirestore


class crud_productos : AppCompatActivity() {

    private lateinit var firebase: FirebaseFirestore
    private lateinit var codigoBarras: EditText
    private lateinit var nombreProducto: EditText
    private lateinit var precioProducto: EditText
    private lateinit var urlProducto: EditText
    private lateinit var spCategorias: Spinner

    private val listaCategoria = mutableListOf<Categorias>()
    private val listanombreCategoria = mutableListOf<String>()
    private lateinit var adaptador: ArrayAdapter<String>


    private var documentoId: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_crud_productos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        firebase = FirebaseFirestore.getInstance()
        codigoBarras = findViewById(R.id.txt_codigo_producto)
        nombreProducto = findViewById(R.id.txt_nombre_producto)
        precioProducto = findViewById(R.id.txt_precio)
        urlProducto = findViewById(R.id.txt_url)
        spCategorias = findViewById(R.id.spinner_categorias)

        adaptador = ArrayAdapter(this, android.R.layout.simple_spinner_item, listanombreCategoria)
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_item)
        spCategorias.adapter = adaptador

        cargarcomboCategorias()

        val id = intent.getStringExtra("documentoId")
        if (id != null) {
            documentoId = id
            productocargaedit(id)
        }
    }


    //FUNCIONALIDADES Y VALIDADORES
    fun crearProducto(view: View) {
        val codigo = codigoBarras.text.toString().trim()
        val nombre = nombreProducto.text.toString().trim()
        val precio = precioProducto.text.toString().trim()
        val url = urlProducto.text.toString().trim()
        val categoriaSeleccionada = spCategorias.selectedItem?.toString()?.trim() ?: ""

        if (codigo.isEmpty() || nombre.isEmpty() || precio.isEmpty() || url.isEmpty() || categoriaSeleccionada.isEmpty()) {
            mostrarAlerta("Error", "Completa todos los campos y selecciona una categoría.")
            return
        }

        val cod = codigo.replace(",", ".").toDoubleOrNull()?.toInt()
        if (cod == null) {
            mostrarAlerta("Error", "El código solo puede contener números enteros.")
            return
        }

        val precioNum = precio.replace(",", ".").toDoubleOrNull()?.toInt()
        if (precioNum == null) {
            mostrarAlerta("Error", "El precio solo puede contener números enteros.")
            return
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            mostrarAlerta("Error", "La URL debe ser válida (por ejemplo, iniciar con http:// o https://).")
            return
        }

        val categoriaObj = listaCategoria.find { it.nombre == categoriaSeleccionada }
        val idCategoria = categoriaObj?.codigo?.toString() ?: ""

        val data = hashMapOf(
            "codigo" to cod,
            "nombre" to nombre,
            "precio" to precioNum,
            "url" to url,
            "idCategoria" to idCategoria
        )

        if (documentoId == null) {
            firebase.collection("Productos")
                .whereEqualTo("nombre", nombre)
                .get()
                .addOnSuccessListener { coincidenciaNombre ->
                    if (!coincidenciaNombre.isEmpty) {
                        mostrarAlerta("Error", "Ya existe un producto con ese nombre.")
                        nombreProducto.text.clear()
                    } else {
                        firebase.collection("Productos")
                            .whereEqualTo("codigo", cod)
                            .get()
                            .addOnSuccessListener { coincidenciaCodigo ->
                                if (!coincidenciaCodigo.isEmpty) {
                                    mostrarAlerta("Error", "Ya existe un producto con ese código.")
                                    codigoBarras.text.clear()
                                } else {
                                    firebase.collection("Productos")
                                        .add(data)
                                        .addOnSuccessListener { ref ->
                                            documentoId = ref.id
                                            mostrarAlerta("Éxito", "Producto ${nombre} registrado.")
                                            limpiarForm()
                                        }
                                        .addOnFailureListener { e ->
                                            mostrarAlerta("Error", e.message ?: "No se pudo registrar.")
                                        }
                                }
                            }
                            .addOnFailureListener { e ->
                                mostrarAlerta("Error", e.message ?: "Error al verificar duplicados.")
                            }
                    }
                }
                .addOnFailureListener { e ->
                    mostrarAlerta("Error", e.message ?: "Error al verificar duplicados.")
                }
        } else {
            mostrarAlerta("Aviso", "Estás en modo edición. Usa Editar.")
        }
    }
    fun editarProducto(view: View) {
        val id = documentoId
        if (id == null) {
            mostrarAlerta("Aviso", "No hay productos para editar.")
            return
        }

        val codigo = codigoBarras.text.toString().trim()
        val nombre = nombreProducto.text.toString().trim()
        val precio = precioProducto.text.toString().trim()
        val url = urlProducto.text.toString().trim()
        val categoriaSeleccionada = spCategorias.selectedItem?.toString()?.trim() ?: ""

        if (codigo.isEmpty() || nombre.isEmpty() || precio.isEmpty() || url.isEmpty() || categoriaSeleccionada.isEmpty()) {
            mostrarAlerta("Error", "Completa todos los campos y selecciona una categoría.")
            return
        }

        val cod = codigo.replace(",", ".").toDoubleOrNull()?.toInt()
        if (cod == null) {
            mostrarAlerta("Error", "El código debe tener números enteros.")
            return
        }

        val precioNum = precio.replace(",", ".").toDoubleOrNull()?.toInt()
        if (precioNum == null) {
            mostrarAlerta("Error", "El precio debe tener números enteros.")
            return
        }
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            mostrarAlerta("Error", "La URL debe ser válida (por ejemplo, iniciar con http:// o https://).")
            return
        }

        val categoriaObj = listaCategoria.find { it.nombre == categoriaSeleccionada }
        val idCategoria = categoriaObj?.codigo?.toString() ?: ""

        val data = hashMapOf(
            "codigo" to cod,
            "nombre" to nombre,
            "precio" to precioNum,
            "url" to url,
            "idCategoria" to idCategoria
        )

        // VERFICADOR DE DUPLICADOS
        firebase.collection("Productos")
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
                    mostrarAlerta("Error", "Ya existe un producto con ese nombre.")
                } else {
                    firebase.collection("Productos")
                        .whereEqualTo("codigo", cod)
                        .get()
                        .addOnSuccessListener { coincidenciaCodigo ->
                            var existeCodigo = false
                            for (recorrido in coincidenciaCodigo) {
                                if (recorrido.id != id) {
                                    existeCodigo = true
                                }
                            }

                            if (existeCodigo) {
                                mostrarAlerta("Error", "Ya existe un producto con ese código.")
                            } else {
                                firebase.collection("Productos")
                                    .document(id)
                                    .set(data)
                                    .addOnSuccessListener {
                                        mostrarAlerta("Éxito", "Producto ${nombre} modificado.")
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

    //CARGA DE LISTVIEW A MIS CUADROS DE TEXTO Y SPINNER
    private fun productocargaedit(id: String) {
        firebase.collection("Productos")
            .document(id)
            .get()
            .addOnSuccessListener { i ->
                if (i.exists()) {
                    val codigo = (i.getLong("codigo") ?: i.getDouble("codigo")?.toLong())?.toInt() ?: 0
                    val nombre = i.getString("nombre") ?: ""
                    val precio = (i.getLong("precio") ?: i.getDouble("precio")?.toLong())?.toInt() ?: 0
                    val url = i.getString("url") ?: ""
                    val idCategoria = i.getString("idCategoria") ?: ""

                    codigoBarras.setText(codigo.toString())
                    nombreProducto.setText(nombre)
                    precioProducto.setText(precio.toString())
                    urlProducto.setText(url)

                    val pos = listaCategoria.indexOfFirst { it.codigo.toString() == idCategoria }
                    if (pos != -1) {
                        spCategorias.setSelection(pos + 1)
                    } else {
                        spCategorias.setSelection(0)
                    }
                } else {
                    mostrarAlerta("Aviso", "No se encontró el producto.")
                }
            }
            .addOnFailureListener { e ->
                mostrarAlerta("Error", e.message ?: "No se pudo cargar el producto")
            }
    }



    //UTILIDADES
    private fun mostrarAlerta(titulo: String, mensaje: String) {
        val b = AlertDialog.Builder(this)
        b.setTitle(titulo)
        b.setMessage(mensaje)
        b.setPositiveButton("Aceptar", null)
        b.create().show()
    }
    private fun cargarcomboCategorias() {
        firebase.collection("Categorias")
            .get()
            .addOnSuccessListener { coincidencia ->
                listanombreCategoria.clear()
                listanombreCategoria.add("Seleccione una Categoria(ESTA NO)")

                listaCategoria.clear()
                for (i in coincidencia) {
                    val nombre = i.getString("nombre") ?: ""
                    val codigo = i.getDouble("codigo")?.toInt() ?: 0
                    listaCategoria.add(Categorias(nombre, codigo))
                    listanombreCategoria.add(nombre)
                }
                adaptador.notifyDataSetChanged()
            }
            .addOnFailureListener { e ->
                mostrarAlerta("Error", e.message ?: "No se pudieron cargar las categorías")
            }
    }

    fun limpiarForm(){
        codigoBarras.text.clear()
        nombreProducto.text.clear()
        precioProducto.text.clear()
        urlProducto.text.clear()
        spCategorias.setSelection(0)
    }
        //redirecciones
        fun list_productos(view: View) {
            var list_prod = Intent(this, list_productos::class.java)
            startActivity(list_prod)
        }

        //redirecciones
        fun menu(view: View) {
            var menus = Intent(this, MainActivity::class.java)
            startActivity(menus)
        }

}
