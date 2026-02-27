package com.lukaslechner.coroutineusecasesonandroid.usecases.coroutines.usecase7

import androidx.lifecycle.viewModelScope
import com.lukaslechner.coroutineusecasesonandroid.base.BaseViewModel
import com.lukaslechner.coroutineusecasesonandroid.mock.MockApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import timber.log.Timber

class TimeoutAndRetryViewModel(
    private val api: MockApi = mockApi()
) : BaseViewModel<UiState>() {

    fun performNetworkRequest() {
        uiState.value = UiState.Loading
        val numberOfRetries = 2
        val timeout = 1000L

        // run api.getAndroidVersionFeatures(27) and api.getAndroidVersionFeatures(28) in parallel
        val oreoVersionDeferred = viewModelScope.async {
            retryWithTimeout(numberOfRetries,timeout){
                api.getAndroidVersionFeatures(27)
            }
        }

        val pieVersionDeferred = viewModelScope.async {
            retryWithTimeout(numberOfRetries,timeout){
                api.getAndroidVersionFeatures(28)
            }
        }

        viewModelScope.launch {
            try{
                val versionFeatures = listOf(
                    oreoVersionDeferred,
                    pieVersionDeferred
                ).awaitAll()
                uiState.value = UiState.Success(versionFeatures)
            }catch (exception: Exception){
                Timber.e(exception)
                uiState.value = UiState.Error("Network request failed")
            }
        }

    }
    //Higher order function retry with timeout
    private suspend fun <T> retryWithTimeout(
        numberOfRetries: Int,
        timeout:Long,
        block:suspend () ->T
    ) = retry(numberOfRetries){
        withTimeout(timeout){
            block()
        }
    }

    //Generic retry function with exponential backup
    private suspend fun<T> retry(
        numberOfRetries:Int,
        delayBetweenRetries: Long = 100,
        block: suspend () -> T
    ): T {
        repeat(numberOfRetries){
            try {
                return block()
            } catch (exception: Exception) {
                Timber.e(exception)
            }
            //Exponential delay
            delay(delayBetweenRetries)

        }

        return block() //last attempt
    }
}