package com.wlsjr.picsivo.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE compression_records ADD COLUMN inputFileName TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE compression_records ADD COLUMN processingTime INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE compression_records ADD COLUMN taskType TEXT NOT NULL DEFAULT 'COMPRESS'")
    }
}

@Database(
    entities = [CompressionRecord::class],
    version = 4,
    exportSchema = false
)
abstract class PicsivoDatabase : RoomDatabase() {
    abstract fun compressionRecordDao(): CompressionRecordDao

    companion object {
        const val DATABASE_NAME = "picsivo.db"
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PicsivoDatabase {
        return Room.databaseBuilder(
            context,
            PicsivoDatabase::class.java,
            PicsivoDatabase.DATABASE_NAME
        )
            .addMigrations(MIGRATION_1_2, MIGRATION_3_4)
            .build()
    }

    @Provides
    fun provideCompressionRecordDao(database: PicsivoDatabase): CompressionRecordDao {
        return database.compressionRecordDao()
    }
}
