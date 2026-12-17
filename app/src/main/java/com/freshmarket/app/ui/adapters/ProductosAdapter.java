package com.freshmarket.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemProductoBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.ui.FormatoPrecio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter del catálogo. Pinta cada producto en una tarjeta (item_producto.xml).
 */
public class ProductosAdapter extends RecyclerView.Adapter<ProductosAdapter.ProductoViewHolder> {

    /** Lo implementa el fragment para enterarse de lo que pulsa el usuario. */
    public interface OnProductoListener {
        void onAnadirCarrito(Producto producto, int cantidad);
        void onFavoritoPulsado(Producto producto, int posicion);
    }

    private final List<Producto> productos = new ArrayList<>();
    private final OnProductoListener listener;

    // Cantidad elegida en cada producto (clave = id del producto).
    // Así no se mezclan las cantidades cuando el RecyclerView reutiliza las filas al hacer scroll.
    private final Map<Integer, Integer> cantidades = new HashMap<>();

    public ProductosAdapter(OnProductoListener listener) {
        this.listener = listener;
    }

    /** Sustituye la lista que se muestra. */
    public void setProductos(List<Producto> nuevos) {
        productos.clear();
        if (nuevos != null) {
            productos.addAll(nuevos);
        }
        notifyDataSetChanged();
    }

    /** Vuelve a poner la cantidad de un producto a 1 (después de añadirlo al carrito). */
    public void reiniciarCantidad(int productoId) {
        cantidades.remove(productoId);
    }

    private int getCantidad(int productoId) {
        Integer c = cantidades.get(productoId);
        return c != null ? c : 1;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProductoBinding b = ItemProductoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProductoViewHolder(b);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto p = productos.get(position);
        ItemProductoBinding b = holder.binding;

        b.tvNombre.setText(p.getNombre());
        b.tvCategoria.setText(p.getCategoria());
        b.tvPrecio.setText(FormatoPrecio.euros(p.getPrecio()));

        // Imagen con Glide: placeholder mientras carga e icono de error si falla
        Glide.with(b.ivImagen)
                .load(p.getImagenUrl())
                .placeholder(R.drawable.ic_imagen)
                .error(R.drawable.ic_imagen_error)
                .fallback(R.drawable.ic_imagen_error) // si la URL es null
                .into(b.ivImagen);

        // Corazón relleno o vacío según si es favorito
        b.btnFavorito.setImageResource(p.isFavorito()
                ? R.drawable.ic_favorito_on : R.drawable.ic_favorito_off);

        // Stock: si no hay, desactivamos los botones
        boolean hayStock = p.getStock() > 0;
        b.tvStock.setText(hayStock
                ? b.getRoot().getContext().getString(R.string.stock_disponible, p.getStock())
                : b.getRoot().getContext().getString(R.string.sin_stock));

        int cantidad = Math.min(getCantidad(p.getId()), Math.max(p.getStock(), 1));
        b.tvCantidad.setText(String.valueOf(cantidad));
        b.btnMenos.setEnabled(hayStock && cantidad > 1);
        b.btnMas.setEnabled(hayStock && cantidad < p.getStock());
        b.btnAnadir.setEnabled(hayStock);

        // Botón "-": mínimo 1
        b.btnMenos.setOnClickListener(v -> cambiarCantidad(holder, -1));
        // Botón "+": máximo el stock
        b.btnMas.setOnClickListener(v -> cambiarCantidad(holder, +1));

        b.btnAnadir.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;
            Producto prod = productos.get(pos);
            listener.onAnadirCarrito(prod, getCantidad(prod.getId()));
        });

        b.btnFavorito.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;
            listener.onFavoritoPulsado(productos.get(pos), pos);
        });
    }

    /** Suma o resta una unidad respetando los límites (1 .. stock) y repinta la fila. */
    private void cambiarCantidad(ProductoViewHolder holder, int cambio) {
        int pos = holder.getBindingAdapterPosition();
        if (pos == RecyclerView.NO_POSITION) return;
        Producto p = productos.get(pos);
        int nueva = getCantidad(p.getId()) + cambio;
        if (nueva < 1 || nueva > p.getStock()) return;
        cantidades.put(p.getId(), nueva);
        notifyItemChanged(pos);
    }

    @Override
    public int getItemCount() {
        return productos.size();
    }

    /** Guarda las vistas de una fila para reutilizarlas. */
    static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final ItemProductoBinding binding;

        ProductoViewHolder(ItemProductoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
