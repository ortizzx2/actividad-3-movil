package com.example.freshmarket.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.freshmarket.R;
import com.example.freshmarket.model.Pedido;
import com.example.freshmarket.util.Formatos;

/** Lista del historial: una tarjeta por pedido. */
public class PedidosAdapter extends ListAdapter<Pedido, PedidosAdapter.PedidoViewHolder> {

    public interface OnPedidoClickListener {
        void onPedidoClick(@NonNull Pedido pedido);
    }

    private final OnPedidoClickListener listener;

    public PedidosAdapter(@NonNull OnPedidoClickListener listener) {
        super(DIFF);
        this.listener = listener;
    }

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pedido, parent, false);
        return new PedidoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class PedidoViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNumero;
        private final TextView tvFecha;
        private final TextView tvCliente;
        private final TextView tvArticulos;
        private final TextView tvTotal;

        PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumero = itemView.findViewById(R.id.tvNumeroPedido);
            tvFecha = itemView.findViewById(R.id.tvFechaPedido);
            tvCliente = itemView.findViewById(R.id.tvClientePedido);
            tvArticulos = itemView.findViewById(R.id.tvArticulosPedido);
            tvTotal = itemView.findViewById(R.id.tvTotalPedido);
        }

        void bind(@NonNull Pedido pedido, @NonNull OnPedidoClickListener listener) {
            tvNumero.setText(itemView.getContext().getString(R.string.pedido_numero, pedido.getId()));
            tvFecha.setText(Formatos.fecha(pedido.getFechaPedido()));
            tvCliente.setText(pedido.getClienteNombre());
            tvArticulos.setText(itemView.getResources().getQuantityString(
                    R.plurals.num_articulos, pedido.getNumArticulos(), pedido.getNumArticulos()));
            tvTotal.setText(Formatos.precio(pedido.getTotal()));
            itemView.setOnClickListener(v -> listener.onPedidoClick(pedido));
        }
    }

    private static final DiffUtil.ItemCallback<Pedido> DIFF = new DiffUtil.ItemCallback<Pedido>() {
        @Override
        public boolean areItemsTheSame(@NonNull Pedido a, @NonNull Pedido b) {
            return a.getId() == b.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Pedido a, @NonNull Pedido b) {
            return a.getTotal() == b.getTotal()
                    && a.getNumArticulos() == b.getNumArticulos()
                    && String.valueOf(a.getFechaPedido()).equals(String.valueOf(b.getFechaPedido()))
                    && String.valueOf(a.getClienteNombre()).equals(String.valueOf(b.getClienteNombre()));
        }
    };
}
