package com.santidev.biotrack.ui.screens.medicalAppointmentsScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.santidev.biotrack.data.AppointmentRepository
import com.santidev.biotrack.data.model.Appointment
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AppointmentsViewModel(
  private val uid: String,
  private val repository: AppointmentRepository,
) : ViewModel() {
  
  val appointments: StateFlow<List<Appointment>> = repository.observe(uid)
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
  
  fun save(appointment: Appointment) = repository.save(uid, appointment)
  fun delete(id: String) = repository.delete(uid, id)
}