package com.example.edugameues.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.edugameues.MainActivity;
import com.example.edugameues.R;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.local.utils.NetworkUtil;
import com.example.edugameues.preferences.SessionManager;
import com.example.edugameues.remote.FirebaseUsuarioRepository;
import com.example.edugameues.repository.UsuarioRepository;

public class LoginActivity extends AppCompatActivity {
    private EditText txtCorreo, txtContrasena;
    private Button btnIngresar;
    private TextView txtRegistrarme, txtOlvideContrasena;

    private UsuarioRepository usuarioRepository;
    private SessionManager sessionManager;
    private CheckBox chkRecordar;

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
        chkRecordar = findViewById(R.id.chkRecordar);

        // Inicialización de repositorios y session manager
        usuarioRepository = new UsuarioRepository(this);
        sessionManager = new SessionManager(this);

        //Autocompletar correo y contraseña guardados
        String savedEmail = sessionManager.getUserEmail();
        String savedPassword = sessionManager.getUserPassword();

        if (savedEmail != null && savedPassword != null) {
            txtCorreo.setText(savedEmail);
            txtContrasena.setText(savedPassword);
            chkRecordar.setChecked(true);
        }
        btnIngresar.setOnClickListener(v -> loginUsuario());
        txtRegistrarme.setOnClickListener(v -> abrirRegistro());
        txtOlvideContrasena.setOnClickListener(v -> recuperarContrasena());
    }

    private void loginUsuario() {
        NetworkUtil networkUtil = new NetworkUtil();

        if (!networkUtil.conexionInternet(this)) {
            Toast.makeText(this, "No hay conexión a internet", Toast.LENGTH_SHORT).show();
            return;
        }

        String correo = txtCorreo.getText().toString().trim();
        String contrasena = txtContrasena.getText().toString();

        // Validación de campos
        if (TextUtils.isEmpty(correo) || TextUtils.isEmpty(contrasena)) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validación de formato de correo
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            txtCorreo.setError("Ingrese un correo electrónico válido");
            Toast.makeText(this, "Ingrese un correo electrónico válido", Toast.LENGTH_SHORT).show();
            txtCorreo.requestFocus();
            return;
        }

        // Validación de formato alfanumérico
        if (!contrasena.matches("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]+$")) {
            txtContrasena.setError("La contraseña debe ser alfanumérica (letras y números)");
            return;
        }

        // Validación de longitud de contraseña
        if (contrasena.length() < 8) {
            txtContrasena.setError("La contraseña debe tener al menos 8 caracteres");
            return;
        }
        // Recordar mis datos, guardar en SharedPreferences
        if (chkRecordar.isChecked()) {
            sessionManager.saveRememberedCredentials(usuario.correo, txtContrasena.getText().toString());
        } else {
            sessionManager.clearRememberedCredentials();
        }

        // Intento de login en Room
        UsuarioEntity usuario = usuarioRepository.login(correo, contrasena);

        FirebaseUsuarioRepository remoteRepo = new FirebaseUsuarioRepository();

        remoteRepo.loginUsuario(correo, contrasena, (exito, user) -> {
            runOnUiThread(() -> {
                if (exito && user != null) {
                    // Guardar sesión
                    if (chkRecordar.isChecked()) {
                        sessionManager.saveUserSession(user.correo, user.password);
                    }

                    Toast.makeText(this, "Bienvenido " + user.nombre, Toast.LENGTH_SHORT).show();

                    // Sincronizar datos
                    usuarioRepository.sincronizarPendientes();

                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                } else {
                    Toast.makeText(this, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show();
                }
            });
        });

    }

    private void abrirRegistro() {
        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
        startActivity(intent);
    }

    private void recuperarContrasena() {
        Toast.makeText(this, "Funcionalidad de recuperación de contraseña aún no implementada", Toast.LENGTH_SHORT).show();
    }
}
