package com.codram.inventariocarmen.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.codram.inventariocarmen.R;
import com.codram.inventariocarmen.model.StagingItem;
import java.util.List;
import java.util.Locale;

public class StagingAdapter extends RecyclerView.Adapter<StagingAdapter.ViewHolder> {

    private final List<StagingItem> items;
    private final OnItemRemoveListener listener;

    public interface OnItemRemoveListener {
        void onRemove(int position);
    }

    public StagingAdapter(List<StagingItem> items, OnItemRemoveListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sale_summary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StagingItem item = items.get(position);
        holder.tvNombre.setText(item.product.Nombre);
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "$%.2f", item.product.Precio));
        holder.tvCantidad.setText(String.valueOf(item.quantity));
        holder.tvSubtotal.setText(String.format(Locale.getDefault(), "$%.2f", item.getSubtotal()));
        
        // Reutilizamos el item_sale_summary pero podríamos cambiar el subtotal por un botón de borrar si fuera necesario
        holder.itemView.setOnLongClickListener(v -> {
            listener.onRemove(position);
            return true;
        });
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