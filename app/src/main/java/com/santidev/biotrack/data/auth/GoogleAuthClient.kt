package com.santidev.biotrack.data.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.ClearCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.santidev.biotrack.R
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class GoogleAuthClient(
  context: Context,
  private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
) {
  private val appContext = context.applicationContext
  private val credentialManager = CredentialManager.create(appContext)
  private val signInRequest by lazy {
    GetCredentialRequest.Builder()
      .addCredentialOption(
        GetSignInWithGoogleOption.Builder(appContext.getString(R.string.web_client)).build()
      )
      .build()
  }
  
  val currentUser: FirebaseUser? get() = auth.currentUser
  
  //este emite el usuario actual y cada vez que se cambia (login / logout)
  val authState: Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
  }
  
  //activityContext si o si tiene que ser una Activity
  suspend fun signIn(activityContext: Context): Result<FirebaseUser> = try {
    val credential = credentialManager.getCredential(activityContext, signInRequest).credential
    
    if (credential !is CustomCredential ||
      credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
      Result.failure(IllegalStateException("Credencial no soportada"))
    } else {
      val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
      val user = auth
        .signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))
        .await()
        .user
      user?.let { Result.success(it) }
        ?: Result.failure(IllegalStateException("Usuario nulo"))
    }
  } catch (e: CancellationException) {
    throw e
  } catch (e: Exception) {
    Result.failure(e)
  }
  
  suspend fun signOut() {
    auth.signOut()
    try {
      credentialManager.clearCredentialState(ClearCredentialStateRequest())
    } catch (e: CancellationException) {
      throw e
    } catch (e: ClearCredentialException) {}
  }
}