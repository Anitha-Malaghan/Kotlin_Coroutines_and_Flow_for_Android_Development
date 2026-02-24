package com.lukaslechner.coroutineusecasesonandroid.playground.fundamentals

import kotlin.concurrent.thread


fun main(){
    println("main starts")
    threadRoutine(1, 500)
    threadRoutine(2,300)
    Thread.sleep(1000)
    println("main ends")
}
fun threadRoutine(number: Int, delay: Long){
    thread{
        println("Routine $number starts work")
        Thread.sleep(delay)
        println("Routine $number has finished")
    }
}

/*
OUTPUT
-----------------
main starts
Routine 1 starts work
Routine 1 has finished
Routine 2 starts work
Routine 2 has finished
main ends
*/
