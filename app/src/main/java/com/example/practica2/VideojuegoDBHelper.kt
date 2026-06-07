package com.example.practica2

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Videojuego(
    val nombre: String,
    val genero: String,
    val anio: Int,
    val desarrollador: String,
    val calificacion: Double,
    val icono: String,
    val portada: String,
    val id: Int = 0
)

class VideojuegoDBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "videojuegos.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_VIDEOJUEGOS = "videojuegos"

        private const val KEY_ID = "id"
        private const val KEY_NOMBRE = "nombre"
        private const val KEY_GENERO = "genero"
        private const val KEY_ANIO = "anio"
        private const val KEY_DESARROLLADOR = "desarrollador"
        private const val KEY_CALIFICACION = "calificacion"
        private const val KEY_ICONO = "icono"
        private const val KEY_PORTADA = "portada"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = ("CREATE TABLE " + TABLE_VIDEOJUEGOS + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NOMBRE + " TEXT,"
                + KEY_GENERO + " TEXT,"
                + KEY_ANIO + " INTEGER,"
                + KEY_DESARROLLADOR + " TEXT,"
                + KEY_CALIFICACION + " REAL,"
                + KEY_ICONO + " TEXT,"
                + KEY_PORTADA + " TEXT" + ")")
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_VIDEOJUEGOS")
        onCreate(db)
    }

    fun insertarVideojuego(videojuego: Videojuego): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NOMBRE, videojuego.nombre)
            put(KEY_GENERO, videojuego.genero)
            put(KEY_ANIO, videojuego.anio)
            put(KEY_DESARROLLADOR, videojuego.desarrollador)
            put(KEY_CALIFICACION, videojuego.calificacion)
            put(KEY_ICONO, videojuego.icono)
            put(KEY_PORTADA, videojuego.portada)
        }
        val id = db.insert(TABLE_VIDEOJUEGOS, null, values)
        db.close()
        return id
    }

    fun obtenerTodosLosVideojuegos(): List<Videojuego> {
        val lista = mutableListOf<Videojuego>()
        val selectQuery = "SELECT * FROM $TABLE_VIDEOJUEGOS"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, null)

        if (cursor.moveToFirst()) {
            do {
                val videojuego = Videojuego(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)),
                    nombre = cursor.getString(cursor.getColumnIndexOrThrow(KEY_NOMBRE)),
                    genero = cursor.getString(cursor.getColumnIndexOrThrow(KEY_GENERO)),
                    anio = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ANIO)),
                    desarrollador = cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESARROLLADOR)),
                    calificacion = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_CALIFICACION)),
                    icono = cursor.getString(cursor.getColumnIndexOrThrow(KEY_ICONO)),
                    portada = cursor.getString(cursor.getColumnIndexOrThrow(KEY_PORTADA))
                )
                lista.add(videojuego)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return lista
    }

    fun actualizarVideojuego(videojuego: Videojuego): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_NOMBRE, videojuego.nombre)
            put(KEY_GENERO, videojuego.genero)
            put(KEY_ANIO, videojuego.anio)
            put(KEY_DESARROLLADOR, videojuego.desarrollador)
            put(KEY_CALIFICACION, videojuego.calificacion)
            put(KEY_ICONO, videojuego.icono)
            put(KEY_PORTADA, videojuego.portada)
        }
        val result = db.update(TABLE_VIDEOJUEGOS, values, "$KEY_ID = ?", arrayOf(videojuego.id.toString()))
        db.close()
        return result
    }

    fun eliminarVideojuego(id: Int): Int {
        val db = this.writableDatabase
        val result = db.delete(TABLE_VIDEOJUEGOS, "$KEY_ID = ?", arrayOf(id.toString()))
        db.close()
        return result
    }
}
