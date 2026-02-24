package com.lukaslechner.coroutineusecasesonandroid.playground.fundamentals

import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.runBlocking

fun main()= runBlocking {
    println("Main Starts")
    joinAll(
        async{suspendingCoroutine(1,500)},
        async{suspendingCoroutine(2,300)},
        async{
            repeat(5){
            println("Other task is working on ${Thread.currentThread().name}")
            delay(100)

        }
        }
    )
}
suspend fun suspendingCoroutine(number: Int, delay: Long){
    println("coroutine $number starts work on ${Thread.currentThread().name}")
    delay(delay)
    println("coroutine $number has finished on ${Thread.currentThread().name}")
}
