package com.example.lab1.data.local.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.lab1.data.local.db.entity.SCENARIO_RULES_TABLE
import com.example.lab1.data.local.db.entity.SENSOR_RECORDS_TABLE

object Migrations {
    /**
     * Version 2 adds the offline queue (state, synced). The existing rows are marked as synced,
     * otherwise the whole old history would be sent to the cloud after the update.
     */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE $SENSOR_RECORDS_TABLE ADD COLUMN state TEXT NOT NULL DEFAULT 'CLOSED'")
            db.execSQL("ALTER TABLE $SENSOR_RECORDS_TABLE ADD COLUMN synced INTEGER NOT NULL DEFAULT 1")
        }
    }

    /** Version 3 adds the table of the user smart scenarios. */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `$SCENARIO_RULES_TABLE` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `condition` TEXT NOT NULL, " +
                    "`threshold` REAL NOT NULL, `aiClass` TEXT NOT NULL, `action` TEXT NOT NULL, " +
                    "`enabled` INTEGER NOT NULL)"
            )
        }
    }

    val ALL = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
}
