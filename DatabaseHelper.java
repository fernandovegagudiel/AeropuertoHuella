package com.example.aero;

import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper gestiona la base de datos SQLite y crea tablas por nacionalidad.
 * Incluye validación de nombres de tabla, manejo de errores y métodos útiles.
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "usuarios.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TAG = "DatabaseHelper";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // No se crean tablas aquí, se crean dinámicamente por nacionalidad
    @Override
    public void onCreate(SQLiteDatabase db) { }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    /**
     * Sanitiza el nombre de la nacionalidad para usarlo como nombre de tabla.
     * Solo permite letras, números y guiones bajos.
     */
    private String sanitizeTableName(String nationality) {
        return "usuarios_" + nationality.trim().toLowerCase().replaceAll("[^a-z0-9_]", "_");
    }

    /**
     * Crea una tabla para la nacionalidad si no existe.
     * @param nationality Nacionalidad del usuario
     */
    public void createTableIfNotExists(String nationality) {
        String tableName = sanitizeTableName(nationality);
        String createTableSQL = "CREATE TABLE IF NOT EXISTS " + tableName +
                " (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT, edad INTEGER, nacionalidad TEXT, tiempo_huella INTEGER)";
        try {
            getWritableDatabase().execSQL(createTableSQL);
        } catch (SQLException e) {
            Log.e(TAG, "Error creando tabla: " + tableName, e);
        }
    }

    /**
     * Inserta un usuario en la tabla correspondiente.
     * @param name Nombre del usuario
     * @param age Edad
     * @param nationality Nacionalidad
     * @param fingerprintTime Tiempo de escaneo de huella (puede ser null)
     * @return true si la inserción fue exitosa, false si hubo error
     */
    public boolean insertUser(String name, int age, String nationality, Long fingerprintTime) {
        String tableName = sanitizeTableName(nationality);
        createTableIfNotExists(nationality);
        ContentValues values = new ContentValues();
        values.put("nombre", name);
        values.put("edad", age);
        values.put("nacionalidad", nationality);
        if (fingerprintTime != null) {
            values.put("tiempo_huella", fingerprintTime);
        } else {
            values.putNull("tiempo_huella");
        }
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            long result = db.insert(tableName, null, values);
            db.setTransactionSuccessful();
            return result != -1;
        } catch (SQLException e) {
            Log.e(TAG, "Error insertando usuario en " + tableName, e);
            return false;
        } finally {
            db.endTransaction();
        }
    }

    /**
     * Obtiene todos los usuarios de una nacionalidad.
     * @param nationality Nacionalidad
     * @return Lista de usuarios (cada uno como ContentValues)
     */
    public List<ContentValues> getUsersByNationality(String nationality) {
        List<ContentValues> users = new ArrayList<>();
        String tableName = sanitizeTableName(nationality);
        createTableIfNotExists(nationality);
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query(tableName, null, null, null, null, null, null);
            while (cursor.moveToNext()) {
                ContentValues user = new ContentValues();
                user.put("id", cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                user.put("nombre", cursor.getString(cursor.getColumnIndexOrThrow("nombre")));
                user.put("edad", cursor.getInt(cursor.getColumnIndexOrThrow("edad")));
                user.put("nacionalidad", cursor.getString(cursor.getColumnIndexOrThrow("nacionalidad")));
                user.put("tiempo_huella", cursor.isNull(cursor.getColumnIndexOrThrow("tiempo_huella")) ? null : cursor.getLong(cursor.getColumnIndexOrThrow("tiempo_huella")));
                users.add(user);
            }
        } catch (SQLException e) {
            Log.e(TAG, "Error consultando usuarios de " + tableName, e);
        } finally {
            if (cursor != null) cursor.close();
        }
        return users;
    }
}
