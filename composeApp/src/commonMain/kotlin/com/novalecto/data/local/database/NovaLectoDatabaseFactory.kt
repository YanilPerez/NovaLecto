package com.novalecto.data.local.database

import app.cash.sqldelight.db.SqlDriver
import com.novalecto.data.local.db.NovaLectoDatabase

/**
 * Crea la instancia tipada de [NovaLectoDatabase] a partir del driver de plataforma o de prueba.
 */
object NovaLectoDatabaseFactory {
    fun create(driver: SqlDriver): NovaLectoDatabase = NovaLectoDatabase(driver)
}
