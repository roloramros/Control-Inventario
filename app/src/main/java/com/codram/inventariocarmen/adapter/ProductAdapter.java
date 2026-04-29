package com.codram.inventariocarmen.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.codram.inventariocarmen.R;
import com.codram.inventariocarmen.model.InventarioConProducto;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    private List<InventarioConProducto.Product> products;
    private final OnProductActionListener listener;

    public interface OnProductActionListener {
        void onEdit(InventarioConProducto.Product product);
        void onDelete(InventarioConProducto.Product product);
    }

    public ProductAdapter(List<InventarioConProducto.Product> products, OnProductActionListener listener) {
        this.products = products;
        this.listener = listener;
    }

    public void setProducts(List<InventarioConProducto.Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto_manage, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventarioConProducto.Product product = products.get(position);
        holder.tvNombre.setText(product.Nombre);
        holder.tvDetalles.setText(String.format("%s - %s", product.Marca, product.Formato));
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "$%.2f", product.Precio));

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(product));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(product));
    }

    @Override
    public int getItemCount() {
        return products != null ? products.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDetalles, tvPrecio;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View view) {
            super(view);
            tvNombre = view.findViewById(R.id.tvNombre);
            tvDetalles = view.findViewById(R.id.tvDetalles);
            tvPrecio = view.findViewById(R.id.tvPrecio);
            btnEdit = view.findViewById(R.id.btnEdit);
            btnDelete = view.findViewById(R.id.btnDelete);
        }
    }
}