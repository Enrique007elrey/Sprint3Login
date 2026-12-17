package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.MainActivity;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.database.FavoritosDao;
import com.freshmarket.app.databinding.FragmentCatalogoBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.model.ProductosResponse;
import com.freshmarket.app.network.ApiClient;
import com.freshmarket.app.ui.adapters.ProductosAdapter;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Pantalla del catálogo: muestra los productos y permite añadirlos al carrito
 * y marcarlos como favoritos. Tiene un buscador por nombre y un filtro por categorías
 * que se aplican en local sobre la lista ya cargada.
 */
public class CatalogoFragment extends Fragment implements ProductosAdapter.OnProductoListener {

    private FragmentCatalogoBinding binding;
    private ProductosAdapter adapter;
    private CarritoDao carritoDao;
    private FavoritosDao favoritosDao;

    // Todos los productos cargados del servidor
    private final List<Producto> productos = new ArrayList<>();

    // Filtros actuales: texto del buscador y categoría elegida (null = "Todas")
    private String textoBusqueda = "";
    private String categoriaSeleccionada = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCatalogoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        carritoDao = new CarritoDao(requireContext());
        favoritosDao = new FavoritosDao(requireContext());

        adapter = new ProductosAdapter(this);
        binding.rvProductos.setAdapter(adapter);

        configurarBuscador();
        cargarProductos();
    }

    /** Carga la lista de productos desde la API PHP (GET productos.php), en segundo plano. */
    private void cargarProductos() {
        mostrarCargando(true);

        ApiClient.getService().getProductos(null, null).enqueue(new Callback<ProductosResponse>() {
            @Override
            public void onResponse(@NonNull Call<ProductosResponse> call,
                                   @NonNull Response<ProductosResponse> response) {
                if (!isAdded() || binding == null) return; // el usuario ya ha cambiado de pantalla
                if (response.isSuccessful() && response.body() != null) {
                    mostrarProductos(response.body().getProductos());
                } else {
                    mostrarError(getString(R.string.error_servidor));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ProductosResponse> call, @NonNull Throwable t) {
                if (!isAdded() || binding == null) return;
                mostrarError(getString(R.string.error_servidor));
            }
        });
    }

    /** Muestra la lista recibida (marcando los favoritos guardados en SQLite). */
    private void mostrarProductos(List<Producto> lista) {
        if (!isAdded() || binding == null) return;
        mostrarCargando(false);

        productos.clear();
        if (lista != null) {
            for (Producto p : lista) {
                if (p == null) continue; // por si el servidor manda algún elemento vacío
                p.setFavorito(esFavoritoSeguro(p.getId()));
                productos.add(p);
            }
        }

        if (productos.isEmpty()) {
            adapter.setProductos(productos);
            mostrarError(getString(R.string.catalogo_vacio));
            return;
        }
        crearChipsCategorias();
        aplicarFiltros();
    }

    // ---------- Buscador y filtro por categorías ----------

    private void configurarBuscador() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                binding.searchView.clearFocus(); // oculta el teclado
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                textoBusqueda = newText != null ? newText : "";
                aplicarFiltros(); // filtra en tiempo real mientras se escribe
                return true;
            }
        });
    }

    /** Crea un chip "Todas" y uno por cada categoría que aparece en la lista. */
    private void crearChipsCategorias() {
        // TreeSet: categorías sin repetir y ordenadas alfabéticamente
        TreeSet<String> categorias = new TreeSet<>();
        for (Producto p : productos) {
            if (p.getCategoria() != null && !p.getCategoria().trim().isEmpty()) {
                categorias.add(p.getCategoria().trim());
            }
        }

        // Si la categoría elegida ya no existe, volvemos a "Todas"
        if (categoriaSeleccionada != null && !categorias.contains(categoriaSeleccionada)) {
            categoriaSeleccionada = null;
        }

        binding.chipGroupCategorias.removeAllViews();
        anadirChip(getString(R.string.categoria_todas), null);
        for (String categoria : categorias) {
            anadirChip(categoria, categoria);
        }
    }

    /** Añade un chip al ChipGroup. categoria = null significa "Todas". */
    private void anadirChip(String texto, String categoria) {
        Chip chip = (Chip) getLayoutInflater().inflate(R.layout.chip_categoria,
                binding.chipGroupCategorias, false);
        chip.setId(View.generateViewId());
        chip.setText(texto);
        binding.chipGroupCategorias.addView(chip);

        boolean marcado = (categoria == null && categoriaSeleccionada == null)
                || (categoria != null && categoria.equals(categoriaSeleccionada));
        chip.setChecked(marcado);

        chip.setOnCheckedChangeListener((boton, isChecked) -> {
            if (isChecked) {
                categoriaSeleccionada = categoria;
                aplicarFiltros();
            }
        });
    }

    /** Muestra solo los productos que cumplen la búsqueda Y la categoría elegida. */
    private void aplicarFiltros() {
        if (binding == null) return;
        String busqueda = normalizar(textoBusqueda);
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : productos) {
            boolean cumpleTexto = busqueda.isEmpty() || normalizar(p.getNombre()).contains(busqueda);
            boolean cumpleCategoria = categoriaSeleccionada == null
                    || categoriaSeleccionada.equals(p.getCategoria() != null ? p.getCategoria().trim() : null);
            if (cumpleTexto && cumpleCategoria) {
                filtrados.add(p);
            }
        }
        adapter.setProductos(filtrados);

        if (productos.isEmpty()) return; // el mensaje de lista vacía ya se ha puesto
        if (filtrados.isEmpty()) {
            binding.tvEstado.setText(R.string.sin_resultados);
            binding.tvEstado.setVisibility(View.VISIBLE);
        } else {
            binding.tvEstado.setVisibility(View.GONE);
        }
    }

    /** Pasa a minúsculas y quita tildes, para que "platano" encuentre "Plátanos". */
    private static String normalizar(String texto) {
        if (texto == null) return "";
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT).trim();
    }

    /** Muestra un mensaje en el centro de la pantalla (error o lista vacía). */
    private void mostrarError(String mensaje) {
        if (binding == null) return;
        mostrarCargando(false);
        binding.tvEstado.setText(mensaje);
        binding.tvEstado.setVisibility(View.VISIBLE);
    }

    private void mostrarCargando(boolean cargando) {
        if (binding == null) return;
        binding.progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        if (cargando) binding.tvEstado.setVisibility(View.GONE);
    }

    private boolean esFavoritoSeguro(int productoId) {
        try {
            return favoritosDao.esFavorito(productoId);
        } catch (Exception e) {
            return false;
        }
    }

    // ---------- Eventos del adapter ----------

    @Override
    public void onAnadirCarrito(Producto producto, int cantidad) {
        try {
            carritoDao.anadirProducto(producto, cantidad);
            adapter.reiniciarCantidad(producto.getId());
            adapter.notifyDataSetChanged();
            mostrarMensaje(getString(R.string.producto_anadido, cantidad, producto.getNombre()));
            ((MainActivity) requireActivity()).actualizarBadgeCarrito(carritoDao.contarUnidades());
        } catch (Exception e) {
            mostrarMensaje(getString(R.string.error_base_datos));
        }
    }

    @Override
    public void onFavoritoPulsado(Producto producto, int posicion) {
        try {
            if (producto.isFavorito()) {
                favoritosDao.eliminar(producto.getId());
                producto.setFavorito(false);
                mostrarMensaje(getString(R.string.favorito_eliminado, producto.getNombre()));
            } else {
                favoritosDao.anadir(producto);
                producto.setFavorito(true);
                mostrarMensaje(getString(R.string.favorito_anadido, producto.getNombre()));
            }
            adapter.notifyItemChanged(posicion); // repinta el corazón
        } catch (Exception e) {
            mostrarMensaje(getString(R.string.error_base_datos));
        }
    }

    /** Snackbar encima de la barra de navegación inferior. */
    private void mostrarMensaje(String texto) {
        if (binding == null) return;
        Snackbar snackbar = Snackbar.make(binding.getRoot(), texto, Snackbar.LENGTH_SHORT);
        View barraInferior = requireActivity().findViewById(R.id.bottom_nav);
        if (barraInferior != null) snackbar.setAnchorView(barraInferior);
        snackbar.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
