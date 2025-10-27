package com.example.edugameues.repository;

import android.content.Context;
import android.util.Log;

import com.example.edugameues.local.AppDatabase;
import com.example.edugameues.local.dao.UsuarioDao;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.remote.FirebaseUsuarioRepository;

import java.util.List;
import java.util.function.Consumer;

public class UsuarioRepository {

    private final UsuarioDao usuarioDao;
    private final FirebaseUsuarioRepository remoteRepo;

    public UsuarioRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        usuarioDao = db.usuarioDao();
        remoteRepo = new FirebaseUsuarioRepository();
    }

    public long guardarLocal(UsuarioEntity usuario) {
        if (usuarioDao.obtenerPorCorreo(usuario.correo) != null) {
            usuarioDao.update(usuario); // Actualiza el registro existente
            return 1; // Devuelve 1 para indicar éxito
        } else {
            return usuarioDao.insert(usuario); // Inserta si no existe
        }
    }


    public UsuarioEntity login(String correo, String password) {
        UsuarioEntity user = usuarioDao.findByCorreo(correo);

        if (user != null && user.password.equals(password)) {
            return user;
        }

        return null;
    }

    public void sincronizarPendientes() {
        List<UsuarioEntity> pendientes = usuarioDao.getNoSincronizados();

        for (UsuarioEntity usuario : pendientes) {
            remoteRepo.subirUsuario(usuario, exito -> {
                if (exito) {
                    usuario.sincronizado = true;
                    usuarioDao.update(usuario);
                }
            });
        }
    }



    public UsuarioEntity obtenerPorCorreo(String correo) {
        UsuarioEntity usuario = usuarioDao.obtenerPorCorreo(correo);
        Log.d("UsuarioRepository", "Buscando usuario con correo: " + correo + " -> " + usuario);
        return usuario;
    }


    public void eliminar(UsuarioEntity usuario) {
        usuarioDao.eliminar(usuario);
    }

    public void actualizarEnFirestore(UsuarioEntity usuario, Runnable onSuccess, Consumer<Exception> onError) {
        remoteRepo.actualizarUsuario(usuario, onSuccess, onError);
    }

    public void eliminarEnFirestore(UsuarioEntity usuario, Runnable onSuccess, Consumer<Exception> onError) {
        remoteRepo.eliminarUsuario(usuario, onSuccess, onError);
    }
}
