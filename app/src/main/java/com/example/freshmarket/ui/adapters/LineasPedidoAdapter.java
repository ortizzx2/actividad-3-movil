package com.example.freshmarket.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.freshmarket.R;
import com.example.freshmarket.model.LineaPedido;
import com.example.freshmarket.util.Formatos;

import java.util.List;

/** Desglose de productos dentro del BottomSheet de detalle del pedido. */
public class LineasPedidoAdapter extends RecyclerView.Adapter<LineasPedidoAdapter.LineaViewHolder> {

    private final List<LineaPedido> lineas;

    public LineasPedidoAdapter(@NonNull List<LineaPedido> lineas) {
        this.lineas = lineas;
    }

    @NonNull
    @Override
    public LineaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_linea_pedido, parent, false);
        return new LineaViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull LineaViewHolder holder, int position) {
        holder.bind(lineas.get(position));
    }

    @Override
    public int getItemCount() {
        return lineas.size();
    }

    static class LineaViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivImagen;
        private final TextView tvNombre;
        private final TextView tvCantidadPrecio;
        private final TextView tvSubtotal;

        LineaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivLineaImagen);
            tvNombre = itemView.findViewById(R.id.tvLineaNombre);
            tvCantidadPrecio = itemView.findViewById(R.id.tvLineaCantidadPrecio);
            tvSubtotal = itemView.findViewById(R.id.tvLineaSubtotal);
        }

        void bind(@NonNull LineaPedido linea) {
            tvNombre.setText(linea.getNombre());
            tvCantidadPrecio.setText(itemView.getContext().getString(R.string.linea_cantidad_precio,
                    linea.getCantidad(), Formatos.precio(linea.getPrecioUnitario())));
            tvSubtotal.setText(Formatos.precio(linea.getSubtotal()));
            Glide.with(ivImagen)
                    .load(linea.getImagenUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivImagen);
        }
    }
}
