package com.example.freshmarket.ui.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.os.BundleCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.R;
import com.example.freshmarket.model.Pedido;
import com.example.freshmarket.ui.adapters.LineasPedidoAdapter;
import com.example.freshmarket.util.Formatos;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

/** Hoja inferior con el desglose de productos de un pedido del historial. */
public class DetallePedidoBottomSheet extends BottomSheetDialogFragment {

    public static final String TAG = "DetallePedido";
    private static final String ARG_PEDIDO = "pedido";

    public static DetallePedidoBottomSheet newInstance(@NonNull Pedido pedido) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_PEDIDO, pedido);
        DetallePedidoBottomSheet hoja = new DetallePedidoBottomSheet();
        hoja.setArguments(args);
        return hoja;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialogo = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        BottomSheetBehavior<?> comportamiento = dialogo.getBehavior();
        comportamiento.setSkipCollapsed(true);
        comportamiento.setState(BottomSheetBehavior.STATE_EXPANDED);
        return dialogo;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.bottom_sheet_detalle_pedido, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Pedido pedido = getArguments() != null
                ? BundleCompat.getSerializable(getArguments(), ARG_PEDIDO, Pedido.class)
                : null;
        if (pedido == null) {
            dismiss();
            return;
        }

        ((TextView) view.findViewById(R.id.tvDetalleTitulo))
                .setText(getString(R.string.pedido_numero, pedido.getId()));
        ((TextView) view.findViewById(R.id.tvDetalleFecha))
                .setText(Formatos.fecha(pedido.getFechaPedido()));
        ((TextView) view.findViewById(R.id.tvDetalleCliente)).setText(pedido.getClienteNombre());
        ((TextView) view.findViewById(R.id.tvDetalleDireccion)).setText(pedido.getDireccion());
        ((TextView) view.findViewById(R.id.tvDetalleArticulos)).setText(getResources().getQuantityString(
                R.plurals.num_articulos, pedido.getNumArticulos(), pedido.getNumArticulos()));

        RecyclerView rvLineas = view.findViewById(R.id.rvLineasPedido);
        rvLineas.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvLineas.setNestedScrollingEnabled(false);
        rvLineas.setAdapter(new LineasPedidoAdapter(pedido.getLineas()));

        ((TextView) view.findViewById(R.id.tvDetalleBase)).setText(Formatos.precio(pedido.getBaseImponible()));
        ((TextView) view.findViewById(R.id.tvDetalleIva)).setText(Formatos.precio(pedido.getIva()));
        ((TextView) view.findViewById(R.id.tvDetalleTotal)).setText(Formatos.precio(pedido.getTotal()));

        view.findViewById(R.id.btnCerrarDetalle).setOnClickListener(v -> dismiss());

        // Edge-to-edge: deja sitio para la barra de navegación bajo el botón Cerrar
        View contenido = view.findViewById(R.id.contenidoDetalle);
        int paddingInferior = contenido.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(contenido, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.navigationBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(),
                    paddingInferior + barras.bottom);
            return insets;
        });
    }
}
