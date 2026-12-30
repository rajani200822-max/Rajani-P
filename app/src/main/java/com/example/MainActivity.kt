package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.AuthManager
import com.example.auth.AuthResult
import com.example.core.configureAppCheck
import com.example.data.repository.AiInsightRepository
import com.example.data.repository.FinanceRepository
import com.example.ui.navigation.PocketPilotApp
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.PocketPilotTheme
import com.example.viewmodel.PocketPilotViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            PocketPilotTheme {
                PocketPilotRoot()
            }
        }
    }
}

@Composable
private fun PocketPilotRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf<FirebaseUser?>(runCatching { Firebase.auth.currentUser }.getOrNull()) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            val res = withTimeoutOrNull(4_000L) {
                AuthManager.attemptSilentSignIn(context)
            }
            if (res is AuthResult.Success) {
                currentUser = res.user
            }
        }
    }

    val user = currentUser
    when {
        user == null -> {
            AuthScreen(
                isLoading = isSigningIn,
                errorMessage = authError,
                onGoogleSignIn = {
                    scope.launch {
                        isSigningIn = true
                        authError = null
                        when (val res = AuthManager.signInWithGoogle(context)) {
                            is AuthResult.Success -> currentUser = res.user
                            is AuthResult.Cancelled -> Unit
                            is AuthResult.NoCredential -> authError = "No Google account found on device."
                            is AuthResult.Error -> authError = res.message
                        }
                        isSigningIn = false
                    }
                }
            )
        }
        else -> {
            key(user.uid) {
                val repository = remember(user.uid) { FinanceRepository(context.applicationContext) }
                val aiRepository = remember(user.uid) { AiInsightRepository() }
                val vm: PocketPilotViewModel = viewModel(
                    key = user.uid,
                    factory = PocketPilotViewModel.Factory(
                        uid = user.uid,
                        initialDisplayName = user.displayName.orEmpty(),
                        initialEmail = user.email.orEmpty(),
                        repository = repository,
                        aiRepository = aiRepository
                    )
                )
                PocketPilotApp(
                    viewModel = vm,
                    userEmail = user.email.orEmpty(),
                    onSignOut = {
                        scope.launch {
                            AuthManager.signOut(context)
                            currentUser = null
                            authError = null
                        }
                    }
                )
            }
        }
    }
}
