package com.example.codigos_productos.models

data class Productos (
        var codigo: Int? = null,
        var nombre: String? = null,
        var precio: Int? = null,
        var url: String? = null,
        var idCategoria: String? = null,
)