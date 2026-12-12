package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "detection_strikes")
data class StrikeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val matchedKeyword: String,
    val timestamp: Long = System.currentTimeMillis(),
    val apologized: Boolean = false,
    val source: String = SOURCE_KEYBOARD,
) {
    companion object {
        const val SOURCE_KEYBOARD = "KEYBOARD"
        const val SOURCE_TEST = "TEST"
    }
}
