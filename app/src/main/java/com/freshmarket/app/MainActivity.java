package com.freshmarket.app;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.freshmarket.app.database.CarritoDao;
import com.freshmarket.app.databinding.ActivityMainBinding;
import com.freshmarket.app.network.PermisoRedLocal;
import com.freshmarket.app.ui.fragments.CarritoFragment;
import com.freshmarket.app.ui.fragments.CatalogoFragment;
import com.freshmarket.app.ui.fragments.FavoritosFragment;
import com.freshmarket.app.ui.fragments.PedidosFragment;
import com.google.android.material.badge.BadgeDrawable;

/**
 * Actividad principal: contiene el contenedor de fragments y la barra de navegación inferior.
 * Cada opción del menú sustituye (replace) el fragment que se ve en pantalla.
 */
public class MainActivity extends AppCompatActivity {

    // ViewBinding: acceso a las vistas de activity_main.xml sin findViewById
    private ActivityMainBinding binding;

    // Android 17+: permiso para conectar con el servidor XAMPP de la red local.
    // Si el usuario lo concede, recargamos la pantalla actual para repetir la petición.
    private final ActivityResultLauncher<String> permisoRedLocal = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    Fragment actual = fragmentDeLaPestana(binding.bottomNav.getSelectedItemId());
                    if (actual != null) mostrarFragment(actual);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Dejamos sitio para las barras del sistema (barra de estado y de navegación)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            // Los consumimos para que el BottomNavigationView no añada otro margen inferior
            return WindowInsetsCompat.CONSUMED;
        });

        // Al pulsar una opción del menú cargamos su fragment
        binding.bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = fragmentDeLaPestana(item.getItemId());
            if (fragment != null) mostrarFragment(fragment);
            return true;
        });

        // Si se vuelve a pulsar la pestaña actual no hacemos nada (evita recargar)
        binding.bottomNav.setOnItemReselectedListener(item -> { });

        // Pantalla inicial: solo la primera vez (al girar la pantalla Android ya restaura el fragment)
        if (savedInstanceState == null) {
            mostrarFragment(new CatalogoFragment());
        }

        if (PermisoRedLocal.hayQuePedirlo(this)) {
            permisoRedLocal.launch(PermisoRedLocal.PERMISO);
        }
    }

    /** Fragment que corresponde a cada opción del menú inferior. */
    private Fragment fragmentDeLaPestana(int id) {
        if (id == R.id.nav_catalogo) return new CatalogoFragment();
        if (id == R.id.nav_carrito) return new CarritoFragment();
        if (id == R.id.nav_pedidos) return new PedidosFragment();
        if (id == R.id.nav_favoritos) return new FavoritosFragment();
        return null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Al arrancar y al volver a la app ponemos el badge con las unidades guardadas en SQLite
        refrescarBadgeCarrito();
    }

    /** Lee de SQLite cuántas unidades hay en el carrito y actualiza el badge. */
    public void refrescarBadgeCarrito() {
        try {
            actualizarBadgeCarrito(new CarritoDao(this).contarUnidades());
        } catch (Exception e) {
            // Si fallara la base de datos no cerramos la app: simplemente ocultamos el badge
            actualizarBadgeCarrito(0);
        }
    }

    /** Sustituye el fragment que hay en el contenedor por el que recibe. */
    private void mostrarFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    /**
     * Muestra el número de unidades del carrito en el icono del menú.
     * Si la cantidad es 0 se oculta el badge.
     */
    public void actualizarBadgeCarrito(int cantidad) {
        if (cantidad > 0) {
            BadgeDrawable badge = binding.bottomNav.getOrCreateBadge(R.id.nav_carrito);
            badge.setNumber(cantidad);
            badge.setVisible(true);
        } else {
            binding.bottomNav.removeBadge(R.id.nav_carrito);
        }
    }
}
