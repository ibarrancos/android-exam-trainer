package net.tecnoquia.android.examtrainer.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Versión 2 → 3: añade `userId` al intento. Es nulo, así que los intentos que ya había quedan
 * como intentos de invitado y siguen visibles sin sesión.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `attempt` ADD COLUMN `userId` TEXT")
    }
}

/**
 * Versión 1 → 2: añade las tablas de intentos. No toca `app_setting`, así que los ajustes
 * guardados se conservan. El SQL es el que Room exporta en `schemas/.../2.json`.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `attempt` (`id` TEXT NOT NULL, `examId` INTEGER NOT NULL, " +
                "`title` TEXT NOT NULL, `finishedAt` INTEGER NOT NULL, " +
                "`totalQuestions` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, " +
                "`wrongCount` INTEGER NOT NULL, `score` REAL NOT NULL, " +
                "`totalSeconds` INTEGER NOT NULL, `averageResponseMillis` INTEGER NOT NULL, " +
                "`syncStatus` TEXT NOT NULL, PRIMARY KEY(`id`))",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `attempt_answer` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `attemptId` TEXT NOT NULL, " +
                "`questionId` INTEGER NOT NULL, `answerId` INTEGER NOT NULL, " +
                "`isCorrect` INTEGER NOT NULL, `responseMillis` INTEGER NOT NULL, " +
                "FOREIGN KEY(`attemptId`) REFERENCES `attempt`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_attempt_answer_attemptId` " +
                "ON `attempt_answer` (`attemptId`)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `attempt_answer_topic` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`attemptAnswerId` INTEGER NOT NULL, `topicId` INTEGER NOT NULL, " +
                "`topicText` TEXT NOT NULL, " +
                "FOREIGN KEY(`attemptAnswerId`) REFERENCES `attempt_answer`(`id`) " +
                "ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        db.execSQL(
            "CREATE INDEX IF NOT EXISTS `index_attempt_answer_topic_attemptAnswerId` " +
                "ON `attempt_answer_topic` (`attemptAnswerId`)",
        )
    }
}
