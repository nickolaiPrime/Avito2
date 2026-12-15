package com.example.avito2.presentation.ad_details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avito2.domain.repository.AdsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AdDetailsViewModel(
    private val repository: AdsRepository
) : ViewModel(){

    private val _uiState = MutableStateFlow<AdDetailsUiState>(
        AdDetailsUiState.Loading
    )
    private var loadJob: Job? = null

    val uiState = _uiState.asStateFlow()

    fun loadAd(adId : Long){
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
                _uiState.value = AdDetailsUiState.Error(e.message ?:"Ошибка")
            }
        }

    }
}