package com.example.marisolapp;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;
import java.util.Locale;

public class ProductoClienteAdapter extends RecyclerView.Adapter<ProductoClienteAdapter.ViewHolder> {

    private final List<Productos> listaProductos;

    public ProductoClienteAdapter(List<Productos> listaProductos) {
        this.listaProductos = listaProductos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_producto_cliente, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Productos p = listaProductos.get(position);

        holder.tvNombre.setText(p.getNombre());
        holder.tvCategoria.setText(p.getCategoria());
        holder.tvPrecio.setText(String.format(Locale.getDefault(), "L. %.2f", p.getPrecio()));

        if (p.getDescripcion() != null && !p.getDescripcion().trim().isEmpty()) {
            holder.tvDescripcion.setText(p.getDescripcion());
            holder.tvDescripcion.setVisibility(View.VISIBLE);
        } else {
            holder.tvDescripcion.setVisibility(View.GONE);
        }

        if (p.isDisponible()) {
            holder.tvEstado.setText("Disponible");
            holder.tvEstado.setTextColor(Color.parseColor("#FF8500"));
            holder.ivProducto.setAlpha(1f);
        } else {
            holder.tvEstado.setText("Agotado");
            holder.tvEstado.setTextColor(Color.parseColor("#888888"));
            holder.ivProducto.setAlpha(0.45f);
        }

        if (p.getImagenUrl() != null && !p.getImagenUrl().trim().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(p.getImagenUrl().trim())
                    .centerCrop()
                    .into(holder.ivProducto);
        } else {
            Glide.with(holder.itemView.getContext()).clear(holder.ivProducto);
            holder.ivProducto.setImageResource(android.R.drawable.ic_menu_gallery);
        }
    }

    @Override
    public int getItemCount() {
        return listaProductos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProducto;
        TextView tvNombre, tvCategoria, tvDescripcion, tvPrecio, tvEstado;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto = itemView.findViewById(R.id.ivProductoCliente);
            tvNombre = itemView.findViewById(R.id.tvNombreProductoCliente);
            tvCategoria = itemView.findViewById(R.id.tvCategoriaProductoCliente);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcionProductoCliente);
            tvPrecio = itemView.findViewById(R.id.tvPrecioProductoCliente);
            tvEstado = itemView.findViewById(R.id.tvEstadoProductoCliente);
        }
    }
}