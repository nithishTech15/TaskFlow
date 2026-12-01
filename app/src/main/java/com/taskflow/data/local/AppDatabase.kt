package com.taskflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TaskEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        const val NAME = "task_flow_database"
    }
}

/**
 * v1 -> v2: adds priority, category, due date, timestamps and remote id.
 * Rebuilds the table (SQLite's recommended approach) so the final schema matches
 * exactly what Room expects, while preserving every existing task.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        val now = System.currentTimeMillis()
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `tasks_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `title` TEXT NOT NULL,
                `description` TEXT NOT NULL,
                `isCompleted` INTEGER NOT NULL,
                `priority` TEXT NOT NULL,
                `category` TEXT NOT NULL,
                `dueDate` INTEGER,
                `createdAt` INTEGER NOT NULL,
                `completedAt` INTEGER,
                `remoteId` INTEGER
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            INSERT INTO `tasks_new` (id, title, description, isCompleted, priority, category, dueDate, createdAt, completedAt, remoteId)
            SELECT id, title, description, isCompleted, 'MEDIUM', 'PERSONAL', NULL, $now,
                   CASE WHEN isCompleted = 1 THEN $now ELSE NULL END, NULL
            FROM `tasks`
            """.trimIndent()
        )
        db.execSQL("DROP TABLE `tasks`")
        db.execSQL("ALTER TABLE `tasks_new` RENAME TO `tasks`")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_tasks_remoteId` ON `tasks` (`remoteId`)")
    }
}
