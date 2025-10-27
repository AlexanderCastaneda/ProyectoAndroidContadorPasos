package com.example.contadordepasos;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistorialPasos extends AppCompatActivity {
    private ListView listViewHistorial;
    private DbHelperPasos dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_pasos);

        listViewHistorial = findViewById(R.id.listViewHistorial);
        dbHelper = new DbHelperPasos(this);

        cargarHistorial();
    }

    private void cargarHistorial() {
        Cursor cursor = dbHelper.getAllSteps();
        ArrayList<String> historial = new ArrayList<>();

        while (cursor.moveToNext()) {
            String fecha = cursor.getString(1); // Columna de fecha
            int pasos = cursor.getInt(2); // Columna de pasos
            historial.add(fecha + " - " + pasos + " pasos");
        }
        cursor.close();

        // Adaptador para mostrar los datos en la lista
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historial);
        listViewHistorial.setAdapter(adapter);
    }
}