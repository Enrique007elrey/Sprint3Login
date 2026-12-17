package com.freshmarket.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.databinding.FragmentPedidosBinding;

/**
 * Pantalla del historial de pedidos.
 */
public class PedidosFragment extends Fragment {

    private FragmentPedidosBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPedidosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    // TODO Pol: historial de pedidos — aquí va la llamada a la API y el RecyclerView del historial

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Liberamos la referencia a las vistas para evitar fugas de memoria
        binding = null;
    }
}
