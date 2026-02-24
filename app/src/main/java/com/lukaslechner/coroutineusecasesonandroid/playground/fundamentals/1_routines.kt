package com.lukaslechner.coroutineusecasesonandroid.playground.fundamentals

fun main(){
    println("main starts")
    routine(1, 500)
    routine(2,300)
    println("main ends")
}
fun routine(number: Int, delay: Long){
    println("Routine $number starts work")
    Thread.sleep(delay)
    println("Routine $number has finished")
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
