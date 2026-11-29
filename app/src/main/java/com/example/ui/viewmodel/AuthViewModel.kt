package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.KlsRepository
import com.example.model.AppUser
import com.example.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val user: AppUser) : AuthSessionState
}

class AuthViewModel(private val repository: KlsRepository) : ViewModel() {

    val sessionState: StateFlow<AuthSessionState> = repository.currentUserFlow
        .map { user ->
            if (user == null) AuthSessionState.Unauthenticated
            else AuthSessionState.Authenticated(user)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AuthSessionState.Loading
        )

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureDefaultAccounts()
        }
    }

    fun clearMessage() {
        _authMessage.value = null
    }

    fun quickSignIn(role: UserRole) {
        viewModelScope.launch {
            _isBusy.value = true
            _authMessage.value = null
            repository.quickSignIn(role)
                .onFailure { _authMessage.value = it.localizedMessage ?: "Sign-in failed" }
            _isBusy.value = false
        }
    }

    fun signInWithGoogleEmail(email: String, displayName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _authMessage.value = null
            repository.signInWithGoogleIdentity(email, displayName)
                .onFailure { _authMessage.value = it.localizedMessage ?: "Google sign-in failed" }
            _isBusy.value = false
        }
    }

    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _authMessage.value = null
            repository.signInWithEmail(email, password)
                .onFailure { _authMessage.value = it.localizedMessage ?: "Sign-in failed" }
            _isBusy.value = false
        }
    }

    fun signUpWithEmail(displayName: String, email: String, password: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _authMessage.value = null
            repository.signUpWithEmail(displayName, email, password)
                .onFailure { _authMessage.value = it.localizedMessage ?: "Sign-up failed" }
            _isBusy.value = false
        }
    }

    fun sendPasswordResetInfo(email: String) {
        val clean = email.trim()
        _authMessage.value = if (clean.isBlank()) {
            "Enter your email above first, or use a quick KLS team account."
        } else {
            "Password reset is managed locally in offline mode. Use Sign Up with a new email or contact your KLS Admin."
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
        }
    }

    class Factory(private val repository: KlsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
