package com.novalecto.data.local.database

import app.cash.sqldelight.db.SqlDriver

/**
 * Fábrica multiplataforma encargada de proveer el [SqlDriver] persistente de SQLite.
 * En Android utiliza AndroidSqliteDriver y en iOS utilizará NativeSqliteDriver.
 */
expect class DatabaseDriverFactory {
    fun createDriver(): SqlDriver
}
