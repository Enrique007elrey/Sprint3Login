package com.freshmarket.app.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.R;
import com.freshmarket.app.databinding.ItemPedidoBinding;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.ui.FormatoPrecio;
import com.freshmarket.app.ui.FormatoFecha;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter del historial de pedidos (item_pedido.xml). Al pulsar una fila avisa al fragment.
 */
public class PedidosAdapter extends RecyclerView.Adapter<PedidosAdapter.PedidoViewHolder> {

    public interface OnPedidoClickListener {
        void onPedidoPulsado(Pedido pedido);
    }

    private final List<Pedido> pedidos = new ArrayList<>();
    private final OnPedidoClickListener listener;

    public PedidosAdapter(OnPedidoClickListener listener) {
        this.listener = listener;
    }

    public void setPedidos(List<Pedido> nuevos) {
        pedidos.clear();
        if (nuevos != null) {
            for (Pedido p : nuevos) {
                if (p != null) pedidos.add(p);
            }
        }
        notifyDataSetChanged();
    }

    private Pedido getPedido(int posicion) {
        if (posicion < 0 || posicion >= pedidos.size()) return null;
        return pedidos.get(posicion);
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPedidoBinding b = ItemPedidoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new PedidoViewHolder(b);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido p = pedidos.get(position);
        ItemPedidoBinding b = holder.binding;
        Context context = b.getRoot().getContext();

        int id = p.getId() != null ? p.getId() : 0;
        b.tvNumero.setText(context.getString(R.string.pedido_numero, id));
        b.tvTotal.setText(FormatoPrecio.euros(p.getTotal()));
        b.tvFecha.setText(FormatoFecha.legible(p.getFechaPedido()));
        b.tvCliente.setText(p.getClienteNombre());

        int articulos = p.getNumArticulos();
        b.tvArticulos.setText(articulos == 1
                ? context.getString(R.string.pedido_articulo_uno)
                : context.getString(R.string.pedido_articulos, articulos));

        b.getRoot().setOnClickListener(v -> {
            Pedido actual = getPedido(holder.getBindingAdapterPosition());
            if (actual != null && listener != null) listener.onPedidoPulsado(actual);
        });
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {
        final ItemPedidoBinding binding;

        PedidoViewHolder(ItemPedidoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
