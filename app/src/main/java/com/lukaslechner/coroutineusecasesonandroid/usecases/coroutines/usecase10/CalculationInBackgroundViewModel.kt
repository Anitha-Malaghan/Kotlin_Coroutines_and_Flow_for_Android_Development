package com.lukaslechner.coroutineusecasesonandroid.usecases.coroutines.usecase10

import androidx.lifecycle.viewModelScope
import com.lukaslechner.coroutineusecasesonandroid.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.math.BigInteger
import kotlin.system.measureTimeMillis

class CalculationInBackgroundViewModel : BaseViewModel<UiState>() {

    fun performCalculation(factorialOf: Int) {
        uiState.value = UiState.Loading
        viewModelScope.launch{
            Timber.d("Coroutine context: $coroutineContext")
            var result = BigInteger.ONE
            val computationDuration = measureTimeMillis {
                 result = calculateFactorialOf(factorialOf)
            }
            var resultString = ""
            val stringConversionDuration = measureTimeMillis {
                resultString = result.toString()
            }

            uiState.value =
                UiState.Success(resultString,computationDuration,stringConversionDuration)


        }

    }
    private suspend fun calculateFactorialOf(number:Int) = withContext(Dispatchers.Default) {
            var factorial = BigInteger.ONE
            for (i in 1..number) {
                factorial = factorial.multiply(BigInteger.valueOf(i.toLong()))
            }
        //To show factorial function continued execution after clearing the viewmodel
            Timber.d("Calculating Factorial Completed!")
        // updation made in the use case 11
            factorial
    }

}

