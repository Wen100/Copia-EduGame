package com.example.edugameues.ui.login;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.edugameues.R;
import com.example.edugameues.preferences.SessionManager;
public class CerrarSesionActivity extends AppCompatActivity {

    private Button btnCerrarSesion, btnCancelar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cierre_sesion);

        // Inicialización del SessionManager
        sessionManager = new SessionManager(this);

        // Referencias a los botones
        btnCerrarSesion = findViewById(R.id.btnCierreSesion);
        btnCancelar = findViewById(R.id.btnCancelarCierre);

        // Botón "Cerrar Sesión"
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        // Botón "Cancelar"
        btnCancelar.setOnClickListener(v -> cancelar());
    }

    private void cerrarSesion() {
        // Limpiar sesión local
        sessionManager.logout();

        // Redirigir al Login y limpiar pila de actividades
        Intent intent = new Intent(CerrarSesionActivity.this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void cancelar() {
        // Simplemente cerrar esta pantalla
        finish();
    }
}

