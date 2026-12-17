package com.freshmarket.app.network;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.freshmarket.app.R;
import com.freshmarket.app.databinding.DialogDatosPedidoBinding;
import com.freshmarket.app.model.ItemCarrito;
import com.freshmarket.app.model.LineaPedido;
import com.freshmarket.app.model.Pedido;
import com.freshmarket.app.model.PedidoResponse;
import com.freshmarket.app.ui.FormatoPrecio;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Tramita el pedido contra la API PHP (POST crear_pedido.php):
 * 1. Pide nombre y dirección en un AlertDialog.
 * 2. Convierte el carrito en un Pedido con sus LineaPedido.
 * 3. Lo envía con Retrofit (enqueue, fuera del hilo principal).
 * 4. Avisa del resultado con OnPedidoListener. Si falla, el carrito NO se vacía.
 */
public final class PedidoHelper {

    public interface OnPedidoListener {
        void onPedidoCreado(int pedidoId); // aquí se vacía el carrito de SQLite
        void onError(String mensaje);
    }

    private PedidoHelper() { } // no se crean objetos de esta clase

    /**
     * @param items carrito actual (leído de SQLite)
     * @param total total CON IVA que se enviará al servidor
     */
    public static void confirmarPedido(Context context, List<ItemCarrito> items,
                                       double total, OnPedidoListener listener) {
        if (items == null || items.isEmpty()) {
            listener.onError(context.getString(R.string.carrito_vacio));
            return;
        }

        DialogDatosPedidoBinding b = DialogDatosPedidoBinding.inflate(LayoutInflater.from(context));
        b.tvTotal.setText(context.getString(R.string.dialogo_pedido_resumen, FormatoPrecio.euros(total)));

        AlertDialog dialogo = new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.dialogo_pedido_titulo)
                .setView(b.getRoot())
                .setPositiveButton(R.string.btn_enviar_pedido, null) // el clic lo gestionamos abajo
                .setNegativeButton(R.string.cancelar, null)
                .create();

        dialogo.setOnShowListener(d -> {
            Button btnEnviar = dialogo.getButton(AlertDialog.BUTTON_POSITIVE);
            // Sustituimos el clic para que el diálogo NO se cierre si falta el nombre
            btnEnviar.setOnClickListener(v -> {
                String nombre = textoDe(b.etNombre.getText());
                String direccion = textoDe(b.etDireccion.getText());

                if (nombre.isEmpty()) {
                    b.tilNombre.setError(context.getString(R.string.error_nombre_obligatorio));
                    return;
                }
                b.tilNombre.setError(null);

                Pedido pedido = crearPedido(nombre, direccion, total, items);
                enviarPedido(context, dialogo, b, pedido, total, listener);
            });
        });
        dialogo.show();
    }

    /** Pasa cada línea del carrito a una LineaPedido (producto, cantidad y precio unitario sin IVA). */
    private static Pedido crearPedido(String nombre, String direccion, double total,
                                      List<ItemCarrito> items) {
        List<LineaPedido> lineas = new ArrayList<>();
        for (ItemCarrito item : items) {
            lineas.add(new LineaPedido(item.getProductoId(), item.getCantidad(), item.getPrecio()));
        }
        return new Pedido(nombre, direccion, total, lineas);
    }

    private static void enviarPedido(Context context, AlertDialog dialogo, DialogDatosPedidoBinding b,
                                     Pedido pedido, double total, OnPedidoListener listener) {
        mostrarEnviando(dialogo, b, true);

        ApiClient.getService().crearPedido(pedido).enqueue(new Callback<PedidoResponse>() {
            @Override
            public void onResponse(@NonNull Call<PedidoResponse> call,
                                   @NonNull Response<PedidoResponse> response) {
                if (!sigueActiva(context)) return; // la pantalla ya no existe
                cerrar(dialogo);

                PedidoResponse cuerpo = response.body();
                if (response.isSuccessful() && cuerpo != null && "ok".equals(cuerpo.getEstado())) {
                    int pedidoId = cuerpo.getPedidoId();
                    mostrarConfirmacion(context, pedidoId, total);
                    listener.onPedidoCreado(pedidoId);
                } else {
                    // El PHP explica el motivo en "mensaje" (por ejemplo, falta de stock)
                    String mensaje = leerMensajeError(response);
                    listener.onError(mensaje != null ? mensaje : context.getString(R.string.error_pedido));
                }
            }

            @Override
            public void onFailure(@NonNull Call<PedidoResponse> call, @NonNull Throwable t) {
                // Sin conexión o XAMPP apagado: no se vacía el carrito
                if (!sigueActiva(context)) return;
                cerrar(dialogo);
                listener.onError(context.getString(R.string.error_pedido));
            }
        });
    }

    /** Diálogo final con el número de pedido que ha generado MySQL. */
    private static void mostrarConfirmacion(Context context, int pedidoId, double total) {
        new MaterialAlertDialogBuilder(context)
                .setTitle(R.string.pedido_creado_titulo)
                .setMessage(context.getString(R.string.pedido_creado_mensaje,
                        pedidoId, FormatoPrecio.euros(total)))
                .setPositiveButton(R.string.aceptar, null)
                .show();
    }

    /** Mientras se envía: ProgressBar visible, campos y botones desactivados (evita pedidos dobles). */
    private static void mostrarEnviando(AlertDialog dialogo, DialogDatosPedidoBinding b, boolean enviando) {
        b.progressEnvio.setVisibility(enviando ? View.VISIBLE : View.GONE);
        b.etNombre.setEnabled(!enviando);
        b.etDireccion.setEnabled(!enviando);
        dialogo.setCancelable(!enviando);
        Button positivo = dialogo.getButton(AlertDialog.BUTTON_POSITIVE);
        Button negativo = dialogo.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (positivo != null) positivo.setEnabled(!enviando);
        if (negativo != null) negativo.setEnabled(!enviando);
    }

    /** Lee {"estado":"error","mensaje":"..."} del cuerpo de error (códigos 4xx / 5xx). */
    private static String leerMensajeError(Response<?> response) {
        try {
            if (response.errorBody() == null) return null;
            PedidoResponse error = new Gson().fromJson(response.errorBody().string(), PedidoResponse.class);
            return error != null ? error.getMensaje() : null;
        } catch (Exception e) {
            return null; // la respuesta no era JSON (por ejemplo, un error de Apache)
        }
    }

    private static boolean sigueActiva(Context context) {
        return !(context instanceof Activity)
                || (!((Activity) context).isFinishing() && !((Activity) context).isDestroyed());
    }

    private static void cerrar(AlertDialog dialogo) {
        if (dialogo.isShowing()) dialogo.dismiss();
    }

    private static String textoDe(CharSequence texto) {
        return texto == null ? "" : texto.toString().trim();
    }
}
