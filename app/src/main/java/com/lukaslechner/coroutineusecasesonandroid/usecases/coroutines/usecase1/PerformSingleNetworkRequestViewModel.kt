package com.lukaslechner.coroutineusecasesonandroid.usecases.coroutines.usecase1

import androidx.lifecycle.viewModelScope
import com.lukaslechner.coroutineusecasesonandroid.base.BaseViewModel
import com.lukaslechner.coroutineusecasesonandroid.mock.MockApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import timber.log.Timber

class PerformSingleNetworkRequestViewModel(
    private val mockApi: MockApi = mockApi()
) : BaseViewModel<UiState>() {

    fun performSingleNetworkRequest() {
        uiState.value = UiState.Loading
        // Scope is by default Dispatcher.main.immediate that means coroutine will execute first
        val job = viewModelScope.launch {
            Timber.d("I am the first statement in the coroutine")
            try {
                val recentAndroidVersion = mockApi.getRecentAndroidVersions()
                uiState.value = UiState.Success(recentAndroidVersion)
            }catch(exception:Exception){
                Timber.e(exception)
                uiState.value = UiState.Error("Network request failed!")
            }

        }
        Timber.d("I am the first statement after launching the coroutine")
        job.invokeOnCompletion { throwable ->
            if(throwable is CancellationException){
                Timber.d("Coroutine was cancelled.")
            }

        }

    }
}