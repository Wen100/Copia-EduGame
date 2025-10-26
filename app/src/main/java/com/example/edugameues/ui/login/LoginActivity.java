package com.example.edugameues.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.edugameues.MainActivity;
import com.example.edugameues.R;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.preferences.SessionManager;
import com.example.edugameues.repository.UsuarioRepository;

public class LoginActivity extends AppCompatActivity {
    private EditText txtCorreo, txtContrasena;
    private Button btnIngresar;
    private TextView txtRegistrarme, txtOlvideContrasena;

    private UsuarioRepository usuarioRepository;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.pantalla_login);

        // Inicialización de vistas
        txtCorreo = findViewById(R.id.txtCorreo);
        txtContrasena = findViewById(R.id.txtContrasena);
        btnIngresar = findViewById(R.id.btnIngresar);
        txtRegistrarme = findViewById(R.id.txtRegistrarme);
        txtOlvideContrasena = findViewById(R.id.txtOlvideContrasena);

        // Inicialización de repositorios y session manager
        usuarioRepository = new UsuarioRepository(this);
        sessionManager = new SessionManager(this);

        btnIngresar.setOnClickListener(v -> loginUsuario());
        txtRegistrarme.setOnClickListener(v -> abrirRegistro());
        txtOlvideContrasena.setOnClickListener(v -> recuperarContrasena());
    }

    private void loginUsuario() {
        String correo = txtCorreo.getText().toString().trim();
        String contrasena = txtContrasena.getText().toString();

        if (TextUtils.isEmpty(correo) || TextUtils.isEmpty(contrasena)) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Intento de login en Room
        UsuarioEntity usuario = usuarioRepository.login(correo, contrasena);

        if (usuario == null) {
            Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Guardado de sesión
        sessionManager.saveUserSession(usuario.correo, usuario.correo);

        Toast.makeText(this, "Bienvenido " + usuario.nombre, Toast.LENGTH_SHORT).show();

        //Abriendo pantalla de home
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void abrirRegistro() {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }

    private void recuperarContrasena() {
        Toast.makeText(this, "Funcionalidad de recuperación de contraseña aún no implementada", Toast.LENGTH_SHORT).show();
    }
}
