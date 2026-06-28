package app.learngate.ui.screens.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import app.learngate.R
import app.learngate.data.AccountType
import app.learngate.ui.components.GlassCard
import app.learngate.ui.components.PremiumActionSurface
import app.learngate.ui.theme.Indigo300
import app.learngate.ui.theme.Indigo400
import app.learngate.ui.theme.Slate400
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes

private const val DEMO_PASSWORD = "LearnGateDemo#2026"

private fun googleSignInErrorMessage(e: ApiException): String = when (e.statusCode) {
    CommonStatusCodes.DEVELOPER_ERROR ->
        "Google sign-in is not configured for this build (error 10). " +
            "Add this app's SHA-1 fingerprint in Firebase Console > Project Settings > " +
            "your Android app, then download a fresh google-services.json and rebuild. " +
            "Use email/password to continue for now."
    CommonStatusCodes.NETWORK_ERROR ->
        "No network connection. Check your internet and try again."
    GoogleSignInStatusCodes.SIGN_IN_CANCELLED ->
        "Google sign-in was cancelled."
    CommonStatusCodes.SIGN_IN_REQUIRED ->
        "Please pick a Google account to continue."
    else ->
        e.localizedMessage ?: "Google sign-in failed (error ${e.statusCode})."
}

@Composable
fun AuthScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var accountType by remember { mutableStateOf(AccountType.FAMILY) }
    var isSignUp by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val googleSignInClient = remember(context) {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, options)
    }
    val googleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val account = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                .getResult(ApiException::class.java)
            val token = account.idToken
            if (token.isNullOrBlank()) {
                viewModel.showError("Google sign-in did not return an ID token")
            } else {
                viewModel.loginWithGoogle(token)
            }
        } catch (e: ApiException) {
            viewModel.showError(googleSignInErrorMessage(e))
        }
    }

    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) onLoginSuccess()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Shield,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = Indigo400
        )

        Spacer(Modifier.height(16.dp))

        Text(
            text = "LearnGate",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Learn to Earn Screen Time",
            fontSize = 14.sp,
            color = Slate400,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(Modifier.height(40.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (isSignUp) "Create Account" else "Welcome Back",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Indigo400,
                        unfocusedBorderColor = Slate400
                    )
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Indigo400,
                        unfocusedBorderColor = Slate400
                    )
                )

                if (isSignUp) {
                    Spacer(Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        modifier = Modifier.fillMaxWidth(),
                        isError = confirmPassword.isNotBlank() && confirmPassword != password,
                        supportingText = if (confirmPassword.isNotBlank() && confirmPassword != password) {
                            { Text("Passwords do not match") }
                        } else null,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Indigo400,
                            unfocusedBorderColor = Slate400
                        )
                    )

                    Spacer(Modifier.height(14.dp))

                    Text("Account Type", fontSize = 13.sp, color = Slate400, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AccountTypeButton(
                            label = "Individual",
                            selected = accountType == AccountType.INDIVIDUAL,
                            modifier = Modifier.weight(1f),
                            onClick = { accountType = AccountType.INDIVIDUAL }
                        )
                        AccountTypeButton(
                            label = "Family",
                            selected = accountType == AccountType.FAMILY,
                            modifier = Modifier.weight(1f),
                            onClick = { accountType = AccountType.FAMILY }
                        )
                    }
                }

                uiState.error?.let { error ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (isSignUp) viewModel.signUpWithEmail(email, password, accountType)
                        else viewModel.loginWithEmail(email, password)
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = !uiState.isLoading &&
                        email.isNotBlank() &&
                        password.length >= 6 &&
                        (!isSignUp || (confirmPassword == password && confirmPassword.length >= 6)),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo400)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(if (isSignUp) "Create Account" else "Sign In", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.size(8.dp))
                        Icon(Icons.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        viewModel.clearError()
                        googleSignInClient.signOut().addOnCompleteListener {
                            googleLauncher.launch(googleSignInClient.signInIntent)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = !uiState.isLoading
                ) {
                    Text("Continue with Google", fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            email = "test1@gmail.com"
                            password = DEMO_PASSWORD
                            viewModel.loginWithEmail(email, password)
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        enabled = !uiState.isLoading
                    ) {
                        Text("Test 1")
                    }
                    OutlinedButton(
                        onClick = {
                            email = "test2@gmail.com"
                            password = DEMO_PASSWORD
                            viewModel.loginWithEmail(email, password)
                        },
                        modifier = Modifier.weight(1f).height(46.dp),
                        enabled = !uiState.isLoading
                    ) {
                        Text("Test 2")
                    }
                }

                Spacer(Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        isSignUp = !isSignUp
                        confirmPassword = ""
                        viewModel.clearError()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isSignUp) "Already have an account? Sign In"
                        else "New here? Create Account",
                        color = Indigo300,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountTypeButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val container = if (selected) Indigo400 else MaterialTheme.colorScheme.surface
    val content = if (selected) Indigo400 else MaterialTheme.colorScheme.onSurface
    PremiumActionSurface(
        modifier = modifier.height(46.dp),
        accentColor = container,
        selected = selected,
        innerPadding = 0.dp,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(label, color = content, fontWeight = FontWeight.SemiBold)
        }
    }
}
