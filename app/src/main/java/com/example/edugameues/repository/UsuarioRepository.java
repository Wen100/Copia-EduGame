package com.example.edugameues.repository;

import android.content.Context;

import com.example.edugameues.local.AppDatabase;
import com.example.edugameues.local.dao.UsuarioDao;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.remote.FirebaseUsuarioRepository;

import java.util.List;

public class UsuarioRepository {

    private final UsuarioDao usuarioDao;
    private final FirebaseUsuarioRepository remoteRepo;

    public UsuarioRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        usuarioDao = db.usuarioDao();
        remoteRepo = new FirebaseUsuarioRepository();
    }

    public long guardarLocal(UsuarioEntity usuario) {
        return usuarioDao.insert(usuario);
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
        return usuarioDao.obtenerPorCorreo(correo);
    }

    public void eliminar(UsuarioEntity usuario) {
        usuarioDao.eliminar(usuario);
    }

}
