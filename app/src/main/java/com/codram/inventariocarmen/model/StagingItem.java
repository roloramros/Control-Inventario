package com.codram.inventariocarmen.model;

/**
 * Clase temporal para manejar productos que se van a añadir al inventario
 * antes de enviarlos a la base de datos.
 */
public class StagingItem {
    public InventarioConProducto.Product product;
    public int quantity;

    public StagingItem(InventarioConProducto.Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public float getSubtotal() {
        return product.Precio * quantity;
    }
}