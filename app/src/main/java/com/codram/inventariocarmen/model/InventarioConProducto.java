package com.codram.inventariocarmen.model;

public class InventarioConProducto {
    public long id;
    public long id_producto;
    public int Anterior;
    public Integer Actual;
    public Product Productos;

    public static class Product {
        public long id;
        public String Nombre;
        public float Precio;
        public String Formato;
        public String Marca;
    }

    public String getNombreCompleto() {
        return Productos != null ? Productos.Nombre + " " + Productos.Formato : "";
    }
}
