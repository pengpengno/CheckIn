package com.github.peng.checkin;

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message :String) : LoginState()
}

class LoginViewModel(private val context: Context) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

//    val savedUsers = MutableStateFlow<List<UserCredentials>>(emptyList())
    val savedUsers = MutableStateFlow<UserCredentials>(UserCredentials("", "", "elsbiz"))


    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences("credentials", Context.MODE_PRIVATE)
    }

    fun getUname(): String? {
        return prefs.getString("userName", "empty")
    }

    fun login(username: String, password: String, companyCode: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val response = loginApi(LoginRequest(username, password, companyCode))
                saveCredentials(username, password, companyCode, response.content.token)
                _loginState.value = LoginState.Success
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.localizedMessage ?: "未知错误")
            }
        }
    }

//    fun getSavedUser() :UserCredentials? {
//
//
//        val username = prefs.getString("username", null)
//        val password = prefs.getString("password", null)
//        val companyCode = prefs.getString("companyCode", null)
//
//
//        if (!username.isNullOrEmpty() && !password.isNullOrEmpty() && !companyCode.isNullOrEmpty()) {
//            login(username, password, companyCode)
//        }
//
//        return savedUsers.value
//    }
//    fun loadSavedUsers() {
//        viewModelScope.launch {
//            savedUsers.value = credentialStore.getAllUsers()
//        }
//    }

    fun autoLoginIfPossible() {
//        val allusers = prefs.getString("saveUsers",null)
//        val  alluser = Json.decodeFromString<MutableList<UserCredentials>>(allusers!!)
//        alluser.add()
        val username = prefs.getString("username", null)
        val password = prefs.getString("password", null)
        val companyCode = prefs.getString("companyCode", null)

        if (!username.isNullOrEmpty() && !password.isNullOrEmpty() && !companyCode.isNullOrEmpty()) {
            login(username, password, companyCode)
        }
    }

    private fun saveCredentials(username: String, password: String, companyCode: String, token: String) {
        prefs.edit().apply {
            putString("username", username)
            putString("password", password)
            putString("companyCode", companyCode)
            putString("token", token)
            apply()
        }
    }

    fun getToken(): String? {
        return prefs.getString("token", null)
    }

    fun getSavedUsername(): String? {
        return prefs.getString("username", "")
    }

    fun logout() {
        prefs.edit().clear().apply()
        _loginState.value = LoginState.Idle
    }
}
data class UserCredentials(
    val username: String,
    val password: String,
    val companyCode: String,
    val token: String = ""
)