package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.ui.DantechApp
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptSilentGoogleSignIn
import com.example.ui.theme.DantechTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DantechTheme {
                val context = LocalContext.current
                val auth = remember { Firebase.auth }
                var currentUser by remember { mutableStateOf(auth.currentUser) }

                DisposableEffect(auth) {
                    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                        currentUser = firebaseAuth.currentUser
                    }
                    auth.addAuthStateListener(listener)
                    onDispose { auth.removeAuthStateListener(listener) }
                }

                LaunchedEffect(Unit) {
                    if (auth.currentUser == null) {
                        attemptSilentGoogleSignIn(context)
                    }
                }

                val user = currentUser
                if (user == null) {
                    AuthScreen()
                } else {
                    key(user.uid) {
                        DantechApp(
                            userUid = user.uid,
                            userEmail = user.email,
                            userDisplayName = user.displayName,
                            userEmailVerified = user.isEmailVerified
                        )
                    }
                }
            }
        }
    }
}
