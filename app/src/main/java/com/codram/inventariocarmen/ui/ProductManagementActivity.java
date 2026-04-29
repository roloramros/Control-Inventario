package com.codram.inventariocarmen.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.codram.inventariocarmen.R;
import com.codram.inventariocarmen.adapter.ProductAdapter;
import com.codram.inventariocarmen.databinding.ActivityProductManagementBinding;
import com.codram.inventariocarmen.model.InventarioConProducto;
import com.codram.inventariocarmen.network.InventarioService;
import com.codram.inventariocarmen.network.SupabaseClient;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductManagementActivity extends AppCompatActivity implements ProductAdapter.OnProductActionListener {

    private ActivityProductManagementBinding binding;
    private ProductAdapter adapter;
    private InventarioService inventarioService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityProductManagementBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(new ArrayList<>(), this);
        binding.recyclerView.setAdapter(adapter);

        inventarioService = SupabaseClient.getInstance(this).getRestClient().create(InventarioService.class);

        binding.fabAdd.setOnClickListener(v -> showProductDialog(null));

        loadProducts();
    }

    private void loadProducts() {
        inventarioService.getAllProductos().enqueue(new Callback<List<InventarioConProducto.Product>>() {
            @Override
            public void onResponse(Call<List<InventarioConProducto.Product>> call, Response<List<InventarioConProducto.Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setProducts(response.body());
                } else {
                    Toast.makeText(ProductManagementActivity.this, "Error al cargar productos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<InventarioConProducto.Product>> call, Throwable t) {
                Toast.makeText(ProductManagementActivity.this, "Falla de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showProductDialog(InventarioConProducto.Product product) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        TextInputEditText etNombre = dialogView.findViewById(R.id.etNombre);
        TextInputEditText etPrecio = dialogView.findViewById(R.id.etPrecio);
        TextInputEditText etFormato = dialogView.findViewById(R.id.etFormato);
        TextInputEditText etMarca = dialogView.findViewById(R.id.etMarca);

        if (product != null) {
            etNombre.setText(product.Nombre);
            etPrecio.setText(String.valueOf(product.Precio));
            etFormato.setText(product.Formato);
            etMarca.setText(product.Marca);
        }

        new AlertDialog.Builder(this)
                .setTitle(product == null ? "Añadir Nuevo Producto" : "Editar Producto")
                .setView(dialogView)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String precioStr = etPrecio.getText().toString().trim();
                    String formato = etFormato.getText().toString().trim();
                    String marca = etMarca.getText().toString().trim();

                    if (nombre.isEmpty() || precioStr.isEmpty()) {
                        Toast.makeText(this, "Nombre y Precio son obligatorios", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    float precio = Float.parseFloat(precioStr);
                    if (product == null) {
                        addProduct(nombre, precio, formato, marca);
                    } else {
                        updateProduct(product.id, nombre, precio, formato, marca);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void addProduct(String nombre, float precio, String formato, String marca) {
        Map<String, Object> body = new HashMap<>();
        body.put("Nombre", nombre);
        body.put("Precio", precio);
        body.put("Formato", formato);
        body.put("Marca", marca);

        inventarioService.insertProducto(body).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductManagementActivity.this, "Producto añadido", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(ProductManagementActivity.this, "Error al añadir", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(ProductManagementActivity.this, "Falla de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateProduct(long id, String nombre, float precio, String formato, String marca) {
        Map<String, Object> body = new HashMap<>();
        body.put("Nombre", nombre);
        body.put("Precio", precio);
        body.put("Formato", formato);
        body.put("Marca", marca);

        inventarioService.updateProducto("eq." + id, body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductManagementActivity.this, "Producto actualizado", Toast.LENGTH_SHORT).show();
                    loadProducts();
                } else {
                    Toast.makeText(ProductManagementActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ProductManagementActivity.this, "Falla de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onEdit(InventarioConProducto.Product product) {
        showProductDialog(product);
    }

    @Override
    public void onDelete(InventarioConProducto.Product product) {
        // Check if product is in inventory first
        inventarioService.checkProductInInventario("eq." + product.id, "id").enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isEmpty()) {
                        confirmDelete(product);
                    } else {
                        Toast.makeText(ProductManagementActivity.this, "No se puede eliminar: el producto está en el inventario activo", Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(ProductManagementActivity.this, "Error al verificar inventario", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDelete(InventarioConProducto.Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Producto")
                .setMessage("¿Estás seguro de que deseas eliminar " + product.Nombre + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    inventarioService.deleteProducto("eq." + product.id).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                Toast.makeText(ProductManagementActivity.this, "Producto eliminado", Toast.LENGTH_SHORT).show();
                                loadProducts();
                            } else {
                                Toast.makeText(ProductManagementActivity.this, "Error al eliminar", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(ProductManagementActivity.this, "Falla de red", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}