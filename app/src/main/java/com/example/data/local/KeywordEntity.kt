package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "flagged_keywords",
    indices = [Index(value = ["term"], unique = true)],
)
data class KeywordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val term: String,
    val isEnabled: Boolean = true,
    val isStarter: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)
