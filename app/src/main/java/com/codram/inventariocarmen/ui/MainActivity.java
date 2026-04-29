package com.codram.inventariocarmen.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.codram.inventariocarmen.R;
import com.codram.inventariocarmen.adapter.InventarioAdapter;
import com.codram.inventariocarmen.adapter.StagingAdapter;
import com.codram.inventariocarmen.databinding.ActivityMainBinding;
import com.codram.inventariocarmen.model.InventarioConProducto;
import com.codram.inventariocarmen.model.StagingItem;
import com.codram.inventariocarmen.network.InventarioService;
import com.codram.inventariocarmen.network.SupabaseClient;
import com.google.android.material.textfield.TextInputEditText;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private InventarioAdapter adapter;
    private InventarioService inventarioService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return windowInsets;
        });

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        adapter = new InventarioAdapter(new ArrayList<>());
        binding.recyclerView.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::loadData);

        inventarioService = SupabaseClient.getInstance(this).getRestClient().create(InventarioService.class);

        binding.fabSaveAll.setOnClickListener(v -> saveAllChanges());

        loadData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_add_product) {
            startActivity(new Intent(this, ProductManagementActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_add_to_inventory) {
            handleAddToInventory();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void handleAddToInventory() {
        binding.swipeRefresh.setRefreshing(true);
        inventarioService.getAllProductos().enqueue(new Callback<List<InventarioConProducto.Product>>() {
            @Override
            public void onResponse(Call<List<InventarioConProducto.Product>> call, Response<List<InventarioConProducto.Product>> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    showBatchAddInventoryDialog(response.body());
                } else {
                    Toast.makeText(MainActivity.this, "Error al cargar catálogo", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<InventarioConProducto.Product>> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(MainActivity.this, "Falla de red", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showBatchAddInventoryDialog(List<InventarioConProducto.Product> allProducts) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_batch_add_inventory, null);
        Spinner spinner = dialogView.findViewById(R.id.spinnerProductos);
        TextInputEditText etCantidad = dialogView.findViewById(R.id.etCantidad);
        ImageButton btnAddToList = dialogView.findViewById(R.id.btnAddToList);
        androidx.recyclerview.widget.RecyclerView rvStaging = dialogView.findViewById(R.id.rvStaging);
        android.widget.TextView tvTotalStaging = dialogView.findViewById(R.id.tvTotalStaging);

        List<StagingItem> stagingItems = new ArrayList<>();
        final StagingAdapter[] stagingAdapter = {null};
        stagingAdapter[0] = new StagingAdapter(stagingItems, position -> {
            stagingItems.remove(position);
            stagingAdapter[0].notifyDataSetChanged();
            updateStagingTotal(stagingItems, tvTotalStaging);
        });

        // Configurar Spinner
        List<String> productNames = new ArrayList<>();
        productNames.add("...Seleccione un Producto");
        for (InventarioConProducto.Product p : allProducts) {
            productNames.add(p.Nombre + " (" + p.Formato + ")");
        }
        ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, productNames);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapterSpinner);

        // Configurar RecyclerView
        rvStaging.setLayoutManager(new LinearLayoutManager(this));
        rvStaging.setAdapter(stagingAdapter[0]);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .setPositiveButton("Aceptar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        btnAddToList.setOnClickListener(v -> {
            int pos = spinner.getSelectedItemPosition();
            String cantStr = etCantidad.getText().toString().trim();
            if (pos == 0 || cantStr.isEmpty()) return;

            int cantidad = Integer.parseInt(cantStr);
            InventarioConProducto.Product product = allProducts.get(pos - 1);

            // Evitar duplicados en la lista local
            boolean found = false;
            for (StagingItem si : stagingItems) {
                if (si.product.id == product.id) {
                    si.quantity += cantidad;
                    found = true;
                    break;
                }
            }
            if (!found) stagingItems.add(new StagingItem(product, cantidad));

            stagingAdapter[0].notifyDataSetChanged();
            etCantidad.setText("");
            spinner.setSelection(0);
            updateStagingTotal(stagingItems, tvTotalStaging);
        });

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (stagingItems.isEmpty()) {
                Toast.makeText(this, "La lista está vacía", Toast.LENGTH_SHORT).show();
                return;
            }
            processBatchUpdate(stagingItems, dialog);
        });
    }

    private void updateStagingTotal(List<StagingItem> items, android.widget.TextView tvTotal) {
        float total = 0;
        for (StagingItem item : items) total += item.getSubtotal();
        tvTotal.setText(String.format(Locale.getDefault(), "Total a Cargar: $%.2f", total));
    }

    private void processBatchUpdate(List<StagingItem> stagingItems, AlertDialog dialog) {
        binding.swipeRefresh.setRefreshing(true);
        final int[] remaining = {stagingItems.size()};

        for (StagingItem item : stagingItems) {
            // Lógica inteligente: Verificar si ya existe en inventario para SUMAR
            inventarioService.checkProductInInventario("eq." + item.product.id, "*").enqueue(new Callback<List<Map<String, Object>>>() {
                @Override
                public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        if (response.body().isEmpty()) {
                            insertNewInventoryBatch(item.product.id, item.quantity, remaining, stagingItems.size(), dialog);
                        } else {
                            long invId = ((Double) response.body().get(0).get("id")).longValue();
                            int currentAnt = ((Double) response.body().get(0).get("Anterior")).intValue();
                            updateExistingInventoryBatch(invId, currentAnt + item.quantity, remaining, stagingItems.size(), dialog);
                        }
                    }
                }

                @Override
                public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                    checkBatchFinished(remaining, stagingItems.size(), dialog);
                }
            });
        }
    }

    private void insertNewInventoryBatch(long productId, int qty, int[] remaining, int total, AlertDialog dialog) {
        Map<String, Object> body = new HashMap<>();
        body.put("id_producto", productId);
        body.put("Anterior", qty);
        inventarioService.insertInventario(body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                checkBatchFinished(remaining, total, dialog);
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                checkBatchFinished(remaining, total, dialog);
            }
        });
    }

    private void updateExistingInventoryBatch(long invId, int qty, int[] remaining, int total, AlertDialog dialog) {
        JsonObject body = new JsonObject();
        body.addProperty("Anterior", qty);
        inventarioService.updateActual("eq." + invId, body).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                checkBatchFinished(remaining, total, dialog);
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                checkBatchFinished(remaining, total, dialog);
            }
        });
    }

    private void checkBatchFinished(int[] remaining, int total, AlertDialog dialog) {
        synchronized (remaining) {
            remaining[0]--;
            if (remaining[0] == 0) {
                binding.swipeRefresh.setRefreshing(false);
                Toast.makeText(this, "Proceso finalizado", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                loadData();
            }
        }
    }

    private void saveAllChanges() {
        List<InventarioConProducto> items = adapter.getItems();
        List<InventarioConProducto> modifiedItems = new ArrayList<>();
        
        for (InventarioConProducto item : items) {
            // Caso 1: El producto se agotó (Actual es 0). Se considera vendido todo lo Anterior.
            // Caso 2: El producto tuvo cambios pero sigue en existencia (Actual != Anterior).
            if (item.Actual != null && (item.Actual == 0 || item.Actual != item.Anterior)) {
                modifiedItems.add(item);
            }
        }

        if (modifiedItems.isEmpty()) {
            Toast.makeText(this, "No hay cambios o ventas para procesar", Toast.LENGTH_SHORT).show();
            return;
        }

        showSaleSummaryDialog(modifiedItems);
    }

    private void showSaleSummaryDialog(List<InventarioConProducto> modifiedItems) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_sale_summary, null);
        androidx.recyclerview.widget.RecyclerView rvSummary = dialogView.findViewById(R.id.rvSummary);
        android.widget.TextView tvTotalVenta = dialogView.findViewById(R.id.tvTotalVenta);

        rvSummary.setLayoutManager(new LinearLayoutManager(this));
        com.codram.inventariocarmen.adapter.SaleSummaryAdapter summaryAdapter = new com.codram.inventariocarmen.adapter.SaleSummaryAdapter(modifiedItems);
        rvSummary.setAdapter(summaryAdapter);

        double totalVenta = 0;
        for (InventarioConProducto item : modifiedItems) {
            // Cantidad vendida = Stock Anterior - Stock Actual (si Actual es 0, vendió todo)
            int sold = item.Anterior - (item.Actual != null ? item.Actual : 0);
            // Evitamos mostrar cantidades negativas si el usuario aumentó el stock por error
            if (sold < 0) sold = 0; 

            if (item.Productos != null) {
                totalVenta += sold * item.Productos.Precio;
            }
        }
        tvTotalVenta.setText(String.format(java.util.Locale.getDefault(), "Total Venta: $%.2f", totalVenta));

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(false)
                .setPositiveButton("Aceptar", (dialog, which) -> performBulkUpdate(modifiedItems))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void performBulkUpdate(List<InventarioConProducto> modifiedItems) {
        android.util.Log.d("DEBUG_SAVE", "Iniciando procesamiento de " + modifiedItems.size() + " productos.");
        binding.swipeRefresh.setRefreshing(true);
        
        final int[] remaining = {modifiedItems.size()};
        final int[] successCount = {0};

        for (InventarioConProducto item : modifiedItems) {
            String idFilter = "eq." + item.id;
            Call<Void> call;

            if (item.Actual != null && item.Actual == 0) {
                // Si el stock quedó en 0, eliminamos el registro de la tabla Inventario
                android.util.Log.d("DEBUG_SAVE", "Eliminando de Inventario por stock 0: ID " + item.id);
                call = inventarioService.deleteInventario(idFilter);
            } else {
                // Si tiene stock, actualizamos la columna Anterior con el valor Actual
                JsonObject body = new JsonObject();
                body.addProperty("Anterior", item.Actual);
                android.util.Log.d("DEBUG_SAVE", "Actualizando Anterior: ID " + item.id + " -> " + item.Actual);
                call = inventarioService.updateActual(idFilter, body);
            }

            call.enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    synchronized (remaining) {
                        remaining[0]--;
                        if (response.isSuccessful()) {
                            successCount[0]++;
                        } else {
                            android.util.Log.e("DEBUG_SAVE", "Error en ID " + item.id + ": " + response.code());
                        }

                        if (remaining[0] == 0) {
                            onBulkSaveFinished(successCount[0], modifiedItems.size());
                        }
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    synchronized (remaining) {
                        remaining[0]--;
                        android.util.Log.e("DEBUG_SAVE", "Falla de red en ID " + item.id, t);
                        if (remaining[0] == 0) {
                            onBulkSaveFinished(successCount[0], modifiedItems.size());
                        }
                    }
                }
            });
        }
    }

    private void onBulkSaveFinished(int successCount, int total) {
        binding.swipeRefresh.setRefreshing(false);
        String message = "Guardados " + successCount + " de " + total + " cambios.";
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        android.util.Log.d("DEBUG_SAVE", message);
        if (successCount > 0) {
            loadData(); // Recargar para confirmar cambios
        }
    }

    private void loadData() {
        binding.swipeRefresh.setRefreshing(true);
        inventarioService.getInventario().enqueue(new Callback<List<InventarioConProducto>>() {
            @Override
            public void onResponse(Call<List<InventarioConProducto>> call, Response<List<InventarioConProducto>> response) {
                binding.swipeRefresh.setRefreshing(false);
                if (response.isSuccessful() && response.body() != null) {
                    List<InventarioConProducto> items = response.body();
                    android.util.Log.d("DEBUG_APP", "Registros recibidos: " + items.size());
                    adapter.setItems(items);
                    updateTotalBudget(items);
                    if (items.isEmpty()) {
                        Toast.makeText(MainActivity.this, "La base de datos devolvió una lista vacía", Toast.LENGTH_LONG).show();
                    }
                } else {
                    String errorMsg = "Error al cargar datos: " + response.code();
                    try {
                        if (response.errorBody() != null) {
                            errorMsg += " - " + response.errorBody().string();
                        }
                    } catch (java.io.IOException e) {
                        e.printStackTrace();
                    }
                    android.util.Log.e("DEBUG_APP", errorMsg);
                    if (response.code() == 401) {
                        handleSessionExpired();
                    } else {
                        Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<List<InventarioConProducto>> call, Throwable t) {
                binding.swipeRefresh.setRefreshing(false);
                android.util.Log.e("DEBUG_APP", "Falla de red", t);
                Toast.makeText(MainActivity.this, "Falla de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateTotalBudget(List<InventarioConProducto> items) {
        double total = 0;
        for (InventarioConProducto item : items) {
            if (item.Productos != null) {
                total += item.Anterior * item.Productos.Precio;
            }
        }
        binding.tvTotalPresupuesto.setText(String.format(java.util.Locale.getDefault(), "Presupuesto: $%.2f", total));
    }

    private void handleSessionExpired() {
        SupabaseClient.getInstance(this).clearToken();
        Toast.makeText(this, "Sesión expirada. Por favor, inicia sesión de nuevo.", Toast.LENGTH_LONG).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
    }
}
