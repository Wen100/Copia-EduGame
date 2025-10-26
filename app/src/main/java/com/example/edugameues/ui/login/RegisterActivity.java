package com.example.edugameues.ui.login;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.edugameues.R;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.preferences.SessionManager;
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

        if (!contrasena.equals(confContrasena)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        // Revisión si correo ya existe localmente
        UsuarioEntity existente = usuarioRepository.login(correo, contrasena);
        if (existente != null) {
            Toast.makeText(this, "El correo ya está registrado", Toast.LENGTH_SHORT).show();
            return;
        }

        // Creación de entidad
        UsuarioEntity nuevoUsuario = new UsuarioEntity(nombre, correo, contrasena);

        // Guardado localmente
        usuarioRepository.guardarLocal(nuevoUsuario);

        // Guardado en la nube
        usuarioRepository.sincronizarPendientes();

        // Guardado de sesión
        sessionManager.saveUserSession(nuevoUsuario.correo, nuevoUsuario.correo);

        Toast.makeText(this, "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
        finish();
    }
}
