package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.R;
import com.freshmarket.app.databinding.DialogDetallePedidoBinding;
import com.freshmarket.app.databinding.FragmentPedidosBinding;
import com.freshmarket.app.databinding.ItemLineaPedidoBinding;
import com.freshmarket.app.model.HistorialResponse;
import com.freshmarket.app.model.LineaPedido;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.ui.FormatoFecha;
import com.freshmarket.app.ui.FormatoPrecio;
import com.freshmarket.app.ui.adapters.PedidosAdapter;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla del historial de pedidos: los lee de MySQL (GET historial_pedidos.php)
 * y al pulsar uno muestra su desglose en un BottomSheetDialog.
 */
public class PedidosFragment extends Fragment implements PedidosAdapter.OnPedidoClickListener {

    private FragmentPedidosBinding binding;
    private PedidosAdapter adapter;

    // Llamada en curso: la cancelamos si se cierra la pantalla
    private Call<HistorialResponse> llamada;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPedidosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adapter = new PedidosAdapter(this);
        binding.rvPedidos.setAdapter(adapter);
        binding.btnReintentar.setOnClickListener(v -> cargarHistorial());

        cargarHistorial();
    }

    /** Pide el historial a la API en segundo plano (enqueue) con un ProgressBar mientras tanto. */
    private void cargarHistorial() {
        mostrarCargando();

        llamada = ApiClient.getService().getHistorial(null);
        llamada.enqueue(new Callback<HistorialResponse>() {
            @Override
            public void onResponse(@NonNull Call<HistorialResponse> call,
                                   @NonNull Response<HistorialResponse> response) {
                if (!isAdded() || binding == null) return; // el usuario ya ha cambiado de pestaña
                HistorialResponse cuerpo = response.body();
                if (response.isSuccessful() && cuerpo != null && "ok".equals(cuerpo.getEstado())) {
                    mostrarPedidos(cuerpo.getPedidos());
                } else {
                    mostrarError();
                }
            }

            @Override
            public void onFailure(@NonNull Call<HistorialResponse> call, @NonNull Throwable t) {
                if (call.isCanceled() || !isAdded() || binding == null) return;
                mostrarError();
            }
        });
    }

    private void mostrarPedidos(List<Pedido> pedidos) {
        binding.progressBar.setVisibility(View.GONE);
        binding.btnReintentar.setVisibility(View.GONE);
        adapter.setPedidos(pedidos);

        if (adapter.getItemCount() == 0) {
            binding.tvEstado.setText(R.string.pedidos_vacio);
            binding.tvEstado.setVisibility(View.VISIBLE);
        } else {
            binding.tvEstado.setVisibility(View.GONE);
        }
    }

    /** XAMPP apagado o sin conexión: mensaje y botón para reintentar (nunca se cierra la app). */
    private void mostrarError() {
        binding.progressBar.setVisibility(View.GONE);
        adapter.setPedidos(null);
        binding.tvEstado.setText(R.string.error_historial);
        binding.tvEstado.setVisibility(View.VISIBLE);
        binding.btnReintentar.setVisibility(View.VISIBLE);
    }

    private void mostrarCargando() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.tvEstado.setVisibility(View.GONE);
        binding.btnReintentar.setVisibility(View.GONE);
    }

    // ---------- Detalle del pedido ----------

    @Override
    public void onPedidoPulsado(Pedido pedido) {
        BottomSheetDialog dialogo = new BottomSheetDialog(requireContext());
        DialogDetallePedidoBinding b = DialogDetallePedidoBinding.inflate(getLayoutInflater());

        int id = pedido.getId() != null ? pedido.getId() : 0;
        b.tvTitulo.setText(getString(R.string.detalle_pedido_titulo, id));
        b.tvInfo.setText(getString(R.string.detalle_pedido_info,
                FormatoFecha.legible(pedido.getFechaPedido()), pedido.getClienteNombre()));
        b.tvDireccion.setText(TextUtils.isEmpty(pedido.getDireccion())
                ? getString(R.string.sin_direccion) : pedido.getDireccion());

        // Una fila por producto: nombre, cantidad x precio unitario y subtotal
        double base = 0;
        if (pedido.getLineas() != null) {
            for (LineaPedido linea : pedido.getLineas()) {
                if (linea == null) continue;
                double subtotal = linea.getCantidad() * linea.getPrecioUnitario();
                base += subtotal;

                ItemLineaPedidoBinding fila = ItemLineaPedidoBinding.inflate(
                        getLayoutInflater(), b.contenedorLineas, true);
                fila.tvNombre.setText(linea.getNombre());
                fila.tvCantidad.setText(getString(R.string.detalle_linea_cantidad,
                        linea.getCantidad(), FormatoPrecio.euros(linea.getPrecioUnitario())));
                fila.tvSubtotal.setText(FormatoPrecio.euros(subtotal));
            }
        }

        // Los precios de las líneas no llevan IVA; el total del pedido sí
        base = Math.round(base * 100) / 100.0;
        double iva = Math.max(0, Math.round((pedido.getTotal() - base) * 100) / 100.0);
        b.tvBase.setText(FormatoPrecio.euros(base));
        b.tvIva.setText(FormatoPrecio.euros(iva));
        b.tvTotal.setText(FormatoPrecio.euros(pedido.getTotal()));

        dialogo.setContentView(b.getRoot());
        dialogo.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (llamada != null) llamada.cancel(); // ya no hay vista donde pintar el resultado
        // Liberamos la referencia a las vistas para evitar fugas de memoria
        binding = null;
    }
}
