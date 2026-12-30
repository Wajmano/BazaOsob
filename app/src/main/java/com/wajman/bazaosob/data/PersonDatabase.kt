package com.wajman.bazaosob.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.wajman.bazaosob.domain.Person
import java.time.LocalDate

/** Lokalna baza SQLite. Daty trzymamy jako tekst ISO (RRRR-MM-DD). */
class PersonDatabase(context: Context) :
    SQLiteOpenHelper(context, "osoby.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE person (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                first_name TEXT NOT NULL,
                last_name TEXT NOT NULL,
                birth_date TEXT NOT NULL,
                phone TEXT NOT NULL,
                email TEXT NOT NULL,
                address TEXT NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Na razie jest tylko wersja 1. Kolejne zmiany schematu trafią tutaj jako ALTER TABLE.
    }

    fun getAll(): List<Person> =
        readableDatabase.query("person", null, null, null, null, null, null).use { cursor ->
            val id = cursor.getColumnIndexOrThrow("id")
            val firstName = cursor.getColumnIndexOrThrow("first_name")
            val lastName = cursor.getColumnIndexOrThrow("last_name")
            val birthDate = cursor.getColumnIndexOrThrow("birth_date")
            val phone = cursor.getColumnIndexOrThrow("phone")
            val email = cursor.getColumnIndexOrThrow("email")
            val address = cursor.getColumnIndexOrThrow("address")
            buildList {
                while (cursor.moveToNext()) {
                    add(
                        Person(
                            id = cursor.getLong(id),
                            firstName = cursor.getString(firstName),
                            lastName = cursor.getString(lastName),
                            birthDate = LocalDate.parse(cursor.getString(birthDate)),
                            phone = cursor.getString(phone),
                            email = cursor.getString(email),
                            address = cursor.getString(address),
                        ),
                    )
                }
            }
        }

    fun insert(person: Person): Long {
        val values = ContentValues().apply {
            put("first_name", person.firstName)
            put("last_name", person.lastName)
            put("birth_date", person.birthDate.toString())
            put("phone", person.phone)
            put("email", person.email)
            put("address", person.address)
        }
        return writableDatabase.insertOrThrow("person", null, values)
    }

    fun delete(id: Long): Boolean =
        writableDatabase.delete("person", "id = ?", arrayOf(id.toString())) > 0
}
