package com.example.data.local.queue

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PendingSubmissionEntity::class, ActivityOutboxEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class SkillFlexDatabase : RoomDatabase() {

    abstract fun pendingSubmissionDao(): PendingSubmissionDao
    abstract fun activityOutboxDao(): ActivityOutboxDao

    companion object {
        @Volatile
        private var instance: SkillFlexDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `activity_outbox` (
                        `id` TEXT NOT NULL,
                        `studentId` TEXT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `slot` INTEGER NOT NULL,
                        `sampledAtIso` TEXT NOT NULL,
                        `signal` TEXT NOT NULL,
                        `evidence` TEXT,
                        `windowEndMs` INTEGER NOT NULL,
                        `receiptGraceSeconds` INTEGER NOT NULL,
                        `createdAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_activity_outbox_studentId_sessionId_slot` " +
                        "ON `activity_outbox` (`studentId`, `sessionId`, `slot`)",
                )
            }
        }

        fun getInstance(context: Context): SkillFlexDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SkillFlexDatabase::class.java,
                    "skillflex_offline.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
