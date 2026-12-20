package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.freshmarket.MainActivity;
import com.example.freshmarket.R;
import com.example.freshmarket.database.CarritoDao;
import com.example.freshmarket.database.FavoritosDao;
import com.example.freshmarket.model.Producto;
import com.example.freshmarket.model.ProductosResponse;
import com.example.freshmarket.network.ApiCallback;
import com.example.freshmarket.network.ApiClient;
import com.example.freshmarket.ui.adapters.ProductoAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;

import retrofit2.Call;

/**
 * Fragment 1: catálogo. GET productos.php (Retrofit enqueue) y RecyclerView con
 * búsqueda por nombre en tiempo real y filtro por categoría. "Añadir" guarda en
 * SQLite (carrito_local) y actualiza el badge del menú.
 */
public class CatalogoFragment extends Fragment implements ProductoAdapter.Listener {

    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvProductos;
    private ProgressBar progressBar;
    private ChipGroup chipGroup;
    private View layoutEstado;
    private TextView tvEstadoTitulo;
    private TextView tvEstadoMensaje;
    private MaterialButton btnReintentar;

    private ProductoAdapter adapter;
    private CarritoDao carritoDao;
    private FavoritosDao favoritosDao;
    @Nullable
    private Call<ProductosResponse> llamada;

    private final List<Producto> todos = new ArrayList<>();
    private String busqueda = "";
    @Nullable
    private String categoria;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogo, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        swipeRefresh = view.findViewById(R.id.swipeRefreshCatalogo);
        rvProductos = view.findViewById(R.id.rvProductos);
        progressBar = view.findViewById(R.id.progressCatalogo);
        chipGroup = view.findViewById(R.id.chipGroupCategorias);
        layoutEstado = view.findViewById(R.id.layoutEstadoCatalogo);
        tvEstadoTitulo = view.findViewById(R.id.tvEstadoTituloCatalogo);
        tvEstadoMensaje = view.findViewById(R.id.tvEstadoMensajeCatalogo);
        btnReintentar = view.findViewById(R.id.btnReintentarCatalogo);
        SearchView searchView = view.findViewById(R.id.searchProductos);

        carritoDao = new CarritoDao(requireContext());
        favoritosDao = new FavoritosDao(requireContext());

        adapter = new ProductoAdapter(this);
        adapter.setFavoritos(favoritosDao.ids());
        rvProductos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvProductos.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchView.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String texto) {
                busqueda = texto != null ? texto.trim() : "";
                filtrar();
                return true;
            }
        });

        swipeRefresh.setColorSchemeResources(R.color.fm_primary);
        swipeRefresh.setOnRefreshListener(() -> cargarProductos(true));
        btnReintentar.setOnClickListener(v -> cargarProductos(false));

        cargarProductos(false);
    }

    private void cargarProductos(boolean desdeSwipe) {
        if (llamada != null) {
            llamada.cancel();
        }
        layoutEstado.setVisibility(View.GONE);
        if (!desdeSwipe) {
            progressBar.setVisibility(View.VISIBLE);
        }

        llamada = ApiClient.getService().getProductos(null, null);
        llamada.enqueue(new ApiCallback<ProductosResponse>(requireContext()) {
            @Override
            public void onExito(@NonNull ProductosResponse respuesta) {
                if (getView() == null) {
                    return;
                }
                terminarCarga();
                todos.clear();
                todos.addAll(respuesta.getProductos());
                crearChips();
                filtrar();
            }

            @Override
            public void onError(@NonNull String mensaje) {
                if (getView() == null) {
                    return;
                }
                terminarCarga();
                if (!todos.isEmpty()) {
                    mostrarMensaje(mensaje);
                    return;
                }
                rvProductos.setVisibility(View.GONE);
                tvEstadoTitulo.setText(R.string.catalogo_error_titulo);
                tvEstadoMensaje.setText(getString(R.string.catalogo_error_mensaje, mensaje));
                btnReintentar.setVisibility(View.VISIBLE);
                layoutEstado.setVisibility(View.VISIBLE);
            }
        });
    }

    private void terminarCarga() {
        llamada = null;
        progressBar.setVisibility(View.GONE);
        swipeRefresh.setRefreshing(false);
    }

    /** Un chip "Todas" y uno por categoría, en orden alfabético. */
    private void crearChips() {
        TreeSet<String> categorias = new TreeSet<>();
        for (Producto p : todos) {
            if (p.getCategoria() != null) categorias.add(p.getCategoria());
        }
        if (categoria != null && !categorias.contains(categoria)) {
            categoria = null;
        }
        chipGroup.removeAllViews();
        chipGroup.addView(crearChip(null));
        for (String c : categorias) {
            chipGroup.addView(crearChip(c));
        }
    }

    private Chip crearChip(@Nullable String cat) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(cat != null ? cat : getString(R.string.catalogo_todas));
        chip.setCheckable(true);
        chip.setChecked(cat == null ? categoria == null : cat.equals(categoria));
        chip.setOnClickListener(v -> {
            categoria = cat;
            filtrar();
        });
        return chip;
    }

    private void filtrar() {
        String q = busqueda.toLowerCase(Locale.ROOT);
        List<Producto> lista = new ArrayList<>();
        for (Producto p : todos) {
            boolean okCategoria = categoria == null || categoria.equals(p.getCategoria());
            boolean okTexto = q.isEmpty()
                    || (p.getNombre() != null && p.getNombre().toLowerCase(Locale.ROOT).contains(q));
            if (okCategoria && okTexto) lista.add(p);
        }
        adapter.submitList(lista);

        if (todos.isEmpty()) {
            return;
        }
        boolean vacio = lista.isEmpty();
        rvProductos.setVisibility(vacio ? View.GONE : View.VISIBLE);
        if (vacio) {
            tvEstadoTitulo.setText(R.string.catalogo_sin_resultados);
            tvEstadoMensaje.setText(R.string.catalogo_sin_resultados_mensaje);
            btnReintentar.setVisibility(View.GONE);
        }
        layoutEstado.setVisibility(vacio ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onAnadir(@NonNull Producto p, int cantidad) {
        int anadidas = carritoDao.anadir(p.getId(), p.getNombre(), p.getPrecio(),
                p.getImagenUrl(), cantidad, p.getStock());
        MainActivity main = (MainActivity) getActivity();
        if (main == null) {
            return;
        }
        main.actualizarBadge();
        if (anadidas == cantidad) {
            main.mostrarMensaje(getString(R.string.catalogo_anadido, cantidad, p.getNombre()));
        } else {
            main.mostrarMensaje(getString(R.string.catalogo_stock_maximo, p.getStock(), p.getNombre()));
        }
    }

    @Override
    public void onFavorito(@NonNull Producto p, boolean esFavorito) {
        if (esFavorito) {
            favoritosDao.anadir(p);
        } else {
            favoritosDao.quitar(p.getId());
        }
    }

    private void mostrarMensaje(@NonNull String mensaje) {
        MainActivity main = (MainActivity) getActivity();
        if (main != null) main.mostrarMensaje(mensaje);
    }

    @Override
    public void onDestroyView() {
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }
        super.onDestroyView();
    }
}
