package app.learngate.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.learngate.data.AccountType
import app.learngate.data.LearnGateRepository
import app.learngate.data.PrefsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val prefs: PrefsManager,
    private val repo: LearnGateRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val isLoggedIn: StateFlow<Boolean> = repo.authState.stateIn(
        viewModelScope, SharingStarted.Eagerly, repo.isLoggedIn()
    )

    val isSetupDone = prefs.isSetupDone.stateIn(
        viewModelScope, SharingStarted.Eagerly, false
    )

    fun loginWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                repo.loginWithEmail(email.trim(), password)
                syncCurrentAccount()
                _uiState.value = AuthUiState(loginSuccess = true)
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.localizedMessage ?: "Login failed")
            }
        }
    }

    fun signUpWithEmail(email: String, password: String, accountType: AccountType) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                repo.signUpWithEmail(email.trim(), password)
                syncCurrentAccount()
                prefs.setAccountType(accountType)
                _uiState.value = AuthUiState(loginSuccess = true)
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.localizedMessage ?: "Sign up failed")
            }
        }
    }

    fun loginWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                repo.loginWithGoogle(idToken)
                syncCurrentAccount()
                _uiState.value = AuthUiState(loginSuccess = true)
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.localizedMessage ?: "Google sign-in failed")
            }
        }
    }

    fun reconcileCurrentSession() {
        viewModelScope.launch {
            try {
                if (repo.isLoggedIn()) syncCurrentAccount()
            } catch (_: Exception) {
                // Keep the current route stable; explicit login will surface any auth errors.
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun showError(message: String) {
        _uiState.value = AuthUiState(error = message)
    }

    private suspend fun syncCurrentAccount() {
        val account = repo.currentAccount() ?: throw IllegalStateException("No authenticated account")
        prefs.switchAuthenticatedUser(account.uid, account.email)
    }
}
