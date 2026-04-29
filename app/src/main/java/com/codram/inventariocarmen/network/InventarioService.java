package com.codram.inventariocarmen.network;

import com.codram.inventariocarmen.model.InventarioConProducto;
import com.google.gson.JsonObject;
import retrofit2.Call;
import retrofit2.http.*;
import java.util.List;
import java.util.Map;

public interface InventarioService {
    @GET("Inventario?select=*,Productos(*)&order=Productos(Nombre).asc")
    Call<List<InventarioConProducto>> getInventario();

    @PATCH("Inventario")
    Call<Void> updateActual(@Query("id") String idFilter, @Body JsonObject body);

    @Headers("Prefer: return=representation")
    @POST("Productos")
    Call<List<Map<String, Object>>> insertProducto(@Body Map<String, Object> body);

    @POST("Inventario")
    Call<Void> insertInventario(@Body Map<String, Object> body);

    @GET("Productos?order=Nombre.asc")
    Call<List<InventarioConProducto.Product>> getAllProductos();

    @PATCH("Productos")
    Call<Void> updateProducto(@Query("id") String idFilter, @Body Map<String, Object> body);

    @DELETE("Productos")
    Call<Void> deleteProducto(@Query("id") String idFilter);

    @DELETE("Inventario")
    Call<Void> deleteInventario(@Query("id") String idFilter);

    @GET("Inventario")
    Call<List<Map<String, Object>>> checkProductInInventario(@Query("id_producto") String idFilter, @Query("select") String select);
}
