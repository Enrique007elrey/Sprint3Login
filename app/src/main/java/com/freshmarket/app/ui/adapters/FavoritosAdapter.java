package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemFavoritoBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.ui.FormatoPrecio;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter de la pantalla de favoritos (item_favorito.xml).
 */
public class FavoritosAdapter extends RecyclerView.Adapter<FavoritosAdapter.FavoritoViewHolder> {

    public interface OnFavoritoListener {
        void onAnadirCarrito(Producto producto);
        void onQuitarFavorito(Producto producto);
    }

    private final List<Producto> favoritos = new ArrayList<>();
    private final OnFavoritoListener listener;

    public FavoritosAdapter(OnFavoritoListener listener) {
        this.listener = listener;
    }

    public void setFavoritos(List<Producto> nuevos) {
        favoritos.clear();
        if (nuevos != null) {
            favoritos.addAll(nuevos);
        }
        notifyDataSetChanged();
    }

    private Producto getProducto(int posicion) {
        if (posicion < 0 || posicion >= favoritos.size()) return null;
        return favoritos.get(posicion);
    }

    @NonNull
    @Override
    public FavoritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFavoritoBinding b = ItemFavoritoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new FavoritoViewHolder(b);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoritoViewHolder holder, int position) {
        Producto p = favoritos.get(position);
        ItemFavoritoBinding b = holder.binding;

        b.tvNombre.setText(p.getNombre());
        b.tvCategoria.setText(p.getCategoria());
        b.tvPrecio.setText(FormatoPrecio.euros(p.getPrecio()));

        Glide.with(b.ivImagen)
                .load(p.getImagenUrl())
                .placeholder(R.drawable.ic_imagen)
                .error(R.drawable.ic_imagen_error)
                .fallback(R.drawable.ic_imagen_error)
                .into(b.ivImagen);

        b.btnAnadir.setOnClickListener(v -> {
            Producto actual = getProducto(holder.getBindingAdapterPosition());
            if (actual != null && listener != null) listener.onAnadirCarrito(actual);
        });
        b.btnQuitarFavorito.setOnClickListener(v -> {
            Producto actual = getProducto(holder.getBindingAdapterPosition());
            if (actual != null && listener != null) listener.onQuitarFavorito(actual);
        });
    }

    @Override
    public int getItemCount() {
        return favoritos.size();
    }

    static class FavoritoViewHolder extends RecyclerView.ViewHolder {
        final ItemFavoritoBinding binding;

        FavoritoViewHolder(ItemFavoritoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
