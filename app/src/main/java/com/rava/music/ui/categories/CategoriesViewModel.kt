package com.rava.music.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.ui.graphics.Color
import com.rava.music.RavaApplication
import com.rava.music.data.repository.CategoryRepository
import com.rava.music.domain.model.Category
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CategoriesViewModel(private val repository: CategoryRepository) : ViewModel() {

    val categories: StateFlow<List<Category>> = repository.categories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    init {
        viewModelScope.launch { repository.ensureDefaults() }
    }

    fun add(name: String, color: Color, iconKey: String) {
        viewModelScope.launch { repository.addCategory(name, color, iconKey) }
    }

    fun update(category: Category) {
        viewModelScope.launch { repository.updateCategory(category) }
    }

    fun delete(category: Category) {
        viewModelScope.launch { repository.deleteCategory(category) }
    }
}

val CategoriesViewModelFactory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as RavaApplication
        CategoriesViewModel(app.container.categoryRepository)
    }
}
