package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT formulaId FROM bookmarked_formulas")
    fun getAllBookmarkedIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarked_formulas WHERE formulaId = :formulaId")
    suspend fun deleteBookmark(formulaId: String): Int

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarked_formulas WHERE formulaId = :formulaId)")
    suspend fun isBookmarked(formulaId: String): Boolean

    @Transaction
    suspend fun toggleBookmark(formulaId: String) {
        val deleted = deleteBookmark(formulaId)
        if (deleted == 0) {
            insertBookmark(BookmarkEntity(formulaId))
        }
    }
}
