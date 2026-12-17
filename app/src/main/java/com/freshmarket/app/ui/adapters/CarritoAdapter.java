package com.freshmarket.app.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemCarritoBinding;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.ui.FormatoPrecio;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter del carrito. Cada fila es una línea guardada en SQLite (item_carrito.xml).
 */
public class CarritoAdapter extends RecyclerView.Adapter<CarritoAdapter.CarritoViewHolder> {

    /** Lo implementa el fragment: él es quien guarda los cambios en SQLite. */
    public interface OnCarritoListener {
        void onCambiarCantidad(ItemCarrito item, int nuevaCantidad);
        void onEliminar(ItemCarrito item);
    }

    private final List<ItemCarrito> items = new ArrayList<>();
    private final OnCarritoListener listener;

    public CarritoAdapter(OnCarritoListener listener) {
        this.listener = listener;
    }

    public void setItems(List<ItemCarrito> nuevos) {
        items.clear();
        if (nuevos != null) {
            items.addAll(nuevos);
        }
        notifyDataSetChanged();
    }

    /** Devuelve la línea de una posición (lo usa el borrado con swipe). */
    public ItemCarrito getItem(int posicion) {
        if (posicion < 0 || posicion >= items.size()) return null;
        return items.get(posicion);
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCarritoBinding b = ItemCarritoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CarritoViewHolder(b);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        ItemCarrito item = items.get(position);
        ItemCarritoBinding b = holder.binding;
        Context ctx = b.getRoot().getContext();

        b.tvNombre.setText(item.getNombre());
        b.tvPrecioUnidad.setText(ctx.getString(R.string.precio_unidad,
                FormatoPrecio.euros(item.getPrecio())));
        b.tvCantidad.setText(String.valueOf(item.getCantidad()));
        b.tvSubtotal.setText(ctx.getString(R.string.subtotal,
                FormatoPrecio.euros(item.getSubtotal())));

        Glide.with(b.ivImagen)
                .load(item.getImagenUrl())
                .placeholder(R.drawable.ic_imagen)
                .error(R.drawable.ic_imagen_error)
                .fallback(R.drawable.ic_imagen_error)
                .into(b.ivImagen);

        // Usamos getBindingAdapterPosition() para tener siempre la posición actual de la fila
        b.btnMenos.setOnClickListener(v -> {
            ItemCarrito actual = getItem(holder.getBindingAdapterPosition());
            if (actual != null && listener != null) {
                listener.onCambiarCantidad(actual, actual.getCantidad() - 1);
            }
        });
        b.btnMas.setOnClickListener(v -> {
            ItemCarrito actual = getItem(holder.getBindingAdapterPosition());
            if (actual != null && listener != null) {
                listener.onCambiarCantidad(actual, actual.getCantidad() + 1);
            }
        });
        b.btnEliminar.setOnClickListener(v -> {
            ItemCarrito actual = getItem(holder.getBindingAdapterPosition());
            if (actual != null && listener != null) {
                listener.onEliminar(actual);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {
        final ItemCarritoBinding binding;

        CarritoViewHolder(ItemCarritoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
