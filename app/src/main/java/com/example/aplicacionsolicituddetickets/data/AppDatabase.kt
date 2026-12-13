package com.example.aplicacionsolicituddetickets.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Documento::class, Ticket::class, OperacionPendiente::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun documentoDao(): DocumentoDao
    abstract fun ticketDao(): TicketDao
    abstract fun operacionDao(): OperacionDao

    companion object {
        @Volatile private var instancia: AppDatabase? = null

        fun obtener(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tickets.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build().also { instancia = it }
            }
    }
}
