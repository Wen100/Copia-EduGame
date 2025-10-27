package com.example.edugameues.ui.login;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.edugameues.R;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.preferences.SessionManager;
import com.example.edugameues.repository.UsuarioRepository;

public class PerfilActivity extends AppCompatActivity {
    private TextView txtNombre, txtLogros, txtProgreso, txtPuntaje;
    private Button btnSincronizar, btnEliminarCuenta;
    private ImageView btnEditar;
    private SessionManager sessionManager;
    private UsuarioRepository usuarioRepository;
    private UsuarioEntity usuarioActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pantalla_perfil);

        sessionManager = new SessionManager(this);
        usuarioRepository = new UsuarioRepository(this);

        inicializarVistas();
        cargarDatosUsuario();

        txtNombre.setOnClickListener(v -> editarPerfil());
        btnSincronizar.setOnClickListener(v -> sincronizarDatos());
        btnEliminarCuenta.setOnClickListener(v -> confirmarEliminarCuenta());
    }

    private void inicializarVistas() {
        txtNombre = findViewById(R.id.btnNombre);
        txtLogros = findViewById(R.id.txtCantidadLogros);
        txtProgreso = findViewById(R.id.txtProgreso);
        txtPuntaje = findViewById(R.id.txtPuntaje);
        btnSincronizar = findViewById(R.id.btnSincronizar);
        btnEliminarCuenta = findViewById(R.id.btnEliminarCuenta);
        //btnEditar = findViewById(R.id.btnEditarPerfil);
    }

    private void cargarDatosUsuario() {
        String correo = sessionManager.getUserEmail();
        if (correo == null) {
            Toast.makeText(this, "No hay sesión activa", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
/*
        usuarioActual = usuarioRepository.obtenerPorCorreo(correo);

        if (usuarioActual != null) {
            txtNombre.setText(usuarioActual.nombre);
        } else {
            Toast.makeText(this, "Error al cargar el usuario", Toast.LENGTH_SHORT).show();
        }*/
    }

    private void editarPerfil() {
        if (usuarioActual == null) return;

        // Creación de campo de texto dentro del diálogo
        final EditText input = new EditText(this);
        input.setHint("Nuevo nombre");
        input.setText(usuarioActual.nombre);

        new AlertDialog.Builder(this)
                .setTitle("Editar nombre")
                .setMessage("Ingrese su nuevo nombre:")
                .setView(input)
                .setPositiveButton("Guardar", (DialogInterface dialog, int which) -> {
                    String nuevoNombre = input.getText().toString().trim();

                    if (nuevoNombre.isEmpty()) {
                        Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Actualización localmente
                    usuarioActual.nombre = nuevoNombre;
                    usuarioRepository.guardarLocal(usuarioActual);
                    txtNombre.setText(nuevoNombre);

                    // Sincronización con Firestore
                    usuarioRepository.sincronizarPendientes();

                    Toast.makeText(this, "Nombre actualizado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void sincronizarDatos() {
        usuarioRepository.sincronizarPendientes();
        Toast.makeText(this, "Sincronización completada", Toast.LENGTH_SHORT).show();
    }

    private void confirmarEliminarCuenta() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar cuenta")
                .setMessage("¿Seguro que deseas eliminar tu cuenta?")
                .setPositiveButton("Sí", (DialogInterface dialog, int which) -> eliminarCuenta())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarCuenta() {
        if (usuarioActual != null) {
            usuarioRepository.eliminar(usuarioActual);
            sessionManager.logout();

            Toast.makeText(this, "Cuenta eliminada", Toast.LENGTH_SHORT).show();

            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "No se encontró el usuario", Toast.LENGTH_SHORT).show();
        }
    }
}
