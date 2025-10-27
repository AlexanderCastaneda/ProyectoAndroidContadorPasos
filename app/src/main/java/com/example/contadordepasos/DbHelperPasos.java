package com.example.contadordepasos;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelperPasos extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "rachaPasos.db";
    private static final int DATABASE_VERSION = 1;

    private static final String NOMBRE_TABLA = "pasos";
    private static final String COLUMNA_ID = "id";
    private static final String COLUMNA_FECHA = "fecha";
    private static final String COLUMNA_PASOS = "pasos";

    public DbHelperPasos(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTableQuery = "CREATE TABLE " + NOMBRE_TABLA + " ("
                + COLUMNA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMNA_FECHA + " TEXT UNIQUE, "
                + COLUMNA_PASOS + " INTEGER)";
        db.execSQL(createTableQuery);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + NOMBRE_TABLA);
        onCreate(db);
    }

    // metodo par insertar o actualizar los paso diariso
    public void insertOrUpdateSteps(String date, int steps) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMNA_FECHA, date);
        values.put(COLUMNA_PASOS, steps);

        // Verifica si ya existe una entrada para la fecha
        Cursor cursor = db.rawQuery("SELECT * FROM " + NOMBRE_TABLA + " WHERE " + COLUMNA_FECHA + "=?", new String[]{date});
        if (cursor.getCount() > 0) {
            db.update(NOMBRE_TABLA, values, COLUMNA_FECHA + "=?", new String[]{date});
        } else {
            db.insert(NOMBRE_TABLA, null, values);
        }
        cursor.close();
        db.close();
    }

    // Metodo para obtener lospasos de una fecha espesifica
    public int getStepsByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COLUMNA_PASOS + " FROM " + NOMBRE_TABLA + " WHERE " + COLUMNA_FECHA + "=?", new String[]{date});
        int steps = 0;
        if (cursor.moveToFirst()) {
            steps = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return steps;
    }

    // metodo para obtener todos los registros de los paoss
    public Cursor getAllSteps() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + NOMBRE_TABLA + " ORDER BY " + COLUMNA_FECHA + " DESC", null);
    }
}