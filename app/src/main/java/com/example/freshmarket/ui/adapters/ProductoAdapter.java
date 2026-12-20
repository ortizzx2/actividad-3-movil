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
import com.example.freshmarket.model.Producto;
import com.example.freshmarket.util.Formatos;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Catálogo: una tarjeta por producto con imagen (Glide), precio, stock, favorito,
 * contador -/+ y botón Añadir. La cantidad elegida y el favorito se guardan por
 * producto para que no se pierdan al reciclar celdas o al filtrar.
 */
public class ProductoAdapter extends ListAdapter<Producto, ProductoAdapter.ProductoViewHolder> {

    public interface Listener {
        void onAnadir(@NonNull Producto producto, int cantidad);

        void onFavorito(@NonNull Producto producto, boolean esFavorito);
    }

    private final Listener listener;
    private final Set<Integer> favoritos = new HashSet<>();
    private final Map<Integer, Integer> cantidades = new HashMap<>();

    public ProductoAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    public void setFavoritos(@NonNull Set<Integer> ids) {
        favoritos.clear();
        favoritos.addAll(ids);
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_producto, parent, false);
        return new ProductoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ProductoViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivImagen;
        private final TextView tvNombre;
        private final TextView tvCategoria;
        private final TextView tvPrecio;
        private final TextView tvStock;
        private final TextView tvCantidad;
        private final ImageButton btnFavorito;
        private final ImageButton btnMenos;
        private final ImageButton btnMas;
        private final MaterialButton btnAnadir;

        ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivProducto);
            tvNombre = itemView.findViewById(R.id.tvNombreProducto);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaProducto);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProducto);
            tvStock = itemView.findViewById(R.id.tvStockProducto);
            tvCantidad = itemView.findViewById(R.id.tvCantidadProducto);
            btnFavorito = itemView.findViewById(R.id.btnFavorito);
            btnMenos = itemView.findViewById(R.id.btnMenosProducto);
            btnMas = itemView.findViewById(R.id.btnMasProducto);
            btnAnadir = itemView.findViewById(R.id.btnAnadirProducto);
        }

        void bind(@NonNull Producto p) {
            tvNombre.setText(p.getNombre());
            tvCategoria.setText(p.getCategoria());
            tvPrecio.setText(Formatos.precio(p.getPrecio()));
            tvStock.setText(itemView.getContext().getString(R.string.catalogo_stock, p.getStock()));
            Glide.with(ivImagen).load(p.getImagenUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivImagen);

            pintarFavorito(p);
            btnFavorito.setOnClickListener(v -> {
                boolean ahora = !favoritos.contains(p.getId());
                if (ahora) favoritos.add(p.getId());
                else favoritos.remove(p.getId());
                pintarFavorito(p);
                listener.onFavorito(p, ahora);
            });

            pintarCantidad(cantidad(p));
            btnMas.setOnClickListener(v -> {
                int c = cantidad(p);
                if (c < maximo(p)) guardarCantidad(p, c + 1);
            });
            btnMenos.setOnClickListener(v -> {
                int c = cantidad(p);
                if (c > 1) guardarCantidad(p, c - 1);
            });
            btnAnadir.setOnClickListener(v -> {
                listener.onAnadir(p, cantidad(p));
                guardarCantidad(p, 1);
            });
        }

        private int maximo(@NonNull Producto p) {
            return Math.max(1, p.getStock());
        }

        private int cantidad(@NonNull Producto p) {
            Integer c = cantidades.get(p.getId());
            return Math.max(1, Math.min(c != null ? c : 1, maximo(p)));
        }

        private void guardarCantidad(@NonNull Producto p, int c) {
            cantidades.put(p.getId(), c);
            pintarCantidad(c);
        }

        private void pintarCantidad(int c) {
            tvCantidad.setText(itemView.getContext().getString(R.string.catalogo_cantidad, c));
        }

        private void pintarFavorito(@NonNull Producto p) {
            boolean fav = favoritos.contains(p.getId());
            btnFavorito.setImageResource(fav ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            btnFavorito.setContentDescription(itemView.getContext().getString(
                    fav ? R.string.desc_quitar_favorito : R.string.desc_marcar_favorito));
        }
    }

    private static final DiffUtil.ItemCallback<Producto> DIFF = new DiffUtil.ItemCallback<Producto>() {
        @Override
        public boolean areItemsTheSame(@NonNull Producto a, @NonNull Producto b) {
            return a.getId() == b.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Producto a, @NonNull Producto b) {
            return Double.compare(a.getPrecio(), b.getPrecio()) == 0
                    && a.getStock() == b.getStock()
                    && Objects.equals(a.getNombre(), b.getNombre())
                    && Objects.equals(a.getCategoria(), b.getCategoria())
                    && Objects.equals(a.getImagenUrl(), b.getImagenUrl());
        }
    };
}
