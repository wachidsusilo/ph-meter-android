package com.titon.phmeter.model

import java.time.LocalDate
import java.time.LocalTime

data class SensorData(
    var date: LocalDate = LocalDate.now(),
    var time: LocalTime = LocalTime.now(),
    var ph: Float = 0f
)