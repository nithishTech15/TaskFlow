package com.taskflow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [TaskEntity::class, UserEntity::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun userDao(): UserDao

    companion object {
        const val NAME = "task_flow_database"
    }
}

/**
 * v1 -> v2: adds priority, category, due date, timestamps and remote id.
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

/**
 * v2 -> v3: adds users table for storing user login details in SQLite database.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS `users` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `email` TEXT NOT NULL,
                `passwordHash` TEXT NOT NULL,
                `isLoggedIn` INTEGER NOT NULL,
                `hasCompletedOnboarding` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }
}
