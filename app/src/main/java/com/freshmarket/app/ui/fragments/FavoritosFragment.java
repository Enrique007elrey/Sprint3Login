package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.databinding.FragmentFavoritosBinding;

/**
 * Pantalla de productos favoritos (datos guardados en SQLite).
 */
public class FavoritosFragment extends Fragment {

    private FragmentFavoritosBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoritosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Liberamos la referencia a las vistas para evitar fugas de memoria
        binding = null;
    }
}
