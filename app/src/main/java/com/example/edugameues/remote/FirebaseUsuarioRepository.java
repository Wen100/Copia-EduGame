package com.example.edugameues.remote;

import com.example.edugameues.local.entities.UsuarioEntity;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseUsuarioRepository {

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface SyncCallBack {
        void onResult(boolean success);
    }

    public void subirUsuario(UsuarioEntity usuario, SyncCallBack callBack) {
        db.collection("usuarios")
                .add(usuario.toMap())
                .addOnSuccessListener(document -> {
                    usuario.userIdFirebase = document.getId();
                    callBack.onResult(true);
                })
                .addOnFailureListener(e -> callBack.onResult(false));
    }
}
