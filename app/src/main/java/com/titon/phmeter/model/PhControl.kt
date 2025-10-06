package com.titon.phmeter.model

import com.codedillo.rttp.model.RObject
import com.codedillo.rttp.model.Value

data class PhControl(
    var mode: Mode
) : RObject() {
    enum class Mode {
        Up,
        Down
    }

    override val data: List<Value>
        get() = listOf(
            Value(mode.ordinal)
        )

    override fun assign(list: List<Value>) {
        if (list.size != 1) {
            isValid = false
            return
        }

        if (!list[0].isNumber()) {
            isValid = false
            return
        }

        mode = when (list[0].toInt()) {
            Mode.Up.ordinal -> Mode.Up
            else -> Mode.Down
        }
    }
}
