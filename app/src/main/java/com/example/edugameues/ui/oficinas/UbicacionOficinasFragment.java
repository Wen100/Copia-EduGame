package com.example.edugameues.ui.oficinas;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.edugameues.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class UbicacionOficinasFragment extends Fragment implements OnMapReadyCallback {
    private GoogleMap mMap;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_ubicacion_oficinas, container, false);

        // Buscar el fragmento del mapa dentro del layout
        SupportMapFragment mapFragment = (SupportMapFragment)
                getChildFragmentManager().findFragmentById(R.id.map_fragment);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
        // Botones de modo de mapa
        Button btnNormal = root.findViewById(R.id.btn_normal);
        Button btnSatelite = root.findViewById(R.id.btn_satelite);
        Button btnHibrido = root.findViewById(R.id.btn_hibrido);
        Button btnTerreno = root.findViewById(R.id.btn_terreno);

        // Configurar acciones
        View.OnClickListener listener = view -> {
            if (mMap == null) return;

            int id = view.getId();
            if (id == R.id.btn_normal) {
                mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            } else if (id == R.id.btn_satelite) {
                mMap.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
            } else if (id == R.id.btn_hibrido) {
                mMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
            } else if (id == R.id.btn_terreno) {
                mMap.setMapType(GoogleMap.MAP_TYPE_TERRAIN);
            }
        };

        btnNormal.setOnClickListener(listener);
        btnSatelite.setOnClickListener(listener);
        btnHibrido.setOnClickListener(listener);
        btnTerreno.setOnClickListener(listener);

        return root;
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Coordenadas de UES, San Salvador
        LatLng ues = new LatLng(13.71622, -89.20323);

        mMap.addMarker(new MarkerOptions()
                .position(ues)
                .title("Universidad de El Salvador - San Salvador"));

        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ues, 15));

        // Habilitar controles del mapa
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);
        mMap.getUiSettings().setMapToolbarEnabled(true);
        mMap.getUiSettings().setAllGesturesEnabled(true);


    }
}

