package com.example.codigos_productos

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    //redirecciones
    fun crud_categorias (view: View){
        var crud_cat= Intent(this, crud_categorias::class.java)
        startActivity(crud_cat)
    }
    fun list_categorias(view: View){
        var list_cat= Intent(this, list_categorias::class.java)
        startActivity(list_cat)
    }
    fun crud_productos(view: View){
        var crud_cat= Intent(this, crud_productos::class.java)
        startActivity(crud_cat)
    }
    fun list_productos (view: View){
        var list_prod =Intent(this,list_productos::class.java)
        startActivity(list_prod)
    }


}