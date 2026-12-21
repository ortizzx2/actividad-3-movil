package com.example.freshmarket.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.MainActivity;
import com.example.freshmarket.R;
import com.example.freshmarket.database.CarritoDao;
import com.example.freshmarket.model.CrearPedidoResponse;
import com.example.freshmarket.model.ItemCarrito;
import com.example.freshmarket.model.PedidoRequest;
import com.example.freshmarket.network.ApiCallback;
import com.example.freshmarket.network.ApiClient;
import com.example.freshmarket.ui.adapters.CarritoAdapter;
import com.example.freshmarket.util.Formatos;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import retrofit2.Call;

/**
 * Fragment 2: carrito. Lee de SQLite (funciona sin conexión), cada cambio hace
 * UPDATE/DELETE y recalcula base, IVA 10 % y total. "Confirmar pedido" pide los
 * datos en un diálogo y envía POST crear_pedido.php; si va bien, vacía el carrito.
 */
public class CarritoFragment extends Fragment implements CarritoAdapter.Listener {

    private static final double IVA = 0.10;

    private RecyclerView rvCarrito;
    private View layoutVacio;
    private View cardResumen;
    private TextView tvBase;
    private TextView tvIva;
    private TextView tvTotal;
    private ProgressBar progressBar;
    private MaterialButton btnConfirmar;

    private CarritoAdapter adapter;
    private CarritoDao dao;
    @Nullable
    private Call<CrearPedidoResponse> llamada;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_carrito, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rvCarrito = view.findViewById(R.id.rvCarrito);
        layoutVacio = view.findViewById(R.id.layoutCarritoVacio);
        cardResumen = view.findViewById(R.id.cardResumenCarrito);
        tvBase = view.findViewById(R.id.tvBaseCarrito);
        tvIva = view.findViewById(R.id.tvIvaCarrito);
        tvTotal = view.findViewById(R.id.tvTotalCarrito);
        progressBar = view.findViewById(R.id.progressCarrito);
        btnConfirmar = view.findViewById(R.id.btnConfirmarPedido);

        dao = new CarritoDao(requireContext());
        adapter = new CarritoAdapter(this);
        rvCarrito.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCarrito.setAdapter(adapter);

        // Deslizar una línea a cualquier lado la elimina (con opción de deshacer)
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                                  @NonNull RecyclerView.ViewHolder destino) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direccion) {
                int pos = vh.getBindingAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    onEliminar(adapter.getItemEn(pos));
                } else {
                    refrescar();
                }
            }
        }).attachToRecyclerView(rvCarrito);

        btnConfirmar.setOnClickListener(v -> pedirDatosCliente());
        refrescar();
    }

    /** Relee SQLite y repinta lista, resumen y badge. */
    private void refrescar() {
        List<ItemCarrito> items = dao.obtenerTodos();
        adapter.submitList(items);

        double base = calcularBase(items);
        double iva = redondear(base * IVA);
        tvBase.setText(Formatos.precio(base));
        tvIva.setText(Formatos.precio(iva));
        tvTotal.setText(Formatos.precio(redondear(base + iva)));

        boolean vacio = items.isEmpty();
        layoutVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
        rvCarrito.setVisibility(vacio ? View.GONE : View.VISIBLE);
        cardResumen.setVisibility(vacio ? View.GONE : View.VISIBLE);

        MainActivity main = (MainActivity) getActivity();
        if (main != null) main.actualizarBadge();
    }

    private static double calcularBase(@NonNull List<ItemCarrito> items) {
        double base = 0;
        for (ItemCarrito item : items) base += item.getSubtotal();
        return redondear(base);
    }

    private static double redondear(double importe) {
        return Math.round(importe * 100.0) / 100.0;
    }

    @Override
    public void onCambiarCantidad(@NonNull ItemCarrito item, int nuevaCantidad) {
        dao.actualizarCantidad(item.getProductoId(), nuevaCantidad);
        refrescar();
    }

    @Override
    public void onEliminar(@NonNull ItemCarrito item) {
        dao.eliminar(item.getProductoId());
        refrescar();
        MainActivity main = (MainActivity) getActivity();
        if (main == null) return;
        Snackbar.make(requireView(), getString(R.string.carrito_eliminado, item.getNombre()),
                        Snackbar.LENGTH_LONG)
                .setAnchorView(main.getNavegacion())
                .setAction(R.string.carrito_deshacer, v -> {
                    dao.restaurar(item);
                    if (getView() != null) refrescar();
                })
                .show();
    }

    private void pedirDatosCliente() {
        if (dao.obtenerTodos().isEmpty()) {
            mostrarMensaje(getString(R.string.carrito_vacio_titulo));
            return;
        }
        View vista = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_confirmar_pedido, null, false);
        TextInputLayout tilNombre = vista.findViewById(R.id.tilNombreCliente);
        TextInputLayout tilDireccion = vista.findViewById(R.id.tilDireccionCliente);
        TextInputEditText etNombre = vista.findViewById(R.id.etNombreCliente);
        TextInputEditText etDireccion = vista.findViewById(R.id.etDireccionCliente);
        quitarErrorAlEscribir(etNombre, tilNombre);
        quitarErrorAlEscribir(etDireccion, tilDireccion);
        ((TextView) vista.findViewById(R.id.tvTotalDialogo)).setText(
                getString(R.string.carrito_dialogo_total, tvTotal.getText()));

        AlertDialog dialogo = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.carrito_dialogo_titulo)
                .setView(vista)
                .setNegativeButton(R.string.carrito_cancelar, null)
                // El botón Enviar se configura al mostrarse para poder validar sin cerrar
                .setPositiveButton(R.string.carrito_enviar, null)
                .create();
        dialogo.setOnShowListener(d -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String nombre = texto(etNombre);
                    String direccion = texto(etDireccion);
                    tilNombre.setError(nombre.isEmpty() ? getString(R.string.carrito_campo_obligatorio) : null);
                    tilDireccion.setError(direccion.isEmpty() ? getString(R.string.carrito_campo_obligatorio) : null);
                    if (!nombre.isEmpty() && !direccion.isEmpty()) {
                        dialogo.dismiss();
                        enviarPedido(nombre, direccion);
                    }
                }));
        dialogo.show();
    }

    /** El aviso "Campo obligatorio" desaparece en cuanto se escribe algo. */
    private static void quitarErrorAlEscribir(@NonNull TextInputEditText campo,
                                              @NonNull TextInputLayout contenedor) {
        campo.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (contenedor.getError() != null && s.toString().trim().length() > 0) {
                    contenedor.setError(null);
                }
            }
        });
    }

    @NonNull
    private static String texto(@NonNull TextInputEditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }

    private void enviarPedido(@NonNull String nombre, @NonNull String direccion) {
        List<ItemCarrito> items = dao.obtenerTodos();
        if (items.isEmpty()) {
            refrescar();
            return;
        }
        double base = calcularBase(items);
        PedidoRequest pedido = new PedidoRequest(nombre, direccion, redondear(base * (1 + IVA)));
        for (ItemCarrito item : items) {
            pedido.addLinea(item.getProductoId(), item.getCantidad(), item.getPrecio());
        }

        cargando(true);
        // No se cancela en onDestroyView: si el pedido llega a MySQL, el carrito debe vaciarse igual
        llamada = ApiClient.getService().crearPedido(pedido);
        llamada.enqueue(new ApiCallback<CrearPedidoResponse>(requireContext()) {
            @Override
            public void onExito(@NonNull CrearPedidoResponse respuesta) {
                // El pedido ya está en MySQL: el carrito se vacía aunque la vista ya no exista
                dao.vaciar();
                llamada = null;
                if (getView() == null) {
                    return;
                }
                cargando(false);
                refrescar();
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle(R.string.carrito_pedido_ok_titulo)
                        .setMessage(getString(R.string.carrito_pedido_ok_mensaje,
                                respuesta.getPedidoId(), Formatos.precio(respuesta.getTotal())))
                        .setPositiveButton(R.string.carrito_aceptar, null)
                        .show();
            }

            @Override
            public void onError(@NonNull String mensaje) {
                llamada = null;
                if (getView() == null) {
                    return;
                }
                cargando(false);
                // El carrito se conserva en SQLite para reintentar más tarde
                mostrarMensaje(mensaje);
            }
        });
    }

    private void cargando(boolean activo) {
        progressBar.setVisibility(activo ? View.VISIBLE : View.GONE);
        btnConfirmar.setEnabled(!activo);
        btnConfirmar.setText(activo ? R.string.carrito_enviando : R.string.carrito_confirmar);
    }

    private void mostrarMensaje(@NonNull String mensaje) {
        MainActivity main = (MainActivity) getActivity();
        if (main != null && !TextUtils.isEmpty(mensaje)) main.mostrarMensaje(mensaje);
    }
}
