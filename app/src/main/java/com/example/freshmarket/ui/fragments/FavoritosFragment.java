package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.MainActivity;
import com.example.freshmarket.R;
import com.example.freshmarket.database.CarritoDao;
import com.example.freshmarket.database.FavoritosDao;
import com.example.freshmarket.model.Favorito;
import com.example.freshmarket.ui.adapters.FavoritoAdapter;

import java.util.List;

/**
 * Fragment 4 (opcional): favoritos guardados en SQLite (favoritos_local).
 * Funciona sin conexión; "Añadir" mete 1 unidad en el carrito.
 */
public class FavoritosFragment extends Fragment implements FavoritoAdapter.Listener {

    private RecyclerView rvFavoritos;
    private View layoutVacio;
    private FavoritoAdapter adapter;
    private FavoritosDao favoritosDao;
    private CarritoDao carritoDao;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favoritos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rvFavoritos = view.findViewById(R.id.rvFavoritos);
        layoutVacio = view.findViewById(R.id.layoutFavoritosVacio);

        favoritosDao = new FavoritosDao(requireContext());
        carritoDao = new CarritoDao(requireContext());
        adapter = new FavoritoAdapter(this);
        rvFavoritos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvFavoritos.setAdapter(adapter);
        refrescar();
    }

    private void refrescar() {
        List<Favorito> lista = favoritosDao.obtenerTodos();
        adapter.submitList(lista);
        layoutVacio.setVisibility(lista.isEmpty() ? View.VISIBLE : View.GONE);
        rvFavoritos.setVisibility(lista.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onAnadir(@NonNull Favorito f) {
        // favoritos_local no guarda stock: el servidor lo valida al confirmar el pedido
        carritoDao.anadir(f.getProductoId(), f.getNombre(), f.getPrecio(), f.getImagenUrl(),
                1, Integer.MAX_VALUE);
        MainActivity main = (MainActivity) getActivity();
        if (main != null) {
            main.actualizarBadge();
            main.mostrarMensaje(getString(R.string.catalogo_anadido, 1, f.getNombre()));
        }
    }

    @Override
    public void onQuitar(@NonNull Favorito f) {
        favoritosDao.quitar(f.getProductoId());
        refrescar();
    }
}
