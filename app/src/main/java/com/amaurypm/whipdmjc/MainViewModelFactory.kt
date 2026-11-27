package com.amaurypm.whipdmjc

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.amaurypm.whipdmjc.data.sensors.MeasurableSensor

class MainViewModelFactory(
    private val sensor: MeasurableSensor
): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if(modelClass.isAssignableFrom(MainViewModel::class.java)){
            return MainViewModel(sensor) as T
        }
        throw IllegalArgumentException("Clase viewmodel desconocida")
    }
}