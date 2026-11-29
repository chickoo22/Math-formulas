package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CalcHistoryEntity
import com.example.data.local.ExamNoteEntity
import com.example.data.repository.BookmarkRepository
import com.example.data.repository.CalcHistoryRepository
import com.example.data.repository.FormulaWithBookmark
import com.example.data.repository.NotesRepository
import com.example.ui.theme.ThemeMode
import com.example.util.NetworkConnectivityObserver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MathViewModel(application: Application) : AndroidViewModel(application) {

    private val bookmarkRepo: BookmarkRepository
    private val notesRepo: NotesRepository
    private val calcHistoryRepo: CalcHistoryRepository
    private val networkObserver = NetworkConnectivityObserver(application)
    private val prefs = application.getSharedPreferences("mathverse_prefs", Context.MODE_PRIVATE)

    val isOnline: StateFlow<Boolean> = networkObserver.isConnected.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = networkObserver.checkCurrentConnectivity()
    )

    val formulas: StateFlow<List<FormulaWithBookmark>>
    val notes: StateFlow<List<ExamNoteEntity>>
    val calcHistory: StateFlow<List<CalcHistoryEntity>>

    private val _themeMode = MutableStateFlow(
        ThemeMode.entries.getOrElse(prefs.getInt("theme_mode", ThemeMode.SYSTEM.ordinal)) { ThemeMode.SYSTEM }
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putInt("theme_mode", mode.ordinal).apply()
    }

    init {
        val database = AppDatabase.getDatabase(application)
        bookmarkRepo = BookmarkRepository(database.bookmarkDao())
        notesRepo = NotesRepository(database.examNoteDao())
        calcHistoryRepo = CalcHistoryRepository(database.calcHistoryDao())

        formulas = bookmarkRepo.formulasWithBookmarks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        notes = notesRepo.allNotes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        calcHistory = calcHistoryRepo.history.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch {
            notesRepo.seedInitialNotesIfEmpty()
        }
    }

    fun toggleBookmark(formulaId: String) {
        viewModelScope.launch {
            bookmarkRepo.toggleBookmark(formulaId)
        }
    }

    fun addNote(note: ExamNoteEntity) {
        viewModelScope.launch {
            notesRepo.addNote(note)
        }
    }

    fun updateNote(note: ExamNoteEntity) {
        viewModelScope.launch {
            notesRepo.updateNote(note)
        }
    }

    fun togglePinNote(id: Long) {
        viewModelScope.launch {
            notesRepo.togglePinNote(id)
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            notesRepo.deleteNote(id)
        }
    }

    fun saveCalcHistory(expression: String, result: String) {
        viewModelScope.launch {
            calcHistoryRepo.addEntry(expression, result)
        }
    }

    fun clearCalcHistory() {
        viewModelScope.launch {
            calcHistoryRepo.clearAll()
        }
    }
}
