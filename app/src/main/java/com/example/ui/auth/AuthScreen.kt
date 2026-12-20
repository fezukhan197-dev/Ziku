package com.example.ui.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.FirebaseBootstrap
import com.example.R
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuEmerald
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMagenta
import com.example.ui.theme.ZikuObsidian
import com.example.ui.theme.ZikuRuby
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private val FacebookBlue = Color(0xFF1877F2)

private enum class AuthProviderBusy {
    GOOGLE,
    FACEBOOK,
    PHONE
}

private enum class AuthScreenMode {
    PROVIDERS,
    PHONE_ENTRY,
    PHONE_OTP
}

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Formats and validates an international E.164 phone number (e.g. "+919876543210").
 * Returns null if the resulting number does not contain 8..15 digits.
 */
fun normalizeE164PhoneNumber(countryCode: String, rawNumber: String): String? {
    val trimmedRaw = rawNumber.trim()
    val fullDigits = if (trimmedRaw.startsWith("+")) {
        trimmedRaw.drop(1).filter(Char::isDigit)
    } else {
        val codeDigits = countryCode.trim().removePrefix("+").filter(Char::isDigit)
        val localDigits = trimmedRaw.filter(Char::isDigit).trimStart('0')
        codeDigits + localDigits
    }
    return if (fullDigits.length in 8..15) "+$fullDigits" else null
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Google Sign-In without an Activity context.")
        return
    }
    if (!FirebaseBootstrap.isFirebaseReady(activity)) {
        Log.e("Auth", "Google Sign-In aborted: FirebaseApp is not initialized.")
        onAuthError("Firebase is not configured. Obtain a real google-services.json for this Android package and rebuild.")
        return
    }
    @SuppressLint("DiscouragedApi")
    val clientIdRes = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )
    val clientId = if (clientIdRes != 0) {
        runCatching { context.getString(clientIdRes).trim() }.getOrDefault("")
    } else {
        ""
    }
    if (clientId.isEmpty()) {
        onAuthError("Google Sign-In configuration missing (default_web_client_id). Ensure app/google-services.json includes a Web OAuth client (client_type 3).")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected Google credential response.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled: ${e.message}")
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w("Auth", "No Google account available", e)
            onAuthError("No Google account found on this device. Please add a Google account in Settings.")
        } catch (e: GetCredentialException) {
            Log.e("Auth", "Google Sign-In Credential error", e)
            onAuthError(e.errorMessage?.toString() ?: e.localizedMessage ?: "Google Sign-In unavailable.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Google Sign-In failed.")
        }
    }
}

fun onFacebookSignInClicked(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Unable to launch Facebook Login without an Activity context.")
        return
    }
    if (!FirebaseBootstrap.isFirebaseReady(activity)) {
        Log.e("Auth", "Facebook Sign-In aborted: FirebaseApp is not initialized.")
        onAuthError("Firebase is not configured. Obtain a real google-services.json for this Android package and rebuild.")
        return
    }
    val provider = OAuthProvider.newBuilder("facebook.com")
        .addCustomParameter("display", "touch")
        .build()

    scope.launch {
        try {
            val pendingTask = Firebase.auth.pendingAuthResult
            if (pendingTask != null) {
                pendingTask.await()
                onAuthSuccess()
                return@launch
            }
            Firebase.auth
                .startActivityForSignInWithProvider(activity, provider)
                .await()
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthUserCollisionException) {
            Log.w("Auth", "Facebook email collision", e)
            onAuthError("This email is already linked with another login method. Please use Google or Phone Number.")
        } catch (e: FirebaseAuthException) {
            val msg = e.localizedMessage.orEmpty()
            when {
                e.errorCode == "ERROR_WEB_CONTEXT_CANCELED" ||
                    msg.contains("canceled", ignoreCase = true) ||
                    msg.contains("cancelled", ignoreCase = true) -> {
                    onAuthCancelled()
                }
                e.errorCode == "ERROR_OPERATION_NOT_ALLOWED" -> {
                    onAuthError("Facebook Login is not enabled in Firebase Authentication yet.")
                }
                else -> {
                    Log.e("Auth", "Facebook Sign-In failed (${e.errorCode})", e)
                    onAuthError(e.localizedMessage ?: "Facebook Login failed.")
                }
            }
        } catch (e: Exception) {
            val msg = e.localizedMessage.orEmpty()
            if (msg.contains("canceled", ignoreCase = true) || msg.contains("cancelled", ignoreCase = true)) {
                onAuthCancelled()
            } else {
                Log.e("Auth", "Facebook Sign-In error", e)
                onAuthError(msg.ifBlank { "Facebook Login failed." })
            }
        }
    }
}

fun signOut(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                if (FirebaseBootstrap.isFirebaseReady()) {
                    Firebase.auth.signOut()
                } else {
                    Log.w("Auth", "Skipped Firebase signOut because FirebaseApp is not initialized.")
                }
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var screenMode by remember { mutableStateOf(AuthScreenMode.PROVIDERS) }
    var busyProvider by remember { mutableStateOf<AuthProviderBusy?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var countryCode by remember { mutableStateOf("+91") }
    var rawPhoneNumber by remember { mutableStateOf("") }
    var formattedPhone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var resendSecondsLeft by remember { mutableIntStateOf(0) }

    BackHandler(enabled = screenMode != AuthScreenMode.PROVIDERS && busyProvider == null) {
        errorMessage = null
        screenMode = if (screenMode == AuthScreenMode.PHONE_OTP) {
            AuthScreenMode.PHONE_ENTRY
        } else {
            AuthScreenMode.PROVIDERS
        }
    }

    LaunchedEffect(Unit) {
        if (!FirebaseBootstrap.isFirebaseReady(context)) {
            Log.e("Auth", "AuthScreen initialized while FirebaseApp is unavailable.")
            errorMessage = "Firebase configuration missing. Add a valid app/google-services.json and rebuild."
            return@LaunchedEffect
        }
        if (Firebase.auth.currentUser != null) {
            onAuthSuccess()
            return@LaunchedEffect
        }
        val pending = Firebase.auth.pendingAuthResult
        if (pending != null) {
            busyProvider = AuthProviderBusy.FACEBOOK
            try {
                pending.await()
                busyProvider = null
                onAuthSuccess()
            } catch (e: Exception) {
                busyProvider = null
                errorMessage = e.localizedMessage ?: "Facebook login could not be completed."
            }
        }
    }

    LaunchedEffect(screenMode, resendSecondsLeft) {
        if (screenMode == AuthScreenMode.PHONE_OTP && resendSecondsLeft > 0) {
            delay(1000L)
            resendSecondsLeft -= 1
        }
    }

    fun startPhoneVerification(e164Phone: String, token: PhoneAuthProvider.ForceResendingToken? = null) {
        val hostActivity = activity
        if (hostActivity == null) {
            errorMessage = "Unable to verify phone number without an Activity context."
            return
        }
        if (!FirebaseBootstrap.isFirebaseReady(hostActivity)) {
            Log.e("Auth", "Phone auth aborted: FirebaseApp is not initialized.")
            errorMessage = "Firebase configuration missing. Add a valid app/google-services.json and rebuild."
            return
        }
        busyProvider = AuthProviderBusy.PHONE
        errorMessage = null

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                scope.launch {
                    try {
                        Firebase.auth.signInWithCredential(credential).await()
                        busyProvider = null
                        onAuthSuccess()
                    } catch (e: Exception) {
                        busyProvider = null
                        errorMessage = e.localizedMessage ?: "Phone sign-in failed."
                    }
                }
            }

            override fun onVerificationFailed(e: FirebaseException) {
                busyProvider = null
                errorMessage = e.localizedMessage ?: "Phone verification failed. Check number & SHA-1 setup."
            }

            override fun onCodeSent(
                vId: String,
                forceResendingToken: PhoneAuthProvider.ForceResendingToken
            ) {
                busyProvider = null
                verificationId = vId
                resendToken = forceResendingToken
                formattedPhone = e164Phone
                otpCode = ""
                resendSecondsLeft = 60
                screenMode = AuthScreenMode.PHONE_OTP
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(hostActivity)
            .setCallbacks(callbacks)
        if (token != null) {
            optionsBuilder.setForceResendingToken(token)
        }
        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF2B0E57), Color(0xFF1A0836), Color(0xFF110424))
                )
            )
            .testTag("auth_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .widthIn(max = 460.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(
                        width = 2.5.dp,
                        brush = Brush.linearGradient(listOf(ZikuGold, ZikuMagenta, ZikuCyan)),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .background(ZikuCardSurface),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ziku_party_official_logo),
                    contentDescription = "Ziku Voice Party Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "ZIKU VOICE PARTY",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    color = ZikuRuby.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ZikuRuby.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .testTag("auth_error_banner")
                ) {
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFFFB3C1),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            AnimatedContent(
                targetState = screenMode,
                label = "authModeTransition"
            ) { mode ->
                when (mode) {
                    AuthScreenMode.PROVIDERS -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // 1. Google Login
                            Button(
                                onClick = {
                                    errorMessage = null
                                    busyProvider = AuthProviderBusy.GOOGLE
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            busyProvider = null
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            busyProvider = null
                                            errorMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            busyProvider = null
                                        }
                                    )
                                },
                                enabled = busyProvider == null,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF1F1F1F),
                                    disabledContainerColor = Color.White.copy(alpha = 0.6f),
                                    disabledContentColor = Color(0xFF1F1F1F).copy(alpha = 0.7f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("google_sign_in_button")
                            ) {
                                if (busyProvider == AuthProviderBusy.GOOGLE) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color(0xFF1F1F1F),
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Signing in with Google...",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFF1F3F4)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "G",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFDB4437)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Continue with Google",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // 2. Facebook Login
                            Button(
                                onClick = {
                                    errorMessage = null
                                    busyProvider = AuthProviderBusy.FACEBOOK
                                    onFacebookSignInClicked(
                                        context = context,
                                        onAuthSuccess = {
                                            busyProvider = null
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            busyProvider = null
                                            errorMessage = msg
                                        },
                                        scope = scope,
                                        onAuthCancelled = {
                                            busyProvider = null
                                        }
                                    )
                                },
                                enabled = busyProvider == null,
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = FacebookBlue,
                                    contentColor = Color.White,
                                    disabledContainerColor = FacebookBlue.copy(alpha = 0.6f),
                                    disabledContentColor = Color.White.copy(alpha = 0.8f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("facebook_sign_in_button")
                            ) {
                                if (busyProvider == AuthProviderBusy.FACEBOOK) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = Color.White,
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Connecting Facebook...",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "f",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = FacebookBlue
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Continue with Facebook",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // 3. Phone Number Login
                            OutlinedButton(
                                onClick = {
                                    errorMessage = null
                                    screenMode = AuthScreenMode.PHONE_ENTRY
                                },
                                enabled = busyProvider == null,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.5.dp, ZikuCyan.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ZikuCardSurface,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .testTag("phone_sign_in_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(ZikuEmerald.copy(alpha = 0.18f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = "Phone Login",
                                        tint = ZikuEmerald,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Continue with Phone Number",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    AuthScreenMode.PHONE_ENTRY -> {
                        Surface(
                            color = ZikuCardSurface,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            errorMessage = null
                                            screenMode = AuthScreenMode.PROVIDERS
                                        },
                                        enabled = busyProvider == null,
                                        modifier = Modifier.testTag("phone_auth_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back to login options",
                                            tint = Color.White
                                        )
                                    }
                                    Text(
                                        text = "Phone Number Login",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = countryCode,
                                        onValueChange = { next ->
                                            val cleaned = next.filter { it == '+' || it.isDigit() }.take(5)
                                            countryCode = if (cleaned.isEmpty() || cleaned.startsWith("+")) cleaned else "+$cleaned"
                                        },
                                        label = { Text("Code") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ZikuCyan,
                                            unfocusedBorderColor = ZikuCardElevated,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .width(96.dp)
                                            .testTag("phone_country_code_input")
                                    )
                                    OutlinedTextField(
                                        value = rawPhoneNumber,
                                        onValueChange = { next ->
                                            rawPhoneNumber = next.filter { it.isDigit() || it == '+' }.take(15)
                                        },
                                        label = { Text("Mobile Number") },
                                        placeholder = { Text("9876543210") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ZikuCyan,
                                            unfocusedBorderColor = ZikuCardElevated,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("phone_number_input")
                                    )
                                }

                                Button(
                                    onClick = {
                                        val e164 = normalizeE164PhoneNumber(countryCode, rawPhoneNumber)
                                        if (e164 == null) {
                                            errorMessage = "Enter a valid phone number with country code."
                                            return@Button
                                        }
                                        startPhoneVerification(e164)
                                    },
                                    enabled = busyProvider == null,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ZikuEmerald,
                                        contentColor = ZikuObsidian
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("send_otp_button")
                                ) {
                                    if (busyProvider == AuthProviderBusy.PHONE) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = ZikuObsidian,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text("Sending OTP...", fontWeight = FontWeight.ExtraBold)
                                    } else {
                                        Text("Send OTP", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }

                    AuthScreenMode.PHONE_OTP -> {
                        Surface(
                            color = ZikuCardSurface,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, ZikuEmerald.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            errorMessage = null
                                            screenMode = AuthScreenMode.PHONE_ENTRY
                                        },
                                        enabled = busyProvider == null,
                                        modifier = Modifier.testTag("phone_otp_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Edit phone number",
                                            tint = Color.White
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Verify OTP",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = formattedPhone,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ZikuCyan
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = otpCode,
                                    onValueChange = { next -> otpCode = next.filter(Char::isDigit).take(6) },
                                    label = { Text("6-Digit OTP") },
                                    placeholder = { Text("123456") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ZikuEmerald,
                                        unfocusedBorderColor = ZikuCardElevated,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phone_otp_input")
                                )

                                Button(
                                    onClick = {
                                        val vId = verificationId
                                        if (vId.isNullOrBlank()) {
                                            errorMessage = "Session expired. Please request a new OTP."
                                            return@Button
                                        }
                                        if (otpCode.length < 6) {
                                            errorMessage = "Enter the 6-digit OTP sent to $formattedPhone."
                                            return@Button
                                        }
                                        busyProvider = AuthProviderBusy.PHONE
                                        errorMessage = null
                                        scope.launch {
                                            if (!FirebaseBootstrap.isFirebaseReady(context)) {
                                                Log.e("Auth", "OTP verification aborted: FirebaseApp is not initialized.")
                                                busyProvider = null
                                                errorMessage = "Firebase configuration missing. Add a valid app/google-services.json and rebuild."
                                                return@launch
                                            }
                                            try {
                                                val cred = PhoneAuthProvider.getCredential(vId, otpCode)
                                                Firebase.auth.signInWithCredential(cred).await()
                                                busyProvider = null
                                                onAuthSuccess()
                                            } catch (e: Exception) {
                                                busyProvider = null
                                                errorMessage = e.localizedMessage ?: "Invalid OTP code."
                                            }
                                        }
                                    },
                                    enabled = busyProvider == null,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ZikuEmerald,
                                        contentColor = ZikuObsidian
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("verify_otp_button")
                                ) {
                                    if (busyProvider == AuthProviderBusy.PHONE) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = ZikuObsidian,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text("Verifying...", fontWeight = FontWeight.ExtraBold)
                                    } else {
                                        Text("Verify & Login", fontWeight = FontWeight.ExtraBold)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    TextButton(
                                        onClick = {
                                            if (formattedPhone.isNotBlank()) {
                                                startPhoneVerification(formattedPhone, resendToken)
                                            }
                                        },
                                        enabled = busyProvider == null && resendSecondsLeft == 0,
                                        modifier = Modifier.testTag("resend_otp_button")
                                    ) {
                                        Text(
                                            text = if (resendSecondsLeft > 0) {
                                                "Resend OTP in ${resendSecondsLeft}s"
                                            } else {
                                                "Resend OTP"
                                            },
                                            color = if (resendSecondsLeft > 0) {
                                                Color.White.copy(alpha = 0.5f)
                                            } else {
                                                ZikuCyan
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
