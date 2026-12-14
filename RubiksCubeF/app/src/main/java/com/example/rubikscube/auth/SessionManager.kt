package com.example.rubikscube.auth

import android.content.Context
import com.example.rubikscube.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

sealed interface SessionState {
    data object Loading : SessionState
    data object SignedOut : SessionState
    data class SignedIn(val username: String, val role: String) : SessionState
}

class SessionExpiredException : Exception("Session expired")

class SessionManager private constructor(context: Context) {

    companion object {
        @Volatile private var INSTANCE: SessionManager? = null
        fun get(context: Context): SessionManager =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also { INSTANCE = it }
            }
    }

    private val tokenStorage = TokenStorage(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val refreshMutex = Mutex()

    private val baseUrl = BuildConfig.API_BASE_URL
    private val registrationPath = "/api/auth/registration"
    private val loginPath = "/api/auth/login"
    private val refreshPath = "/api/auth/update"      // TODO: Confirm with Backend-2
    private val logoutPath = "/api/auth/logout"

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    // Bumped on every successful save, so an in-flight restore can detect
    // that a login won the race and abort before overwriting fresh tokens.
    private var sessionGeneration: Int = 0

    init {
        scope.launch { restoreInternal() }
    }

    suspend fun register(name: String, email: String, password: String) {
        val body = JSONObject().apply {
            put("name", name)
            put("email", email)
            put("password", password)
        }
        val result = withContext(Dispatchers.IO) { authRequest(registrationPath, body) }
        saveSession(result)
    }

    suspend fun login(username: String, password: String) {
        val body = JSONObject().apply {
            put("username", username)
            put("password", password)
        }
        val result = withContext(Dispatchers.IO) { authRequest(loginPath, body) }
        saveSession(result)
    }

    suspend fun logout() {
        val refreshToken = safeGetRefreshToken()
        try {
            if (!refreshToken.isNullOrBlank()) {
                withContext(Dispatchers.IO) {
                    authRequest(
                        logoutPath,
                        JSONObject().put("refreshToken", refreshToken),
                        expectToken = false
                    )
                }
            }
        } catch (_: Exception) {
            // Local logout must succeed regardless of network state.
        } finally {
            tokenStorage.clearTokens()
            _state.value = SessionState.SignedOut
        }
    }

    suspend fun retryRestore() {
        _state.value = SessionState.Loading
        restoreInternal()
    }

    /**
     * Execute an authenticated request. On 401, refreshes the token once
     * (concurrent callers share a single refresh via [refreshMutex]) and retries.
     * Throws [SessionExpiredException] if the session can no longer be recovered.
     */
    suspend fun <T> authenticated(
        path: String,
        method: String = "GET",
        body: JSONObject? = null,
        parse: (responseText: String, status: Int) -> T
    ): T {
        val staleAccess = requireAccessToken()

        val first = withContext(Dispatchers.IO) {
            executeAuthenticated(staleAccess, path, method, body, parse)
        }
        if (first != null) return first

        val refreshed = refreshMutex.withLock { tryRefresh(staleAccess) }
        if (!refreshed) {
            tokenStorage.clearTokens()
            _state.value = SessionState.SignedOut
            throw SessionExpiredException()
        }

        val freshAccess = requireAccessToken()
        return withContext(Dispatchers.IO) {
            executeAuthenticated(freshAccess, path, method, body, parse)
        } ?: run {
            tokenStorage.clearTokens()
            _state.value = SessionState.SignedOut
            throw SessionExpiredException()
        }
    }

    // --- internals ---------------------------------------------------------

    private suspend fun restoreInternal() {
        val myGen = sessionGeneration

        val refreshToken = safeGetRefreshToken()
        if (refreshToken.isNullOrBlank()) {
            if (sessionGeneration == myGen) _state.value = SessionState.SignedOut
            return
        }

        try {
            val result = withContext(Dispatchers.IO) {
                authRequest(
                    refreshPath,
                    JSONObject().put("refreshToken", refreshToken),
                    fallbackRefreshToken = refreshToken
                )
            }
            if (sessionGeneration != myGen) return   // login won the race
            saveSession(result)
        } catch (e: ApiException) {
            if (sessionGeneration != myGen) return
            if (e.statusCode == 401) tokenStorage.clearTokens()
            _state.value = SessionState.SignedOut
        } catch (_: Exception) {
            // Network / decryption error — keep tokens, surface as signed out.
            if (sessionGeneration == myGen) _state.value = SessionState.SignedOut
        }
    }

    private suspend fun tryRefresh(staleAccessToken: String): Boolean {
        // Another coroutine may have already refreshed while we waited on the mutex.
        val current = try { tokenStorage.getAccessToken() } catch (_: Exception) { null }
        if (current != null && current != staleAccessToken) return true

        val refreshToken = safeGetRefreshToken() ?: return false

        return try {
            val result = withContext(Dispatchers.IO) {
                authRequest(
                    refreshPath,
                    JSONObject().put("refreshToken", refreshToken),
                    fallbackRefreshToken = refreshToken
                )
            }
            saveSession(result)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun saveSession(result: AuthResult) {
        sessionGeneration++
        tokenStorage.saveTokens(result.accessToken, result.refreshToken)
        _state.value = SessionState.SignedIn(result.username, result.role)
    }

    private fun requireAccessToken(): String =
        try { tokenStorage.getAccessToken() } catch (_: Exception) { null }
            ?: throw SessionExpiredException()

    private fun safeGetRefreshToken(): String? =
        try { tokenStorage.getRefreshToken() } catch (_: Exception) { null }

    private fun <T> executeAuthenticated(
        accessToken: String,
        path: String,
        method: String,
        body: JSONObject?,
        parse: (String, Int) -> T
    ): T? {
        val connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        try {
            if (body != null) {
                connection.outputStream.use {
                    it.write(body.toString().toByteArray(Charsets.UTF_8))
                }
            }
            val status = connection.responseCode
            if (status == 401) return null
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw ApiException(status, extractError(text))
            return parse(text, status)
        } finally {
            connection.disconnect()
        }
    }

    private fun authRequest(
        path: String,
        body: JSONObject,
        expectToken: Boolean = true,
        fallbackRefreshToken: String? = null
    ): AuthResult {
        val connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
            // TODO: Confirm POST verbs with Backend-2.
            requestMethod = "POST"
            connectTimeout = 15_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        try {
            connection.outputStream.use {
                it.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw ApiException(status, extractError(text))
            if (!expectToken) return AuthResult("", "", "", "")

            val json = JSONObject(text)
            val accessToken = json.optString("accessToken").takeIf { it.isNotBlank() }
                ?: throw Exception("Server response missing accessToken")
            val refreshToken = json.optString("refreshToken").takeIf { it.isNotBlank() }
                ?: fallbackRefreshToken
                ?: throw Exception("Server response missing refreshToken")
            val username = json.optString("username").takeIf { it.isNotBlank() }
                ?: (state.value as? SessionState.SignedIn)?.username
                ?: ""
            val role = json.optString("role").takeIf { it.isNotBlank() }
                ?: (state.value as? SessionState.SignedIn)?.role
                ?: "User"
            return AuthResult(username, role, accessToken, refreshToken)
        } finally {
            connection.disconnect()
        }
    }

    private fun extractError(responseText: String): String =
        try {
            JSONObject(responseText).optString("error").takeIf { it.isNotBlank() }
                ?: responseText.take(200)
        } catch (_: Exception) {
            responseText.take(200)
        }

    private data class AuthResult(
        val username: String,
        val role: String,
        val accessToken: String,
        val refreshToken: String
    )

    private class ApiException(val statusCode: Int, message: String) : Exception(message)
}