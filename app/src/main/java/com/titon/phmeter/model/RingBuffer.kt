package com.titon.phmeter.model

class RingBuffer<T>(private val capacity: Int) {
    private val data = ArrayList<T?>(capacity).apply { repeat(capacity) { add(null) } }
    private var head = 0
    private var size = 0

    fun add(value: T) {
        data[head] = value
        head = (head + 1) % capacity
        if (size < capacity) size++
    }

    fun get(index: Int): T {
        require(index in 0 until size) { "Index out of bounds" }
        val pos = (head - size + index + capacity) % capacity
        return data[pos]!!
    }

    fun size(): Int = size

    fun toList(): List<T> = (0 until size).map { get(it) }.filter { it != null }
}