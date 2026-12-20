package com.example.avito2.presentation.ad_details

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.avito2.domain.repository.AdsRepository
import com.example.avito2.navigation.AdDetailsRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class AdDetailsViewModel(
    private val repository: AdsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel(){
    private val adId = savedStateHandle.toRoute<AdDetailsRoute>().adId

    private val _uiState = MutableStateFlow<AdDetailsUiState>(
        AdDetailsUiState.Loading
    )

    private var loadJob: Job? = null

    val uiState = _uiState.asStateFlow()

    init {
        loadAd()
    }

    private fun loadAd(){
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            try{
                _uiState.value = AdDetailsUiState.Loading
                val ad = repository.getAdById(adId)
                if(ad == null){
                    _uiState.value = AdDetailsUiState.NotFound
                }
                else{
                    _uiState.value = AdDetailsUiState.Success(ad)
                }
            }
            catch(e : CancellationException){
                throw e
            }
            catch (e : Exception){
                Log.e("AdDetailsViewModel", "Failed to load ad", e)
                _uiState.value = AdDetailsUiState.Error(errorToMessage(e))
            }
        }

    }

    fun retry(){
        loadAd()
    }

    private fun errorToMessage(e: Throwable) : String{
        return when(e){
            is IOException -> "Не удалось загрузить данные. Проверьте подключение к интернету"
            else -> "Произошла ошибка при загрузке объявления. Попробуйте ещё раз"
        }
    }
}