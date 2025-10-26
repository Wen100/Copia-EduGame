package com.example.edugameues.ui.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.edugameues.R;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.local.utils.NetworkUtil;
import com.example.edugameues.preferences.SessionManager;
import com.example.edugameues.remote.FirebaseUsuarioRepository;
import com.example.edugameues.repository.UsuarioRepository;

public class RegisterActivity extends AppCompatActivity {
    private EditText txtNombre, txtCorreo, txtContrasena, txtConfContrasena;
    private Button btnRegistrar;
    private UsuarioRepository usuarioRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pantalla_registro);

        // Inicialización de vistas
        txtNombre = findViewById(R.id.txtNombreUsuario);
        txtCorreo = findViewById(R.id.txtCorreo);
        txtContrasena = findViewById(R.id.txtContrasena);
        txtConfContrasena = findViewById(R.id.txtConfContrasena);
        btnRegistrar = findViewById(R.id.btnRegistrar);

        // Inicialización de repositorios y session manager
        usuarioRepository = new UsuarioRepository(this);
        sessionManager = new SessionManager(this);

        btnRegistrar.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        NetworkUtil networkUtil = new NetworkUtil();

        if (!networkUtil.conexionInternet(this)) {
            Toast.makeText(this, "No hay conexión a internet", Toast.LENGTH_SHORT).show();
            return;
        }

        String nombre = txtNombre.getText().toString().trim();
        String correo = txtCorreo.getText().toString().trim();
        String contrasena = txtContrasena.getText().toString();
        String confContrasena = txtConfContrasena.getText().toString();

        // Validaciones
        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(correo) ||
                TextUtils.isEmpty(contrasena) || TextUtils.isEmpty(confContrasena)) {
            Toast.makeText(this, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (nombre.length() < 7) {
            txtNombre.setError("El nombre debe tener al menos 7 caracteres");
            txtNombre.requestFocus();
            Toast.makeText(this, "El nombre debe tener al menos 7 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nombre.length() < 7) {
            txtNombre.setError("El nombre debe tener al menos 7 caracteres");
            txtNombre.requestFocus();
            Toast.makeText(this, "El nombre debe tener al menos 7 caracteres", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            txtCorreo.setError("Ingrese un correo electrónico válido");
            txtCorreo.requestFocus();
            Toast.makeText(this, "Ingrese un correo electrónico válido", Toast.LENGTH_SHORT).show();
            return;
        }

        // Al menos una letra y un número
        boolean hasLetter = contrasena.matches(".*[A-Za-z].*");
        boolean hasDigit = contrasena.matches(".*\\d.*");

        if (!(hasLetter && hasDigit)) {
            txtContrasena.setError("La contraseña debe ser alfanumérica (letras y números)");
            txtContrasena.requestFocus();
            return;
        }
        if (contrasena.length() < 8) {
            txtContrasena.setError("La contraseña debe tener al menos 8 caracteres");
            txtContrasena.requestFocus();
            return;
        }

        if (!contrasena.equals(confContrasena)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUsuarioRepository remoteRepo = new FirebaseUsuarioRepository();
        UsuarioEntity nuevoUsuario = new UsuarioEntity(nombre, correo, contrasena);

        remoteRepo.subirUsuario(nuevoUsuario, exito -> runOnUiThread(() -> {
            if (exito) {
                // Guardado localmente
                usuarioRepository.guardarLocal(nuevoUsuario);

                // Sincronización con la nube
                usuarioRepository.sincronizarPendientes();

                Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "El correo ya está registrado o hubo un error", Toast.LENGTH_SHORT).show();
            }
        }));
    }
}
