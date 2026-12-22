package com.saj.visittracker

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class TrackPoint(val time: Long, val lat: Double, val lon: Double, val accuracy: Float)

class VisitDb(ctx: Context) : SQLiteOpenHelper(ctx, "saj_visits.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE points(id INTEGER PRIMARY KEY AUTOINCREMENT, time INTEGER NOT NULL, lat REAL NOT NULL, lon REAL NOT NULL, accuracy REAL NOT NULL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {}
    fun add(p: TrackPoint) {
        val v = ContentValues().apply {
            put("time", p.time); put("lat", p.lat); put("lon", p.lon); put("accuracy", p.accuracy)
        }
        writableDatabase.insert("points", null, v)
    }
    fun all(): List<TrackPoint> {
        val out = mutableListOf<TrackPoint>()
        readableDatabase.rawQuery("SELECT time,lat,lon,accuracy FROM points ORDER BY time", null).use { c ->
            while (c.moveToNext()) out.add(TrackPoint(c.getLong(0), c.getDouble(1), c.getDouble(2), c.getFloat(3)))
        }
        return out
    }
}
