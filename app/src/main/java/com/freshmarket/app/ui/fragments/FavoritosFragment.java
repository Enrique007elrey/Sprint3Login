package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.MainActivity;
import com.freshmarket.app.R;
import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.database.FavoritosDao;
import com.freshmarket.app.databinding.FragmentFavoritosBinding;
import com.freshmarket.app.model.Producto;
import com.freshmarket.app.ui.adapters.FavoritosAdapter;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de favoritos. Lee de SQLite, así que funciona aunque no haya conexión.
 */
public class FavoritosFragment extends Fragment implements FavoritosAdapter.OnFavoritoListener {

    private FragmentFavoritosBinding binding;
    private FavoritosAdapter adapter;
    private FavoritosDao favoritosDao;
    private CarritoDao carritoDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        favoritosDao = new FavoritosDao(requireContext());
        carritoDao = new CarritoDao(requireContext());

        adapter = new FavoritosAdapter(this);
        binding.rvFavoritos.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarFavoritos();
    }

    private void cargarFavoritos() {
        if (binding == null) return;
        List<Producto> favoritos;
        try {
            favoritos = favoritosDao.obtenerFavoritos();
        } catch (Exception e) {
            favoritos = new ArrayList<>();
            mostrarMensaje(getString(R.string.error_base_datos));
        }
        adapter.setFavoritos(favoritos);
        binding.tvVacio.setVisibility(favoritos.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onAnadirCarrito(Producto producto) {
        try {
            carritoDao.anadirProducto(producto, 1);
            mostrarMensaje(getString(R.string.producto_anadido, 1, producto.getNombre()));
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).actualizarBadgeCarrito(carritoDao.contarUnidades());
            }
        } catch (Exception e) {
            mostrarMensaje(getString(R.string.error_base_datos));
        }
    }

    @Override
    public void onQuitarFavorito(Producto producto) {
        try {
            favoritosDao.eliminar(producto.getId());
            mostrarMensaje(getString(R.string.favorito_eliminado, producto.getNombre()));
        } catch (Exception e) {
            mostrarMensaje(getString(R.string.error_base_datos));
        }
        cargarFavoritos();
    }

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
