package com.example.avito2.presentation.ad_details

import com.example.avito2.domain.model.Ad

sealed interface AdDetailsUiState{
    data object Loading : AdDetailsUiState
    data object NotFound : AdDetailsUiState

    data class Success(val ad : Ad) : AdDetailsUiState

    data class Error(val message: String) : AdDetailsUiState
}