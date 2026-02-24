package com.lukaslechner.coroutineusecasesonandroid.playground.fundamentals

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

fun main()= runBlocking {
    println("Main Starts")
    joinAll(
        async{threadSwitchingCoroutine(1,500)},
        async{threadSwitchingCoroutine(2,300)}
    )
}
suspend fun threadSwitchingCoroutine(number: Int, delay: Long){
    println("coroutine $number starts work on ${Thread.currentThread().name}")
    delay(delay)
    withContext(Dispatchers.Default){
        println("coroutine $number has finished on ${Thread.currentThread().name}")
    }
}
