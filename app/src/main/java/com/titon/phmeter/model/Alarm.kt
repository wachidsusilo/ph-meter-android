package com.titon.phmeter.model

import com.codedillo.rttp.model.RObject
import com.codedillo.rttp.model.Value

data class Alarm(
    var id: String = "",
    var name: String = "",
    var sensorId: String = "",
    var min: Float = 0f,
    var max: Float = 0f,
    var isWithinRange: Boolean = false,
    var isActive: Boolean = false,
) : RObject() {

    fun check(value: Float) : Boolean {
        return when {
            isWithinRange -> value in min..max
            else -> value < min || value > max
        }
    }

    override val data: List<Value>
        get() = listOf(
            Value(id),
            Value(name),
            Value(sensorId),
            Value(min),
            Value(max),
            Value(isWithinRange),
            Value(isActive)
        )

    override fun assign(list: List<Value>) {
        if (list.size != 7) {
            isValid = false
            return
        }

        if (!list[0].isString() || !list[1].isString() || !list[2].isString() || !list[3].isNumber() || !list[4].isNumber() || !list[5].isBoolean() || !list[6].isBoolean()) {
            isValid = false
            return
        }

        id = list[0].toString()
        name = list[1].toString()
        sensorId = list[2].toString()
        min = list[3].toFloat()
        max = list[4].toFloat()
        isWithinRange = list[5].toBoolean()
        isActive = list[6].toBoolean()
    }

}