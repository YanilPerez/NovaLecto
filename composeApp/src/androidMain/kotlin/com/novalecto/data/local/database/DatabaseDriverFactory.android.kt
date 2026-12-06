package com.novalecto.data.local.database

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.novalecto.data.local.db.NovaLectoDatabase

/**
 * Implementación Android persistente en archivo privado `novalecto.db`.
 * Habilita explícitamente las restricciones de clave foránea y el modo WAL para
 * conservar la integridad y persistencia al cerrar la aplicación.
 */
actual class DatabaseDriverFactory(
    private val context: Context,
) {
    actual fun createDriver(): SqlDriver = AndroidSqliteDriver(
        schema = NovaLectoDatabase.Schema,
        context = context,
        name = DATABASE_NAME,
        callback = object : AndroidSqliteDriver.Callback(NovaLectoDatabase.Schema) {
            override fun onConfigure(db: SupportSQLiteDatabase) {
                super.onConfigure(db)
                db.setForeignKeyConstraintsEnabled(true)
                db.enableWriteAheadLogging()
            }
        },
    )

    companion object {
        const val DATABASE_NAME = "novalecto.db"
    }
}
