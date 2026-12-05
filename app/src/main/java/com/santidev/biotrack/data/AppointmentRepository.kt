package com.santidev.biotrack.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.santidev.biotrack.data.model.Appointment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppointmentRepository(
  private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
  private fun col(uid: String) =
    db.collection("users").document(uid).collection("appointments")
  
  fun observe(uid: String): Flow<List<Appointment>> =
    col(uid).orderBy("dateTime").snapshots()
      .map { it.toObjects(Appointment::class.java) }
  
  fun save(uid: String, a: Appointment) {
    val ref = if (a.id.isBlank()) col(uid).document() else col(uid).document(a.id)
    ref.set(a.copy(id = ref.id))
  }
  
  fun delete(uid: String, id: String) {
    col(uid).document(id).delete()
  }
}
//La idea es no uso await() en las escrituras a proposito.
//con la persistencia offline de firestore, ese await no vuelve hasta que el servidor confirma algo,
//y sin internet la pantalla quedaria esperando.