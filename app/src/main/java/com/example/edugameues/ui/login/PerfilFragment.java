package com.example.edugameues.ui.login;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.edugameues.R;
import com.example.edugameues.databinding.PantallaPerfilBinding;
import com.example.edugameues.local.entities.UsuarioEntity;
import com.example.edugameues.preferences.SessionManager;
import com.example.edugameues.repository.UsuarioRepository;

public class PerfilFragment extends Fragment {

    private PantallaPerfilBinding binding;
    private SessionManager sessionManager;
    private UsuarioRepository usuarioRepository;
    private UsuarioEntity usuarioActual;
    private TextView txtNombre;

    public PerfilFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public android.view.View onCreateView(@NonNull android.view.LayoutInflater inflater,
                                          @Nullable android.view.ViewGroup container,
                                          @Nullable Bundle savedInstanceState) {
        // Inflar layout usando ViewBinding
        binding = PantallaPerfilBinding.inflate(inflater, container, false);

        // Inicializar sesión y repositorio con context válido
        sessionManager = new SessionManager(requireContext());
        usuarioRepository = new UsuarioRepository(requireContext());

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull android.view.View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Cargar datos del usuario
        cargarDatosUsuario();

        // Listeners
        binding.btnNombre.setOnClickListener(v -> editarPerfil());
        binding.btnSincronizar.setOnClickListener(v -> sincronizarDatos());
        binding.btnEliminarCuenta.setOnClickListener(v -> confirmarEliminarCuenta());
    }

    private void cargarDatosUsuario() {
        String correo = sessionManager.getUserEmail();

        Log.d("PerfilFragment", "Correo obtenido de sesión: " + correo);

        if (correo == null) {
            Toast.makeText(getContext(), "No hay sesión activa", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finish();
            return;
        }

        usuarioActual = usuarioRepository.obtenerPorCorreo(correo);

        if (usuarioActual != null) {
            binding.btnNombre.setText(usuarioActual.nombre);
            // Aquí puedes asignar logros, progreso y puntaje si quieres mostrar datos reales
        } else {
            Toast.makeText(getContext(), "Error al cargar el usuario", Toast.LENGTH_SHORT).show();
        }
    }

    private void editarPerfil() {
        if (usuarioActual == null) return;

        final EditText input = new EditText(requireContext());
        input.setHint("Nuevo nombre");
        input.setText(usuarioActual.nombre);

        new AlertDialog.Builder(requireContext())
                .setTitle("Editar nombre")
                .setMessage("Ingrese su nuevo nombre:")
                .setView(input)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nuevoNombre = input.getText().toString().trim();

                    if (nuevoNombre.isEmpty()) {
                        Toast.makeText(getContext(), "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Actualización local
                    usuarioActual.nombre = nuevoNombre;
                    usuarioRepository.guardarLocal(usuarioActual);
                    binding.btnNombre.setText(nuevoNombre);

                    // Actualización remota
                    usuarioRepository.actualizarEnFirestore(usuarioActual,
                            () -> Toast.makeText(getContext(), "Nombre actualizado correctamente", Toast.LENGTH_SHORT).show(),
                            e -> Toast.makeText(getContext(), "Error al actualizar en Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void sincronizarDatos() {
        usuarioRepository.sincronizarPendientes();
        Toast.makeText(getContext(), "Sincronización completada", Toast.LENGTH_SHORT).show();
    }

    private void confirmarEliminarCuenta() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar cuenta")
                .setMessage("¿Seguro que deseas eliminar tu cuenta?")
                .setPositiveButton("Sí", (dialog, which) -> eliminarCuenta())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarCuenta() {
        if (usuarioActual != null) {

            // Eliminar localmente
            usuarioRepository.eliminar(usuarioActual);
            sessionManager.logout();

            // Eliminar en Firestore
            usuarioRepository.eliminarEnFirestore(usuarioActual,
                    () -> {
                        Toast.makeText(getContext(), "Cuenta eliminada correctamente", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(requireContext(), LoginActivity.class));
                        requireActivity().finish();
                    },
                    e -> Toast.makeText(getContext(), "Error al eliminar en Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show()
            );

        } else {
            Toast.makeText(getContext(), "No se encontró el usuario", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // Liberar binding para evitar fugas de memoria
    }
}
