package com.example.contadordepasos;

import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager administradorSensor;
    private Sensor sensorPasos;
    private TextView tvPasoContador;
    private int pasos = 0;
    private boolean sensorDisponible = false;
    private DbHelperPasos dbHelper;
    private String fechaActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvPasoContador = findViewById(R.id.tvPasoContador);
        administradorSensor = (SensorManager) getSystemService(SENSOR_SERVICE);
        dbHelper = new DbHelperPasos(this);
        fechaActual = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        SharedPreferences prefs = getSharedPreferences("ContadorPasosPrefs", MODE_PRIVATE);
        int pasosGuardados = prefs.getInt("pasosActuales", 0);
        tvPasoContador.setText(String.valueOf(pasosGuardados));

        Button btnHistorialPasos = findViewById(R.id.btnHistorialPasos);
        btnHistorialPasos.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistorialPasos.class);
            startActivity(intent);
        });

        revisarReiniciarPasos();

        if (administradorSensor != null) {
            // Intentar obtener un sensor de pasos
            sensorPasos = administradorSensor.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);
            if (sensorPasos != null) {
                sensorDisponible = true;
                administradorSensor.registerListener(this, sensorPasos, SensorManager.SENSOR_DELAY_UI);
            } else {
                tvPasoContador.setText("Sensor no disponible");
            }
        }
    }
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_DETECTOR) { // Verifica que el sensor es de pasos
            SharedPreferences prefs = getSharedPreferences("ContadorPasosPrefs", MODE_PRIVATE);
            int pasosGuardados = prefs.getInt("pasosActuales", 0); // Obtener los pasos guardados
            int nuevoContadorPasos = pasosGuardados + 1; // Sumar el nuevo paso detectado

            tvPasoContador.setText(String.valueOf(nuevoContadorPasos));

            // Guardar el nuevo total de pasos
            SharedPreferences.Editor editor = prefs.edit();
            editor.putInt("pasosActuales", nuevoContadorPasos);
            editor.apply();
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorDisponible) {
            administradorSensor.unregisterListener(this);
        }

        SharedPreferences prefs = getSharedPreferences("ContadorPasosPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("pasosActuales", Integer.parseInt(tvPasoContador.getText().toString()));
        editor.apply();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorDisponible) {
            administradorSensor.registerListener(this, sensorPasos, SensorManager.SENSOR_DELAY_UI);
        }

    }
    private void revisarReiniciarPasos() {
        SharedPreferences prefs = getSharedPreferences("FechaPasosPrefs", MODE_PRIVATE);
        String ultimaFechaGurdada = prefs.getString("ultimaFecha", "");

        if (!ultimaFechaGurdada.equals(fechaActual)) {
            // Guardar los pasos del día anterior
            int pasosAyer = Integer.parseInt(tvPasoContador.getText().toString());
            dbHelper.insertOrUpdateSteps(ultimaFechaGurdada, pasosAyer);

            // Reiniciar contador
            tvPasoContador.setText("0");

            // Guardar la nueva fecha
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("ultimaFecha", fechaActual);
            editor.apply();
        }
    }
}