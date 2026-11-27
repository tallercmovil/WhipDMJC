package com.amaurypm.whipdmjc

import androidx.lifecycle.ViewModel
import com.amaurypm.whipdmjc.data.sensors.MeasurableSensor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class MainViewModel(
    private val accelerometerSensor: MeasurableSensor
): ViewModel() {

    private val _accelValueState = MutableStateFlow<Float>(0f)
    val accelValueState: StateFlow<Float> = _accelValueState

    fun startListeningSensors(){
        accelerometerSensor.startListening()
        accelerometerSensor.setOnSensorValuesChangedListener { values ->
                _accelValueState.tryEmit(values[0])
        }
    }

    fun stopListeningSensors(){
        accelerometerSensor.stopListening()
    }

}