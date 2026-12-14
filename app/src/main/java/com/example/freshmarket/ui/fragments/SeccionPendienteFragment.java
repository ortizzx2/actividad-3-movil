package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.freshmarket.R;

/**
 * Marcador temporal para las secciones que se desarrollan en la otra rama
 * (Catálogo y Carrito). Se sustituye por CatalogoFragment / CarritoFragment
 * al integrar las ramas.
 */
public class SeccionPendienteFragment extends Fragment {

    private static final String ARG_TITULO = "titulo";

    public static SeccionPendienteFragment newInstance(@StringRes int titulo) {
        Bundle args = new Bundle();
        args.putInt(ARG_TITULO, titulo);
        SeccionPendienteFragment f = new SeccionPendienteFragment();
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_seccion_pendiente, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int titulo = requireArguments().getInt(ARG_TITULO);
        ((TextView) view.findViewById(R.id.tvSeccionTitulo)).setText(titulo);
    }
}
