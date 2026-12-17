package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.freshmarket.app.MainActivity;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.databinding.FragmentCarritoBinding;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.network.PedidoHelper;
import com.freshmarket.app.ui.FormatoPrecio;
import com.freshmarket.app.ui.adapters.CarritoAdapter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla del carrito. Los datos se leen y se guardan siempre en SQLite,
 * así el carrito se mantiene aunque se cierre la app.
 */
public class CarritoFragment extends Fragment implements CarritoAdapter.OnCarritoListener {

    // Los precios de los productos son SIN IVA. En alimentación aplicamos el 10 %.
    private static final double PORCENTAJE_IVA = 0.10;

    private FragmentCarritoBinding binding;
    private CarritoAdapter adapter;
    private CarritoDao carritoDao;

    // Lo último que se ha leído de SQLite
    private List<ItemCarrito> items = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCarritoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        carritoDao = new CarritoDao(requireContext());

        adapter = new CarritoAdapter(this);
        binding.rvCarrito.setAdapter(adapter);
        configurarSwipe();

        binding.btnConfirmar.setOnClickListener(v -> confirmarPedido());
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCarrito(); // cada vez que se muestra la pantalla leemos de SQLite
    }

    /** Lee el carrito de SQLite y refresca lista, resumen y badge. */
    private void cargarCarrito() {
        if (binding == null) return;
        try {
            items = carritoDao.obtenerCarrito();
        } catch (Exception e) {
            items = new ArrayList<>();
            mostrarMensaje(getString(R.string.error_base_datos));
        }
        adapter.setItems(items);
        binding.tvVacio.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        actualizarResumen();
        actualizarBadge();
    }

    /** Calcula y muestra base imponible, IVA y total. */
    private void actualizarResumen() {
        double base = calcularBase();
        double iva = redondear(base * PORCENTAJE_IVA);
        double total = redondear(base + iva);

        binding.tvBase.setText(FormatoPrecio.euros(base));
        binding.tvIva.setText(FormatoPrecio.euros(iva));
        binding.tvTotal.setText(FormatoPrecio.euros(total));
    }

    /** Base imponible: suma de los subtotales (precio sin IVA x cantidad). */
    private double calcularBase() {
        double base = 0;
        for (ItemCarrito item : items) {
            base += item.getSubtotal();
        }
        return redondear(base);
    }

    /** Total con IVA del carrito actual (lo que se enviará en el pedido). */
    private double calcularTotal() {
        double base = calcularBase();
        return redondear(base + redondear(base * PORCENTAJE_IVA));
    }

    /** Redondea a 2 decimales (céntimos). */
    private static double redondear(double valor) {
        return Math.round(valor * 100) / 100.0;
    }

    private void actualizarBadge() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refrescarBadgeCarrito();
        }
    }

    // ---------- Eventos del adapter ----------

    @Override
    public void onCambiarCantidad(ItemCarrito item, int nuevaCantidad) {
        if (nuevaCantidad < 1) {
            // Si baja de 1 preguntamos si quiere quitar el producto
            preguntarEliminar(item);
            return;
        }
        try {
            carritoDao.actualizarCantidad(item.getProductoId(), nuevaCantidad);
        } catch (Exception e) {
            mostrarMensaje(getString(R.string.error_base_datos));
        }
        cargarCarrito();
    }

    @Override
    public void onEliminar(ItemCarrito item) {
        eliminarConDeshacer(item);
    }

    private void preguntarEliminar(ItemCarrito item) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialogo_eliminar_titulo)
                .setMessage(getString(R.string.dialogo_eliminar_mensaje, item.getNombre()))
                .setPositiveButton(R.string.si_quitar, (d, w) -> eliminarConDeshacer(item))
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    /** Borra la línea de SQLite y muestra un Snackbar con la opción "Deshacer". */
    private void eliminarConDeshacer(ItemCarrito item) {
        try {
            carritoDao.eliminarProducto(item.getProductoId());
        } catch (Exception e) {
            mostrarMensaje(getString(R.string.error_base_datos));
        }
        cargarCarrito();

        if (binding == null) return;
        Snackbar snackbar = Snackbar.make(binding.getRoot(),
                getString(R.string.producto_eliminado, item.getNombre()), Snackbar.LENGTH_LONG);
        snackbar.setAnchorView(binding.cardResumen);
        snackbar.setAction(R.string.deshacer, v -> {
            // Volvemos a insertar la línea con los mismos datos
            Producto p = new Producto(item.getProductoId(), item.getNombre(), "", "",
                    item.getPrecio(), 0, item.getImagenUrl());
            try {
                carritoDao.anadirProducto(p, item.getCantidad());
            } catch (Exception e) {
                mostrarMensaje(getString(R.string.error_base_datos));
            }
            cargarCarrito();
        });
        snackbar.show();
    }

    /** Borrar una línea deslizándola a la izquierda o a la derecha. */
    private void configurarSwipe() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder destino) {
                return false; // no permitimos reordenar
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direccion) {
                ItemCarrito item = adapter.getItem(vh.getBindingAdapterPosition());
                if (item != null) {
                    eliminarConDeshacer(item);
                } else {
                    cargarCarrito();
                }
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(binding.rvCarrito);
    }

    // ---------- Confirmar pedido ----------

    private void confirmarPedido() {
        if (items.isEmpty()) {
            mostrarMensaje(getString(R.string.carrito_vacio));
            return;
        }
        double total = calcularTotal(); // ya lleva el IVA

        // PedidoHelper pide nombre y dirección, hace el POST a crear_pedido.php
        // y muestra el número de pedido. Aquí solo reaccionamos al resultado.
        PedidoHelper.confirmarPedido(requireContext(), new ArrayList<>(items), total,
                new PedidoHelper.OnPedidoListener() {
                    @Override
                    public void onPedidoCreado(int pedidoId) {
                        // El pedido ya está en MySQL: vaciamos SQLite aunque el usuario
                        // haya cambiado de pantalla mientras se enviaba
                        try {
                            carritoDao.vaciarCarrito();
                        } catch (Exception e) {
                            if (isAdded()) mostrarMensaje(getString(R.string.error_base_datos));
                        }
                        if (!isAdded() || binding == null) return;
                        cargarCarrito(); // refresca lista, resumen y badge
                    }

                    @Override
                    public void onError(String mensaje) {
                        // El carrito NO se vacía: el usuario puede volver a intentarlo
                        if (!isAdded() || binding == null) return;
                        mostrarMensaje(mensaje != null ? mensaje : getString(R.string.error_servidor));
                    }
                });
    }

    private void mostrarMensaje(String texto) {
        if (binding == null) return;
        Snackbar.make(binding.getRoot(), texto, Snackbar.LENGTH_SHORT)
                .setAnchorView(binding.cardResumen)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
