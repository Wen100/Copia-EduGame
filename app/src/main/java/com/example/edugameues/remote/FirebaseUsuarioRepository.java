package com.example.edugameues.remote;

import com.example.edugameues.local.entities.UsuarioEntity;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.function.Consumer;

public class FirebaseUsuarioRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    public interface LoginCallback {
        void onResult(boolean success, UsuarioEntity usuario);
    }

    public interface SyncCallBack {
        void onResult(boolean success);
    }

    public void loginUsuario(String correo, String contrasena, LoginCallback callback) {
        db.collection("usuarios")
                .whereEqualTo("correo", correo)
                .whereEqualTo("password", contrasena)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        // Usuario encontrado
                        UsuarioEntity usuario = querySnapshot.getDocuments()
                                .get(0)
                                .toObject(UsuarioEntity.class);
                        usuario.userIdFirebase = querySnapshot.getDocuments().get(0).getId();
                        callback.onResult(true, usuario);
                    } else {
                        // No coincide correo/contraseña
                        callback.onResult(false, null);
                    }
                })
                .addOnFailureListener(e -> callback.onResult(false, null));
    }

    public void subirUsuario(UsuarioEntity usuario, SyncCallBack callBack) {
        db.collection("usuarios")
                .document(usuario.correo)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        // Ya existe un usuario con ese correo
                        callBack.onResult(false);
                    } else {
                        // No existe → crear nuevo
                        db.collection("usuarios")
                                .document(usuario.correo)
                                .set(usuario.toMap())
                                .addOnSuccessListener(aVoid -> callBack.onResult(true))
                                .addOnFailureListener(e -> callBack.onResult(false));
                    }
                })
                .addOnFailureListener(e -> callBack.onResult(false));
    }

    public void actualizarUsuario(UsuarioEntity usuario, Runnable onSuccess, Consumer<Exception> onError) {
        db.collection("usuarios")
                .document(usuario.correo)
                .set(usuario)
                .addOnSuccessListener(aVoid -> onSuccess.run())
                .addOnFailureListener(onError::accept);
    }

    public void eliminarUsuario(UsuarioEntity usuario, Runnable onSuccess, Consumer<Exception> onError) {
        db.collection("usuarios")
                .document(usuario.correo)
                .delete()
                .addOnSuccessListener(aVoid -> onSuccess.run())
                .addOnFailureListener(onError::accept);
    }
}
