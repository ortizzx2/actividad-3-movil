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
import com.example.freshmarket.model.Favorito;
import com.example.freshmarket.util.Formatos;
import com.google.android.material.button.MaterialButton;

/** Favoritos guardados en SQLite: añadir al carrito con un toque o quitar. */
public class FavoritoAdapter extends ListAdapter<Favorito, FavoritoAdapter.FavoritoViewHolder> {

    public interface Listener {
        void onAnadir(@NonNull Favorito favorito);

        void onQuitar(@NonNull Favorito favorito);
    }

    private final Listener listener;

    public FavoritoAdapter(@NonNull Listener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public FavoritoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_favorito, parent, false);
        return new FavoritoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull FavoritoViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class FavoritoViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivImagen;
        private final TextView tvNombre;
        private final TextView tvCategoria;
        private final TextView tvPrecio;
        private final ImageButton btnQuitar;
        private final MaterialButton btnAnadir;

        FavoritoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivImagen = itemView.findViewById(R.id.ivProductoFavorito);
            tvNombre = itemView.findViewById(R.id.tvNombreFavorito);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaFavorito);
            tvPrecio = itemView.findViewById(R.id.tvPrecioFavorito);
            btnQuitar = itemView.findViewById(R.id.btnQuitarFavorito);
            btnAnadir = itemView.findViewById(R.id.btnAnadirFavorito);
        }

        void bind(@NonNull Favorito f, @NonNull Listener listener) {
            tvNombre.setText(f.getNombre());
            tvCategoria.setText(f.getCategoria());
            tvPrecio.setText(Formatos.precio(f.getPrecio()));
            Glide.with(ivImagen).load(f.getImagenUrl())
                    .placeholder(R.drawable.ic_image_placeholder)
                    .error(R.drawable.ic_image_placeholder)
                    .centerCrop()
                    .into(ivImagen);
            btnAnadir.setOnClickListener(v -> listener.onAnadir(f));
            btnQuitar.setOnClickListener(v -> listener.onQuitar(f));
        }
    }

    private static final DiffUtil.ItemCallback<Favorito> DIFF = new DiffUtil.ItemCallback<Favorito>() {
        @Override
        public boolean areItemsTheSame(@NonNull Favorito a, @NonNull Favorito b) {
            return a.getProductoId() == b.getProductoId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Favorito a, @NonNull Favorito b) {
            return a.equals(b);
        }
    };
}
