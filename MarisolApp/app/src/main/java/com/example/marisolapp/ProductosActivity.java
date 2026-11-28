package com.example.marisolapp;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductosActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private RecyclerView rvProductos;
    private ProgressBar progressProductos;
    private TextView tvSinProductos;
    private TextInputEditText etBuscar;

    private final List<Productos> listaCompleta = new ArrayList<>();
    private final List<Productos> listaMostrada = new ArrayList<>();
    private ProductoClienteAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_productos);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();

        ImageButton btnRegresar = findViewById(R.id.btnRegresarProductosCliente);
        rvProductos = findViewById(R.id.rvProductosCliente);
        progressProductos = findViewById(R.id.progressProductos);
        tvSinProductos = findViewById(R.id.tvSinProductosCliente);
        etBuscar = findViewById(R.id.etBuscarProducto);

        adapter = new ProductoClienteAdapter(listaMostrada);
        rvProductos.setLayoutManager(new GridLayoutManager(this, 2));
        rvProductos.setAdapter(adapter);

        btnRegresar.setOnClickListener(v -> finish());

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        escucharProductosEnTiempoReal();
    }

    private void escucharProductosEnTiempoReal() {
        db.collection("productos")
                .orderBy("nombre", Query.Direction.ASCENDING)
                .addSnapshotListener(this, (snapshots, error) -> {
                    progressProductos.setVisibility(View.GONE);

                    if (error != null) {
                        Toast.makeText(this, "Error al cargar productos: " + error.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    listaCompleta.clear();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Productos p = doc.toObject(Productos.class);
                            if (p != null) {
                                p.setId(doc.getId());
                                listaCompleta.add(p);
                            }
                        }
                    }

                    String texto = etBuscar.getText() != null ? etBuscar.getText().toString() : "";
                    filtrar(texto);
                });
    }

    private void filtrar(String texto) {
        String q = texto.trim().toLowerCase(Locale.ROOT);

        listaMostrada.clear();
        for (Productos p : listaCompleta) {
            String nombre = p.getNombre() != null ? p.getNombre().toLowerCase(Locale.ROOT) : "";
            String categoria = p.getCategoria() != null ? p.getCategoria().toLowerCase(Locale.ROOT) : "";
            if (q.isEmpty() || nombre.contains(q) || categoria.contains(q)) {
                listaMostrada.add(p);
            }
        }

        adapter.notifyDataSetChanged();
        tvSinProductos.setText(listaCompleta.isEmpty()
                ? "Por el momento no hay productos disponibles."
                : "No se encontraron productos con esa búsqueda.");
        tvSinProductos.setVisibility(listaMostrada.isEmpty() ? View.VISIBLE : View.GONE);
    }
}