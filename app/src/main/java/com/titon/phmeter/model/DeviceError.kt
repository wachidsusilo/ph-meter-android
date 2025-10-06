package com.titon.phmeter.model

import com.codedillo.rttp.model.RObject
import com.codedillo.rttp.model.Value

data class DeviceError(var errorCode: ErrorCode = ErrorCode.NoError) : RObject() {
    enum class ErrorCode {
        NoError,
        UnknownError,
        UnsupportedAction,
        InvalidMessage,
        InvalidSetting,
        InvalidDate,
        InvalidControlMode,
        AlreadyRunning,
        AlarmAlreadyExist,
        AlarmNotFound,
        AlarmIsFull,
        AlarmInvalidId,
        AlarmStoreError,
        SettingStoreError,
        SettingNotFound;

        companion object {
            fun fromInt(errorCode: Int): ErrorCode {
                return ErrorCode.entries.firstOrNull { it.ordinal == errorCode } ?: NoError
            }
        }
    }

    fun getMessage(): String {
        return "An error has occurred: $errorCode"
    }

    override val data: List<Value>
        get() = listOf(Value(errorCode.ordinal))

    override fun assign(list: List<Value>) {
        if (list.size != 1) {
            isValid = false
            return
        }

        if (!list[0].isNumber()) {
            isValid = false
            return
        }

        errorCode = ErrorCode.fromInt(list[0].toInt())
    }
}
