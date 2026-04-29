package com.codram.inventariocarmen.adapter;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.codram.inventariocarmen.databinding.ItemInventarioBinding;
import com.codram.inventariocarmen.model.InventarioConProducto;
import java.util.List;

public class InventarioAdapter extends RecyclerView.Adapter<InventarioAdapter.ViewHolder> {

    private List<InventarioConProducto> items;

    public InventarioAdapter(List<InventarioConProducto> items) {
        this.items = items;
    }

    public void setItems(List<InventarioConProducto> items) {
        for (InventarioConProducto item : items) {
            // Si Actual es null (recién cargado de DB), lo inicializamos con el valor de Anterior
            if (item.Actual == null) {
                item.Actual = item.Anterior;
            }
        }
        this.items = items;
        notifyDataSetChanged();
    }

    public List<InventarioConProducto> getItems() {
        return items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInventarioBinding binding = ItemInventarioBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventarioConProducto item = items.get(position);
        holder.binding.tvNombre.setText(item.getNombreCompleto());
        holder.binding.tvPrecio.setText(item.Productos != null ? String.valueOf(item.Productos.Precio) : "0.0");
        holder.binding.tvAnterior.setText(String.valueOf(item.Anterior));
        
        // Remove existing listener to avoid recursion issues
        holder.binding.etActual.removeTextChangedListener(holder.textWatcher);
        
        holder.binding.etActual.setText(item.Actual != null ? String.valueOf(item.Actual) : "");
        
        // Re-attach listener
        holder.textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() > 0) {
                    try {
                        item.Actual = Integer.parseInt(s.toString());
                    } catch (NumberFormatException e) {
                        item.Actual = null;
                    }
                } else {
                    item.Actual = null;
                }
            }
        };
        holder.binding.etActual.addTextChangedListener(holder.textWatcher);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemInventarioBinding binding;
        TextWatcher textWatcher;

        ViewHolder(ItemInventarioBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
