package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [KeywordEntity::class, StrikeEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class FreakyGuardDatabase : RoomDatabase() {
    abstract fun freakyGuardDao(): FreakyGuardDao

    companion object {
        val STARTER_KEYWORDS = listOf(
            "porn",
            "pornhub",
            "xvideos",
            "xnxx",
            "onlyfans",
            "nsfw",
            "hentai",
            "rule34",
            "xxx",
            "brazzers",
            "chaturbate",
            "redtube",
            "youporn",
            "nudes",
            "erotica",
        )

        fun create(context: Context): FreakyGuardDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                FreakyGuardDatabase::class.java,
                "freakyguard.db",
            ).build()
    }
}
