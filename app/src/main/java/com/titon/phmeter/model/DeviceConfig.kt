package com.titon.phmeter.model

data class DeviceConfig(
    var id: String = "",
    var ip: String = "",
    var name: String = "",
    var isLocal: Boolean = false,
    var key: String = ""
)