package com.example.freshmarket;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.freshmarket.ui.fragments.PedidosFragment;
import com.example.freshmarket.ui.fragments.SeccionPendienteFragment;
import com.example.freshmarket.util.PermisoRedLocal;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;

/**
 * Activity principal: un FragmentContainerView y un BottomNavigationView.
 * Catálogo y Carrito usan un marcador temporal hasta integrar la rama de Isaac.
 */
public class MainActivity extends AppCompatActivity {

    private BottomNavigationView navegacion;

    /** Resultado del diálogo de permiso de red local (Android 17+). */
    private final ActivityResultLauncher<String> solicitudRedLocal =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    // La sección visible pudo fallar al cargar sin permiso: se recarga
                    mostrarFragment(crearFragment(navegacion.getSelectedItemId()));
                } else {
                    Snackbar.make(findViewById(R.id.fragmentContainer),
                                    R.string.permiso_red_local_denegado, Snackbar.LENGTH_LONG)
                            .setAnchorView(navegacion)
                            .show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        View contenedor = findViewById(R.id.fragmentContainer);
        ViewCompat.setOnApplyWindowInsetsListener(contenedor, (v, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(barras.left, barras.top, barras.right, 0);
            return insets;
        });

        navegacion = findViewById(R.id.bottomNavigation);
        navegacion.setOnItemSelectedListener(item -> {
            mostrarFragment(crearFragment(item.getItemId()));
            return true;
        });
        navegacion.setOnItemReselectedListener(item -> { /* no recargar */ });

        // El primer elemento ya viene seleccionado y no dispara el listener,
        // así que el fragment inicial se carga a mano (solo la primera vez).
        if (savedInstanceState == null) {
            mostrarFragment(crearFragment(navegacion.getSelectedItemId()));
            if (PermisoRedLocal.falta(this)) {
                solicitudRedLocal.launch(PermisoRedLocal.PERMISO);
            }
        }
    }

    private Fragment crearFragment(int itemId) {
        if (itemId == R.id.nav_pedidos) {
            return new PedidosFragment();
        } else if (itemId == R.id.nav_carrito) {
            return SeccionPendienteFragment.newInstance(R.string.menu_carrito);
        }
        return SeccionPendienteFragment.newInstance(R.string.menu_catalogo);
    }

    private void mostrarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
