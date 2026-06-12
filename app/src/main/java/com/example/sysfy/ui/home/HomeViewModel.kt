package com.example.sysfy.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sysfy.data.model.Quiz
import com.example.sysfy.data.repository.QuizRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: QuizRepository) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _currentLimit = MutableStateFlow(15)
    val currentLimit: StateFlow<Int> = _currentLimit.asStateFlow()

    private val _hasReachedEnd = MutableStateFlow(false)
    val hasReachedEnd: StateFlow<Boolean> = _hasReachedEnd.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _onlyShowUnattempted = MutableStateFlow(false)
    val onlyShowUnattempted: StateFlow<Boolean> = _onlyShowUnattempted.asStateFlow()

    // Page increment amount
    private val pageSize = 10
    // Total mock quizzes available in repository
    private val maxQuizzesCount = 50

    /**
     * Exposes the reactive quiz list flow. Whenever [currentLimit], [searchQuery],
     * or [onlyShowUnattempted] changes, this switches to request the new page slice
     * from the repository.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val quizzes: StateFlow<List<Quiz>> = combine(
        _currentLimit,
        _searchQuery,
        _onlyShowUnattempted
    ) { limit, query, unattempted ->
        Triple(limit, query, unattempted)
    }
        .onEach { _isLoading.value = true }
        .flatMapLatest { (limit, query, unattempted) ->
            repository.getQuizzesPage(query, unattempted, limit)
        }
        .onEach { list ->
            _isLoading.value = false
            // If the returned list size is less than the current limit,
            // we've exhausted all matching items for this query.
            _hasReachedEnd.value = list.size < _currentLimit.value
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /**
     * Updates the search query, resets the paging limit to the first page,
     * and clears the end of list flag.
     */
    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
        _currentLimit.value = 15
        _hasReachedEnd.value = false
    }

    /**
     * Toggles the filter to only show unattempted quizzes, resets the paging limit,
     * and clears the end of list flag.
     */
    fun toggleOnlyShowUnattempted() {
        _onlyShowUnattempted.value = !_onlyShowUnattempted.value
        _currentLimit.value = 15
        _hasReachedEnd.value = false
    }

    /**
     * Triggers pagination. Increments the current query limit if not currently
     * loading and if we haven't reached the maximum quiz boundary.
     */
    fun loadMore() {
        if (_isLoading.value || _hasReachedEnd.value) return

        viewModelScope.launch {
            val nextLimit = (_currentLimit.value + pageSize).coerceAtMost(maxQuizzesCount)
            _currentLimit.value = nextLimit
        }
    }

    /**
     * Deletes a quiz from the database by its ID.
     */
    fun deleteQuiz(quizId: Long) {
        viewModelScope.launch {
            repository.deleteQuiz(quizId)
        }
    }
}
