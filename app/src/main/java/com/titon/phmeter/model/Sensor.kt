package com.titon.phmeter.model

import com.codedillo.rttp.model.RObject
import com.codedillo.rttp.model.Value

data class Sensor(
    var id: String = "",
    var type: Type = Type.Ph,
    var value: Float = 0f,
    var highest: Float = 0f,
    var lowest: Float = 0f
) : RObject() {

    fun getName() : String {
        return when (type) {
            Type.Ph -> "pH"
        }
    }

    fun getUnit(): String {
        return when (type) {
            Type.Ph -> ""
        }
    }

    override val data: List<Value>
        get() = listOf(
            Value(id),
            Value(type.ordinal),
            Value(value),
            Value(highest),
            Value(lowest)
        )

    override fun assign(list: List<Value>) {
        if (list.size != 5) {
            isValid = false
            return
        }

        if (!list[0].isString() || !list[1].isNumber() || !list[2].isNumber() || !list[3].isNumber() || !list[4].isNumber()) {
            isValid = false
            return
        }

        id = list[0].toString()
        type = Type.fromInt(list[1].toInt())
        value = list[2].toFloat()
        highest = list[3].toFloat()
        lowest = list[4].toFloat()
    }

    enum class Type {
        Ph;

        companion object {
            fun fromInt(value: Int): Type {
                return when (value) {
                    else -> Ph
                }
            }
        }
    }
}