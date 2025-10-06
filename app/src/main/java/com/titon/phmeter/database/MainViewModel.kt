package com.titon.phmeter.database

import android.app.Application
import android.net.Network
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.codedillo.rttp.model.Message
import com.codedillo.rttp.model.Value
import com.jjoe64.graphview.series.DataPoint
import com.titon.phmeter.model.Alarm
import com.titon.phmeter.model.Device
import com.titon.phmeter.model.DeviceError
import com.titon.phmeter.model.Notification
import com.titon.phmeter.model.PhControl
import com.titon.phmeter.model.PhControlStatus
import com.titon.phmeter.model.RingBuffer
import com.titon.phmeter.model.Sensor
import com.titon.phmeter.model.Setting
import com.titon.phmeter.model.SettingGroup
import java.time.LocalDate
import java.time.LocalTime

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val mRepository = MainRepository()
    private val phSensorBuffer = RingBuffer<DataPoint>(60)

    private val mMutableTime = MutableLiveData(LocalTime.now())
    val time: LiveData<LocalTime> get() = mMutableTime

    private val mMutableDate = MutableLiveData(LocalDate.now())
    val date: LiveData<LocalDate> get() = mMutableDate

    private val mMutableDevice = MutableLiveData<Device?>(null)
    val device: LiveData<Device?> get() = mMutableDevice

    private val mMutableSettingGroups = MutableLiveData(listOf<SettingGroup>())
    val settingGroups: LiveData<List<SettingGroup>> = mMutableSettingGroups

    private val mMutableNotification = MutableLiveData<Notification?>(null)
    val notification: LiveData<Notification?> = mMutableNotification

    private val mMutablePhControlStatus = MutableLiveData(PhControlStatus())
    val phControlStatus: LiveData<PhControlStatus> = mMutablePhControlStatus

    private val mMutablePhSensor = MutableLiveData(Sensor())
    val phSensor: LiveData<Sensor> = mMutablePhSensor

    private val mMutablePhSensorData = MutableLiveData<List<DataPoint>>(listOf())
    val phSensorData: LiveData<List<DataPoint>> = mMutablePhSensorData

    private val mMutableAlarms = MutableLiveData<List<Alarm>>(listOf())
    val alarms: LiveData<List<Alarm>> = mMutableAlarms

    private val mMutableDeviceError = MutableLiveData<DeviceError?>(null)
    val deviceError: LiveData<DeviceError?> = mMutableDeviceError

    val isConnected: LiveData<Boolean> get() = mRepository.isConnected
    val isAuthenticated: LiveData<Boolean> get() = mRepository.isAuthenticated

    init {
        mRepository.onTopic(TOPIC_DEVICE) {
            if (it.action != Message.Action.Set) {
                return@onTopic
            }

            val device = it.payload.toObject { Device() };

            if (!device.isValid) {
                return@onTopic
            }

            mMutableDevice.postValue(device)
        }

        mRepository.onTopic(TOPIC_SETTING_ALL) {
            if (it.action != Message.Action.Set) {
                return@onTopic
            }

            val settings = it.payload.toList { value ->
                value.toObject {
                    SettingGroup()
                }
            }

            if (settings.isEmpty()) {
                return@onTopic
            }

            mMutableSettingGroups.postValue(settings)
        }

        mRepository.onTopic(TOPIC_SETTING_GROUP) {
            if (it.action != Message.Action.Set) {
                return@onTopic
            }

            val settingGroup = it.payload.toObject { SettingGroup() }

            if (!settingGroup.isValid) {
                return@onTopic
            }

            val settings = mMutableSettingGroups.value?.toMutableList() ?: mutableListOf()
            val index = settings.indexOfFirst { group -> group.name == settingGroup.name }

            if (index != -1) {
                settings[index] = settingGroup
            }

            mMutableSettingGroups.postValue(settings)
        }

        mRepository.onTopic(TOPIC_PH_CONTROL_STATUS) {
            if (it.action != Message.Action.Set) {
                return@onTopic
            }

            val phControlStatus = it.payload.toObject { PhControlStatus() }

            if (!phControlStatus.isValid) {
                return@onTopic
            }

            mMutablePhControlStatus.postValue(phControlStatus)
        }

        mRepository.onTopic(TOPIC_PH_SENSOR) {
            if (it.action != Message.Action.Set) {
                return@onTopic
            }

            val sensor = it.payload.toObject { Sensor() }

            if (!sensor.isValid) {
                return@onTopic
            }

            phSensorBuffer.add(
                DataPoint(
                    LocalTime.now().toSecondOfDay().toDouble(),
                    sensor.value.toDouble()
                )
            )

            mMutablePhSensor.postValue(sensor)
            mMutablePhSensorData.postValue(phSensorBuffer.toList())
        }

        mRepository.onTopic(TOPIC_ALARM_ALL) {
            if (it.action != Message.Action.Set) {
                return@onTopic
            }

            val alarms = it.payload.toList { value -> value.toObject { Alarm() } }
            mMutableAlarms.postValue(alarms)
        }

        mRepository.onTopic(TOPIC_ERROR) {
            if (it.action != Message.Action.Info) {
                return@onTopic
            }

            val deviceError = it.payload.toObject { DeviceError() }

            if (!deviceError.isValid) {
                return@onTopic
            }

            setNotification(Notification(deviceError.getMessage(), true))
            mMutableDeviceError.postValue(deviceError)
        }
    }

    fun generateAlarmName(): String {
        var name = "Alarm 1"
        var index = 1
        val alarms = mMutableAlarms.value ?: return name

        while (alarms.indexOfFirst { it.name.lowercase() == name.lowercase() } != -1) {
            index++
            name = "Alarm $index"
        }

        return name
    }

    fun generateAlarmId(): String {
        var id = "alarm1"
        var index = 1
        val alarms = mMutableAlarms.value ?: return id

        while (alarms.indexOfFirst { it.name.lowercase() == id.lowercase() } != -1) {
            index++
            id = "alarm$index"
        }

        return id
    }

    fun addAlarm(alarm: Alarm) {
        mRepository.send(TOPIC_ALARM, Message.Action.Set, Value(alarm))
    }

    fun updateAlarm(alarm: Alarm) {
        mRepository.send(TOPIC_ALARM, Message.Action.Update, Value(alarm))
    }

    fun deleteAlarm(alarm: Alarm) {
        mRepository.send(TOPIC_ALARM, Message.Action.Delete, Value(alarm))
    }

    fun controlPh(phControl: PhControl) {
        mRepository.send(TOPIC_PH_CONTROL, Message.Action.Set, Value(phControl))
    }

    fun updateSetting(groupName: String, vararg settings: Setting) {
        val group =
            mMutableSettingGroups.value?.firstOrNull { group -> group.name == groupName }?.copy()

        if (group == null) {
            return
        }

        val newSettings = group.settings.toMutableList()

        settings.forEach { setting ->
            val index = newSettings.indexOfFirst { it.id == setting.id }

            if (index == -1) {
                setNotification(Notification("Failed to update settings", true))
                return@forEach
            }

            newSettings[index] = setting
        }

        group.settings = newSettings
        mRepository.send(TOPIC_SETTING_GROUP, Message.Action.Set, Value(group))
    }

    fun setNotification(notification: Notification?) {
        mMutableNotification.postValue(notification)
    }

    fun join(password: String) {
        mRepository.join(password)
    }

    fun rejoin() {
        mRepository.rejoin()
    }

    fun bind(network: Network?) {
        mRepository.bind(network)
    }

    fun leave() {
        mRepository.leave()
        mMutableDevice.postValue(null)
    }

    fun setClientID(name: String, id: String) {
        mRepository.setClientID(name, id)
    }

    fun setServer(host: String, port: Int) {
        mRepository.setServer(host, port)
    }

    fun attachToLifecycle(lifecycle: Lifecycle) {
        lifecycle.addObserver(mRepository)
    }

    companion object {
        private const val TOPIC_DEVICE = "device"
        private const val TOPIC_SETTING_GROUP = "setting-group"
        private const val TOPIC_SETTING_ALL = "setting-all"
        private const val TOPIC_PH_CONTROL = "ph-control"
        private const val TOPIC_PH_CONTROL_STATUS = "ph-control-status"
        private const val TOPIC_PH_SENSOR = "ph-sensor"
        private const val TOPIC_ALARM = "alarm"
        private const val TOPIC_ALARM_ALL = "alarm-all"
        private const val TOPIC_ERROR = "error"
    }
}