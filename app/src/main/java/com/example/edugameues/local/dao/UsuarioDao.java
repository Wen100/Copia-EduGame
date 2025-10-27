package com.example.edugameues.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.edugameues.local.entities.UsuarioEntity;

import java.util.List;

@Dao
public interface UsuarioDao {

    @Insert
    long insert(UsuarioEntity usuario);

    @Update
    void update(UsuarioEntity usuario);

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    UsuarioEntity findByCorreo(String correo);

    @Query("SELECT * FROM usuarios WHERE sincronizado = 0")
    List<UsuarioEntity> getNoSincronizados();

    @Query("DELETE FROM usuarios")
    void deleteAll();

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    UsuarioEntity obtenerPorCorreo(String correo);

    @Delete
    void eliminar(UsuarioEntity usuario);
}
