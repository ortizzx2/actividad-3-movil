package com.example.freshmarket.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.freshmarket.R;
import com.example.freshmarket.model.ItemCarrito;
import com.example.freshmarket.util.Formatos;

/** Líneas del carrito (SQLite): imagen, precio unitario, -/+, subtotal y papelera. */
public class CarritoAdapter extends ListAdapter<ItemCarrito, CarritoAdapter.CarritoViewHolder> {

    public interface Listener {
        void onCambiarCantidad(@NonNull ItemCarrito item, int nuevaCantidad);

        void onEliminar(@NonNull ItemCarrito item);
    }

    private final Listener listener;

    public CarritoAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    public ItemCarrito getItemEn(int posicion) {
        return getItem(posicion);
    }

    @NonNull
    @Override
    public CarritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_carrito, parent, false);
        return new CarritoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull CarritoViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class CarritoViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivImagen;
        private final TextView tvNombre;
        private final TextView tvPrecio;
        private final TextView tvCantidad;
        private final TextView tvSubtotal;
        private final ImageButton btnMenos;
        private final ImageButton btnMas;
        private final ImageButton btnEliminar;

        CarritoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivProductoCarrito);
            tvNombre = itemView.findViewById(R.id.tvNombreCarrito);
            tvPrecio = itemView.findViewById(R.id.tvPrecioCarrito);
            tvCantidad = itemView.findViewById(R.id.tvCantidadCarrito);
            tvSubtotal = itemView.findViewById(R.id.tvSubtotalCarrito);
            btnMenos = itemView.findViewById(R.id.btnMenosCarrito);
            btnMas = itemView.findViewById(R.id.btnMasCarrito);
            btnEliminar = itemView.findViewById(R.id.btnEliminarCarrito);
        }

        void bind(@NonNull ItemCarrito item, @NonNull Listener listener) {
            tvNombre.setText(item.getNombre());
            tvPrecio.setText(itemView.getContext().getString(R.string.carrito_precio_unidad,
                    Formatos.precio(item.getPrecio())));
            tvCantidad.setText(itemView.getContext().getString(R.string.catalogo_cantidad, item.getCantidad()));
            tvSubtotal.setText(Formatos.precio(item.getSubtotal()));
            Glide.with(ivImagen).load(item.getImagenUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivImagen);

            btnMas.setOnClickListener(v -> listener.onCambiarCantidad(item, item.getCantidad() + 1));
            btnMenos.setOnClickListener(v -> {
                if (item.getCantidad() > 1) listener.onCambiarCantidad(item, item.getCantidad() - 1);
            });
            btnEliminar.setOnClickListener(v -> listener.onEliminar(item));
        }
    }

    private static final DiffUtil.ItemCallback<ItemCarrito> DIFF = new DiffUtil.ItemCallback<ItemCarrito>() {
        @Override
        public boolean areItemsTheSame(@NonNull ItemCarrito a, @NonNull ItemCarrito b) {
            return a.getProductoId() == b.getProductoId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull ItemCarrito a, @NonNull ItemCarrito b) {
            return a.equals(b);
        }
    };
}
