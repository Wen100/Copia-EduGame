package com.example.edugameues.local.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.HashMap;
import java.util.Map;

@Entity(tableName = "usuarios")
public class UsuarioEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String userIdFirebase;
    public String nombre;
    public String correo;
    public String password;
    public boolean sincronizado;

    public UsuarioEntity() {
    }

    public UsuarioEntity(String nombre, String correo, String password) {
        this.nombre = nombre;
        this.correo = correo;
        this.password = password;
        this.sincronizado = false;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> result = new HashMap<>();
        result.put("nombre", nombre);
        result.put("correo", correo);
        result.put("password", password);
        result.put("sincronizado", sincronizado);
        return result;
    }

    public static UsuarioEntity fromMap(Map<String, Object> map) {
        String nombre = (String) map.get("nombre");
        String correo = (String) map.get("correo");
        String password = (String) map.get("password");
        return new UsuarioEntity(nombre, correo, password);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", correo='" + correo + '\'' +
                ", password='" + password + '\'' +
                '}';
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
