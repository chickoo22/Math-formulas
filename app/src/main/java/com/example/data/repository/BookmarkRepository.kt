package com.example.data.repository

import com.example.data.local.BookmarkDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BookmarkRepository(private val bookmarkDao: BookmarkDao) {

    private val allFormulas = MathDataProvider.FORMULAS

    val formulasWithBookmarks: Flow<List<FormulaWithBookmark>> =
        bookmarkDao.getAllBookmarkedIds().map { bookmarkedIds ->
            val set = bookmarkedIds.toSet()
            allFormulas.map { formula ->
                FormulaWithBookmark(
                    formula = formula,
                    isBookmarked = set.contains(formula.id)
                )
            }
        }

    suspend fun toggleBookmark(formulaId: String) {
        bookmarkDao.toggleBookmark(formulaId)
    }
}
