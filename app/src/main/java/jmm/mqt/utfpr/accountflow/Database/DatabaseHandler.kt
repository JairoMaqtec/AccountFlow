package jmm.mqt.utfpr.accountflow.Database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import jmm.mqt.utfpr.accountflow.Entity.Registration

class DatabaseHandler(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(bd: SQLiteDatabase?) {
        bd?.execSQL(
            "CREATE TABLE IF NOT EXISTS " +
                    "$TABLE_NAME( _id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "type TEXT, " +
                    "value REAL, " +
                    "description TEXT," +
                    "date DATE)"
        )
    }

    override fun onUpgrade(
        bd: SQLiteDatabase?,
        oldVersion: Int,
        newVersion: Int
    ) {
        bd?.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(bd)
    }

    /*
     MODEL: Persists a Registration object into the database.
     */
    fun record(registration: Registration): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("type", registration.type)
            put("value", registration.value)
            put("description", registration.description)
            put("date", registration.date)
        }
        return db.insert(TABLE_NAME, null, values)
    }


    fun list(): MutableList<Registration> {
        val db = this.writableDatabase
        val registers = db.query(
            TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            null
        )

        val saida: MutableList<Registration> = mutableListOf<Registration>()

        while (registers.moveToNext()) {

            val registration = Registration(
                id = registers.getInt(COLUMN_ID),
                type = registers.getString(COLUMN_TYPE),
                value = registers.getDouble(COLUMN_VALUE),
                description = registers.getString(COLUMN_DESCRIPTION),
                date = registers.getString(COLUMN_DATE)
            )

            saida.add(registration)
        }
        registers.close()
        return saida

    }


    // MODEL: Clears the Registration table.
    fun clearData() {
        val db = this.writableDatabase
        db.execSQL("DELETE FROM $TABLE_NAME")
        // Reset counter ID (AUTOINCREMENT)
        db.execSQL("DELETE FROM sqlite_sequence WHERE name='$TABLE_NAME'")
    }

    // Cursor helper function
    fun listCursor(): Cursor {
        val db = this.writableDatabase

        val registers = db.query(
            TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            null
        )

        return registers

    }

    // VERIFICAR !!
    fun getTotalValue(): Double {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT SUM(value) FROM $TABLE_NAME", null)
        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()
        return total
    }

    // Check database for records (Language change command)
    fun hasRecords(): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_NAME", null)
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count > 0
    }

    companion object {
        private const val DATABASE_NAME = "bank.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "Registration"

        // Column indices constants if needed for queries later
        const val COLUMN_ID = 0
        const val COLUMN_TYPE = 1
        const val COLUMN_VALUE = 2
        const val COLUMN_DESCRIPTION = 3
        const val COLUMN_DATE = 4
    }
}
