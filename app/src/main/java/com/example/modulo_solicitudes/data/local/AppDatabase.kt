package com.example.modulo_solicitudes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SolicitudEntity::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun solicitudDao(): SolicitudDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN evidenciaUri TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN motivoCierre TEXT")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN prioridad TEXT NOT NULL DEFAULT 'Media'")
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN tecnicoAsignado TEXT")
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN clienteNombre TEXT NOT NULL DEFAULT 'Cliente Demostración'")
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN historialCambios TEXT")
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN comentariosAvances TEXT")
                db.execSQL("ALTER TABLE solicitudes ADD COLUMN solicitudInfoAdicional TEXT")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "solicitudes_database"
                )
                .fallbackToDestructiveMigrationOnDowngrade()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
