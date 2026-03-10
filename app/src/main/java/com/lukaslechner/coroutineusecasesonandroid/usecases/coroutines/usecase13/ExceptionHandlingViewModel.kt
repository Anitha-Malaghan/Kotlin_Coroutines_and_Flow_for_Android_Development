package com.lukaslechner.coroutineusecasesonandroid.usecases.coroutines.usecase13

import androidx.lifecycle.viewModelScope
import com.lukaslechner.coroutineusecasesonandroid.base.BaseViewModel
import com.lukaslechner.coroutineusecasesonandroid.mock.MockApi
import kotlinx.coroutines.*
import retrofit2.HttpException
import timber.log.Timber

class ExceptionHandlingViewModel(
    private val api: MockApi = mockApi()
) : BaseViewModel<UiState>() {

    fun handleExceptionWithTryCatch() {
        uiState.value = UiState.Loading
        viewModelScope.launch{
            try{
                api.getAndroidVersionFeatures(27)
            }catch(exception:Exception){
                if(exception is HttpException){
                    // error message 1 and we can also use retry mechanism
                }else{
                    // error message 2
                }
               uiState.value = UiState.Error("Network request failed: $exception")

            }
        }

    }

    fun handleWithCoroutineExceptionHandler() {
        uiState.value = UiState.Loading
        val exceptionHandler = CoroutineExceptionHandler{coroutineContext, throwable ->
            uiState.value = UiState.Error("Network request failed!")
        }
        viewModelScope.launch {
            api.getAndroidVersionFeatures(27)
        }

    }

    fun showResultsEvenIfChildCoroutineFails() {
        uiState.value = UiState.Loading
        viewModelScope.launch {
            supervisorScope {
                val oreoFeaturedDeferred = async{
                    api.getAndroidVersionFeatures(27)
                }
                val pieFeaturedDeferred = async{
                    api.getAndroidVersionFeatures(28)
                }
                val android10FeaturedDeferred = async{
                    api.getAndroidVersionFeatures(29)
                }
                /*val oreoFeature = try {
                    oreoFeaturedDeferred.await()
                } catch (e: Exception) {
                    Timber.e("Error handling oreo feature")
                    null
                }
                val pieFeature = try {
                    pieFeaturedDeferred.await()
                } catch (e: Exception) {
                    Timber.e("Error handling pie feature")
                    null
                }
                val android10Feature = try {
                    android10FeaturedDeferred.await()
                } catch (e: Exception) {
                    Timber.e("Error handling android10 feature")
                    null
                }
                val versionFeatures = listOfNotNull(oreoFeature, pieFeature, android10Feature)*/

                //Concise way
                val versionFeatures = listOf(oreoFeaturedDeferred, pieFeaturedDeferred, android10FeaturedDeferred).mapNotNull {
                    try{
                        it.await()
                    }catch(exception: Exception){
                        if(exception is CancellationException){
                            throw exception
                        }
                        Timber.e("Error loading the feature data!")
                        null
                    }
                }
                uiState.value = UiState.Success(versionFeatures)
            }
        }

    }
}