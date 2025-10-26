package com.example.edugameues;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ProgressBar;


import androidx.appcompat.app.AppCompatActivity;

import com.example.edugameues.preferences.SessionManager;
import com.example.edugameues.ui.login.LoginActivity;

public class splashScreen extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //Se manda a llamar a splash screen para iniciar la app
        setContentView(R.layout.activity_splash_screen);

        sessionManager = new SessionManager(this);

        //Activacion de la barra de carga para la animacion
        ProgressBar progressBar = findViewById(R.id.pgbBarraCarga);
        progressBar.setIndeterminate(false);
        //Determinacion para el maximo de progreso de la barra
        progressBar.setMax(100);
        progressBar.setProgress(0);
        //Uso de Handler para controlar la splash screen
        Handler handler = new Handler();
        handler.postDelayed(new Runnable() {
            //Variables para controlar progreso de la barra
            int progress = 0;
            //Control del avance de la barra para que se cierra con la splash screen
            @Override
            public void run() {
                progress += 5;
                progressBar.setProgress(progress);
                //Control de la velocidad de la animacion
                if (progress < 100) {
                    handler.postDelayed(this, 150);
                } else {
                    if (sessionManager.isLoggedIn()) {
                        //Llamado a MainActivity
                        Intent intent = new Intent(splashScreen.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        //Llamado a LoginActivity
                        Intent intent = new Intent(splashScreen.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    }
                }
            }
        }, 150);
    }

}


