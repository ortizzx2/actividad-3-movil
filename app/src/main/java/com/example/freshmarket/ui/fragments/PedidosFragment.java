package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.freshmarket.R;
import com.example.freshmarket.model.HistorialResponse;
import com.example.freshmarket.model.Pedido;
import com.example.freshmarket.network.ApiCallback;
import com.example.freshmarket.network.ApiClient;
import com.example.freshmarket.ui.adapters.PedidosAdapter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

import retrofit2.Call;

/**
 * Fragment 3: historial de pedidos guardados en MySQL.
 * Al abrirse hace GET historial_pedidos.php (Retrofit enqueue, fuera del hilo
 * principal) y muestra los pedidos en un RecyclerView. Al pulsar uno se abre
 * {@link DetallePedidoBottomSheet} con su desglose.
 */
public class PedidosFragment extends Fragment {

    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView rvPedidos;
    private ProgressBar progressBar;
    private View layoutEstado;
    private ImageView ivEstado;
    private TextView tvEstadoTitulo;
    private TextView tvEstadoMensaje;
    private MaterialButton btnReintentar;
    private TextView tvResumen;

    private PedidosAdapter adapter;
    @Nullable
    private Call<HistorialResponse> llamada;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        swipeRefresh = view.findViewById(R.id.swipeRefreshPedidos);
        rvPedidos = view.findViewById(R.id.rvPedidos);
        progressBar = view.findViewById(R.id.progressPedidos);
        layoutEstado = view.findViewById(R.id.layoutEstadoPedidos);
        ivEstado = view.findViewById(R.id.ivEstadoPedidos);
        tvEstadoTitulo = view.findViewById(R.id.tvEstadoTitulo);
        tvEstadoMensaje = view.findViewById(R.id.tvEstadoMensaje);
        btnReintentar = view.findViewById(R.id.btnReintentarPedidos);
        tvResumen = view.findViewById(R.id.tvResumenPedidos);

        adapter = new PedidosAdapter(this::abrirDetalle);
        rvPedidos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPedidos.setAdapter(adapter);

        swipeRefresh.setColorSchemeResources(R.color.fm_primary);
        swipeRefresh.setOnRefreshListener(() -> cargarPedidos(true));
        btnReintentar.setOnClickListener(v -> cargarPedidos(false));

        cargarPedidos(false);
    }

    /** Pide el historial al servidor. desdeSwipe evita mostrar dos indicadores de carga. */
    private void cargarPedidos(boolean desdeSwipe) {
        if (llamada != null) {
            llamada.cancel();
        }
        layoutEstado.setVisibility(View.GONE);
        if (!desdeSwipe) {
            progressBar.setVisibility(View.VISIBLE);
            if (adapter.getItemCount() == 0) {
                rvPedidos.setVisibility(View.GONE);
            }
        }

        llamada = ApiClient.getService().getHistorialPedidos(null);
        llamada.enqueue(new ApiCallback<HistorialResponse>(requireContext()) {
            @Override
            public void onExito(@NonNull HistorialResponse respuesta) {
                if (getView() == null) {
                    return;
                }
                terminarCarga();
                mostrarPedidos(respuesta.getPedidos());
            }

            @Override
            public void onError(@NonNull String mensaje) {
                if (getView() == null) {
                    return;
                }
                terminarCarga();
                mostrarError(mensaje);
            }
        });
    }

    private void terminarCarga() {
        llamada = null;
        progressBar.setVisibility(View.GONE);
        swipeRefresh.setRefreshing(false);
    }

    private void mostrarPedidos(@NonNull List<Pedido> pedidos) {
        adapter.submitList(pedidos);
        if (pedidos.isEmpty()) {
            rvPedidos.setVisibility(View.GONE);
            tvResumen.setVisibility(View.GONE);
            mostrarEstado(R.drawable.ic_receipt_long, getString(R.string.pedidos_vacio_titulo),
                    getString(R.string.pedidos_vacio_mensaje), false);
        } else {
            rvPedidos.setVisibility(View.VISIBLE);
            tvResumen.setVisibility(View.VISIBLE);
            tvResumen.setText(getResources().getQuantityString(
                    R.plurals.num_pedidos, pedidos.size(), pedidos.size()));
        }
    }

    private void mostrarError(@NonNull String mensaje) {
        // Si ya había pedidos en pantalla se mantienen; solo se avisa del error.
        if (adapter.getItemCount() > 0) {
            Snackbar
                    .make(requireView(), mensaje, Snackbar.LENGTH_LONG)
                    .setAction(R.string.reintentar, v -> cargarPedidos(false))
                    .show();
            return;
        }
        rvPedidos.setVisibility(View.GONE);
        tvResumen.setVisibility(View.GONE);
        mostrarEstado(R.drawable.ic_cloud_off, getString(R.string.pedidos_error_titulo), mensaje, true);
    }

    private void mostrarEstado(@DrawableRes int icono, String titulo, String mensaje, boolean conReintentar) {
        ivEstado.setImageResource(icono);
        tvEstadoTitulo.setText(titulo);
        tvEstadoMensaje.setText(mensaje);
        btnReintentar.setVisibility(conReintentar ? View.VISIBLE : View.GONE);
        layoutEstado.setVisibility(View.VISIBLE);
    }

    private void abrirDetalle(@NonNull Pedido pedido) {
        if (getChildFragmentManager().findFragmentByTag(DetallePedidoBottomSheet.TAG) == null) {
            DetallePedidoBottomSheet.newInstance(pedido)
                    .show(getChildFragmentManager(), DetallePedidoBottomSheet.TAG);
        }
    }

    @Override
    public void onDestroyView() {
        // Cancelar evita que la respuesta llegue cuando la vista ya no existe
        if (llamada != null) {
            llamada.cancel();
            llamada = null;
        }
        super.onDestroyView();
    }
}
