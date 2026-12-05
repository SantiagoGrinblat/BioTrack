package com.santidev.biotrack.data.model

import com.google.firebase.Timestamp

data class Appointment(
  val id: String = "",
  val dateTime: Timestamp = Timestamp.now(), // fecha y hora juntas
  val studyName: String = "",
  val place: String = "",
)