package com.filkom.skillswap.ui.skill_discovery

import androidx.lifecycle.ViewModel
import com.filkom.skillswap.data.model.SkillCategory
import com.filkom.skillswap.data.model.SkillOffer
import com.filkom.skillswap.data.repository.dummyCategories
import com.filkom.skillswap.data.repository.dummyOffers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DiscoveryUiState(
    val isLoading: Boolean = false,
    val categories: List<SkillCategory> = emptyList(),
    val offers: List<SkillOffer> = emptyList(),
    val selectedOffer: SkillOffer? = null,
    val keyword: String = "",
    val selectedCategoryId: String? = null,
    val error: String? = null
)

class SkillDiscoveryViewModel : ViewModel() {

    private val _state = MutableStateFlow(DiscoveryUiState())
    val state: StateFlow<DiscoveryUiState> = _state.asStateFlow()

    init {
        loadCategories()
        search()
    }

    fun loadCategories() {
        _state.update { it.copy(categories = dummyCategories) }
    }

    fun onKeywordChange(keyword: String) {
        _state.update { it.copy(keyword = keyword) }
        search()
    }

    fun onCategorySelected(categoryId: String?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
        search()
    }

    fun search() {
        val s = _state.value
        val result = dummyOffers.filter { offer ->
            val matchKeyword = s.keyword.isBlank() ||
                    offer.title.contains(s.keyword, ignoreCase = true)
            val matchCategory = s.selectedCategoryId == null ||
                    offer.categoryId == s.selectedCategoryId
            matchKeyword && matchCategory
        }
        _state.update { it.copy(offers = result) }
    }

    fun selectOffer(offerId: String) {
        _state.update { it.copy(selectedOffer = dummyOffers.find { o -> o.id == offerId }) }
    }
}