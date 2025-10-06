package com.titon.phmeter.utility

import android.content.Context
import com.codedillo.tinydb.TinyDB
import com.titon.phmeter.model.AppConfig
import com.titon.phmeter.model.DeviceConfig
import com.titon.phmeter.model.Sensor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*

object Config {
    var device: DeviceConfig = DeviceConfig()
        private set

    var app: AppConfig = AppConfig()
        private set

    var phSensor: Sensor? = Sensor()
        private set

    fun updateDevice(
        id: String = device.id,
        ip: String = device.ip,
        name: String = device.name,
        isLocal: Boolean = device.isLocal,
        key: String = device.key
    ) {
        device = DeviceConfig(id, ip, name, isLocal, key)

        CoroutineScope(Dispatchers.IO).launch {
            TinyDB.getInstance().put(KEY_DEVICE, device)
        }
    }

    fun resetDevice() {
        device.apply {
            isLocal = false
            name = ""
            key = ""
            id = ""
            ip = ""
        }

        CoroutineScope(Dispatchers.IO).launch {
            TinyDB.getInstance().put(KEY_DEVICE, device)
        }
    }

    fun loadDevice(onReady: (device: DeviceConfig) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            device =
                TinyDB.getInstance().get(KEY_DEVICE, DeviceConfig::class.java) ?: DeviceConfig()
            runMain {
                onReady(device)
            }
        }
    }

    fun savePassword(password: String?) {
        app.savedPassword = password

        CoroutineScope(Dispatchers.IO).launch {
            TinyDB.getInstance().put(KEY_APP, app)
        }
    }

    fun loadApp(context: Context, onReady: (app: AppConfig) -> Unit) {
        CoroutineScope(Dispatchers.IO).launch {
            val config = TinyDB.getInstance().get(KEY_APP, AppConfig::class.java)

            if (config == null) {
                app = AppConfig(UUID.randomUUID().toString(), getDeviceName(context))
                CoroutineScope(Dispatchers.IO).launch {
                    TinyDB.getInstance().put(KEY_APP, app)
                }
            } else {
                app = config
            }

            runMain {
                onReady(app)
            }
        }
    }

    fun updatePhSensor(phSensor: Sensor) {
        CoroutineScope(Dispatchers.IO).launch {
            TinyDB.getInstance().put(KEY_PH_SENSOR, phSensor)
            Config.phSensor = phSensor
        }
    }

    fun loadPhSensor() {
        CoroutineScope(Dispatchers.IO).launch {
            phSensor =
                TinyDB.getInstance().get(KEY_PH_SENSOR, Sensor::class.java)
        }
    }

    private const val KEY_DEVICE = "device"
    private const val KEY_APP = "app"
    private const val KEY_PH_SENSOR = "sensor_ph"
}