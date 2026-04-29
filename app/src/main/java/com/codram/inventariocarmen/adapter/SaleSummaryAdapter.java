package com.codram.inventariocarmen.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.codram.inventariocarmen.R;
import com.codram.inventariocarmen.model.InventarioConProducto;
import java.util.List;
import java.util.Locale;

public class SaleSummaryAdapter extends RecyclerView.Adapter<SaleSummaryAdapter.ViewHolder> {

    private final List<InventarioConProducto> items;

    public SaleSummaryAdapter(List<InventarioConProducto> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sale_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventarioConProducto item = items.get(position);
        int sold = item.Anterior - (item.Actual != null ? item.Actual : 0);
        float unitPrice = (item.Productos != null) ? item.Productos.Precio : 0;
        float subtotal = sold * unitPrice;

        holder.tvNombre.setText(item.getNombreCompleto());
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "$%.2f", unitPrice));
        holder.tvCantidad.setText(String.valueOf(sold));
        holder.tvSubtotal.setText(String.format(Locale.getDefault(), "$%.2f", subtotal));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvPrecio, tvCantidad, tvSubtotal;

        ViewHolder(View view) {
            super(view);
            tvNombre = view.findViewById(R.id.tvNombre);
            tvPrecio = view.findViewById(R.id.tvPrecio);
            tvCantidad = view.findViewById(R.id.tvCantidad);
            tvSubtotal = view.findViewById(R.id.tvSubtotal);
        }
    }
}