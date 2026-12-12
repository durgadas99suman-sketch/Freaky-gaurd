package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FreakyGuardDao {
    @Query("SELECT * FROM flagged_keywords ORDER BY isStarter ASC, term ASC")
    fun observeKeywords(): Flow<List<KeywordEntity>>

    @Query("SELECT COUNT(*) FROM flagged_keywords")
    suspend fun getKeywordCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertKeyword(keyword: KeywordEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertKeywords(keywords: List<KeywordEntity>)

    @Query("UPDATE flagged_keywords SET isEnabled = :enabled WHERE id = :id")
    suspend fun setKeywordEnabled(id: Long, enabled: Boolean)

    @Query("DELETE FROM flagged_keywords WHERE id = :id")
    suspend fun deleteKeywordById(id: Long)

    @Query("SELECT * FROM detection_strikes ORDER BY timestamp DESC")
    fun observeStrikes(): Flow<List<StrikeEntity>>

    @Query("SELECT COUNT(*) FROM detection_strikes")
    fun observeStrikeCount(): Flow<Int>

    @Insert
    suspend fun insertStrike(strike: StrikeEntity): Long

    @Query("UPDATE detection_strikes SET apologized = 1 WHERE id = :strikeId")
    suspend fun markStrikeApologized(strikeId: Long)

    @Query("DELETE FROM detection_strikes")
    suspend fun clearAllStrikes()
}
