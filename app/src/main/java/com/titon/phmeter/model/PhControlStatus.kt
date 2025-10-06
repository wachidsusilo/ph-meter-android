package com.titon.phmeter.model

import com.codedillo.rttp.model.RObject
import com.codedillo.rttp.model.Value

data class PhControlStatus(
    var pumpUpState: State = State.Idle,
    var pumpDownState: State = State.Idle
) : RObject() {
    enum class State {
        Idle,
        Running;

        companion object {
            fun fromInt(value: Int): State {
                return State.entries.firstOrNull { it.ordinal == value } ?: Idle
            }
        }
    }

    override val data: List<Value>
        get() = listOf(
            Value(pumpUpState.ordinal),
            Value(pumpDownState.ordinal)
        )

    override fun assign(list: List<Value>) {
        if (list.size != 2) {
            isValid = false
            return
        }

        if (!list[0].isNumber() || !list[1].isNumber()) {
            isValid = false
            return
        }

        pumpUpState = State.fromInt(list[0].toInt())
        pumpDownState = State.fromInt(list[1].toInt())
    }
}