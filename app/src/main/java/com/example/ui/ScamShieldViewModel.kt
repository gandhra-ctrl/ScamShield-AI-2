package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.MessageAnalysisResult
import com.example.domain.MessageChecker
import com.example.domain.SessionRecord
import com.example.domain.ThreatCategory
import com.example.domain.UrlAnalysisResult
import com.example.domain.UrlChecker
import com.example.domain.UrlThreatCategory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination(val label: String) {
    HOME("Home"),
    MESSAGE_SCANNER("Messages"),
    URL_SCANNER("URLs"),
    DASHBOARD("Dashboard"),
    AWARENESS("Awareness"),
    ABOUT("About")
}

data class ScamShieldUiState(
    val currentDestination: AppDestination = AppDestination.HOME,
    val navigationBackStack: List<AppDestination> = emptyList(),
    // Message scanner state
    val messageInput: String = "",
    val messageError: String? = null,
    val isAnalyzingMessage: Boolean = false,
    val currentMessageResult: MessageAnalysisResult? = null,
    // URL scanner state
    val urlInput: String = "",
    val urlError: String? = null,
    val isAnalyzingUrl: Boolean = false,
    val currentUrlResult: UrlAnalysisResult? = null,
    // Session-only threat-category statistics (counted strictly once per submission by PRIMARY category)
    val totalMessagesAnalyzed: Int = 0,
    val totalUrlsAnalyzed: Int = 0,
    val totalThreatsDetected: Int = 0,
    val phishingCount: Int = 0,
    val financialFraudCount: Int = 0,
    val otpTheftCount: Int = 0,
    val upiScamCount: Int = 0,
    val fakeJobScamCount: Int = 0,
    val legitimateCount: Int = 0,
    val categoryBreakdown: Map<String, Int> = emptyMap(),
    val recentRecords: List<SessionRecord> = emptyList(),
    // Awareness expansion
    val expandedAwarenessId: String? = "phishing"
)

class ScamShieldViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ScamShieldUiState())
    val uiState: StateFlow<ScamShieldUiState> = _uiState.asStateFlow()

    fun navigateTo(destination: AppDestination) {
        _uiState.update { state ->
            if (state.currentDestination == destination) {
                state
            } else {
                val updatedStack = when (destination) {
                    AppDestination.HOME -> emptyList()
                    else -> (state.navigationBackStack + state.currentDestination).takeLast(6)
                }
                state.copy(
                    currentDestination = destination,
                    navigationBackStack = updatedStack
                )
            }
        }
    }

    fun navigateBack(): Boolean {
        val currentState = _uiState.value
        return when {
            currentState.navigationBackStack.isNotEmpty() -> {
                val previous = currentState.navigationBackStack.last()
                _uiState.update {
                    it.copy(
                        currentDestination = previous,
                        navigationBackStack = it.navigationBackStack.dropLast(1)
                    )
                }
                true
            }
            currentState.currentDestination != AppDestination.HOME -> {
                _uiState.update { it.copy(currentDestination = AppDestination.HOME) }
                true
            }
            else -> false
        }
    }

    fun updateMessageInput(text: String) {
        _uiState.update {
            it.copy(
                messageInput = text.take(MessageChecker.MAX_INPUT_LENGTH),
                messageError = null
            )
        }
    }

    fun clearMessageInput() {
        _uiState.update {
            it.copy(
                messageInput = "",
                messageError = null,
                currentMessageResult = null
            )
        }
    }

    fun loadSampleMessage(content: String) {
        _uiState.update {
            it.copy(
                messageInput = content,
                messageError = null
            )
        }
    }

    fun analyzeMessage() {
        val raw = _uiState.value.messageInput.trim()
        if (raw.isEmpty()) {
            _uiState.update {
                it.copy(messageError = "Please paste or enter a message to analyze.")
            }
            return
        }
        if (_uiState.value.isAnalyzingMessage) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingMessage = true, messageError = null) }
            delay(240L)
            val result = MessageChecker.analyze(raw)
            val record = SessionRecord.MessageRecord(result)
            val primary = result.primaryCategory

            _uiState.update { state ->
                val updatedMap = state.categoryBreakdown.toMutableMap().apply {
                    val key = primary.shortLabel
                    put(key, (get(key) ?: 0) + 1)
                }
                state.copy(
                    isAnalyzingMessage = false,
                    currentMessageResult = result,
                    totalMessagesAnalyzed = state.totalMessagesAnalyzed + 1,
                    totalThreatsDetected = state.totalThreatsDetected + if (primary.isThreat) 1 else 0,
                    phishingCount = state.phishingCount + if (primary == ThreatCategory.PHISHING) 1 else 0,
                    financialFraudCount = state.financialFraudCount + if (primary == ThreatCategory.FINANCIAL_FRAUD) 1 else 0,
                    otpTheftCount = state.otpTheftCount + if (primary == ThreatCategory.OTP_THEFT) 1 else 0,
                    upiScamCount = state.upiScamCount + if (primary == ThreatCategory.UPI_PAYMENT_SCAM) 1 else 0,
                    fakeJobScamCount = state.fakeJobScamCount + if (primary == ThreatCategory.FAKE_JOB_SCAM) 1 else 0,
                    legitimateCount = state.legitimateCount + if (primary == ThreatCategory.LEGITIMATE) 1 else 0,
                    categoryBreakdown = updatedMap,
                    recentRecords = (listOf(record) + state.recentRecords).take(30)
                )
            }
        }
    }

    fun updateUrlInput(text: String) {
        _uiState.update {
            it.copy(
                urlInput = text.take(UrlChecker.MAX_URL_LENGTH),
                urlError = null
            )
        }
    }

    fun clearUrlInput() {
        _uiState.update {
            it.copy(
                urlInput = "",
                urlError = null,
                currentUrlResult = null
            )
        }
    }

    fun loadSampleUrl(url: String) {
        _uiState.update {
            it.copy(
                urlInput = url,
                urlError = null
            )
        }
    }

    fun analyzeUrl() {
        val raw = _uiState.value.urlInput.trim()
        if (raw.isEmpty()) {
            _uiState.update {
                it.copy(urlError = "Please enter a URL to inspect locally.")
            }
            return
        }
        if (raw.contains(" ") && !raw.contains("://")) {
            _uiState.update {
                it.copy(urlError = "URLs should not contain spaces. Check the link format.")
            }
            return
        }
        if (_uiState.value.isAnalyzingUrl) return

        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingUrl = true, urlError = null) }
            delay(220L)
            val result = UrlChecker.analyze(raw)
            val record = SessionRecord.UrlRecord(result)
            val primary = result.primaryCategory

            _uiState.update { state ->
                val updatedMap = state.categoryBreakdown.toMutableMap().apply {
                    val key = primary.shortLabel
                    put(key, (get(key) ?: 0) + 1)
                }
                val isPhishingUrl = primary == UrlThreatCategory.PHISHING_WEBSITE ||
                    primary == UrlThreatCategory.BANKING_PHISHING ||
                    primary == UrlThreatCategory.FAKE_LOGIN_PAGE
                state.copy(
                    isAnalyzingUrl = false,
                    currentUrlResult = result,
                    totalUrlsAnalyzed = state.totalUrlsAnalyzed + 1,
                    totalThreatsDetected = state.totalThreatsDetected + if (primary.isThreat) 1 else 0,
                    phishingCount = state.phishingCount + if (isPhishingUrl) 1 else 0,
                    legitimateCount = state.legitimateCount + if (primary == UrlThreatCategory.LEGITIMATE_LOOKING) 1 else 0,
                    categoryBreakdown = updatedMap,
                    recentRecords = (listOf(record) + state.recentRecords).take(30)
                )
            }
        }
    }

    fun openRecord(record: SessionRecord) {
        when (record) {
            is SessionRecord.MessageRecord -> {
                _uiState.update {
                    it.copy(
                        messageInput = record.result.originalText,
                        currentMessageResult = record.result,
                        messageError = null,
                        navigationBackStack = (it.navigationBackStack + it.currentDestination).takeLast(6),
                        currentDestination = AppDestination.MESSAGE_SCANNER
                    )
                }
            }
            is SessionRecord.UrlRecord -> {
                _uiState.update {
                    it.copy(
                        urlInput = record.result.submittedUrl,
                        currentUrlResult = record.result,
                        urlError = null,
                        navigationBackStack = (it.navigationBackStack + it.currentDestination).takeLast(6),
                        currentDestination = AppDestination.URL_SCANNER
                    )
                }
            }
        }
    }

    fun clearSessionStats() {
        _uiState.update {
            it.copy(
                totalMessagesAnalyzed = 0,
                totalUrlsAnalyzed = 0,
                totalThreatsDetected = 0,
                phishingCount = 0,
                financialFraudCount = 0,
                otpTheftCount = 0,
                upiScamCount = 0,
                fakeJobScamCount = 0,
                legitimateCount = 0,
                categoryBreakdown = emptyMap(),
                recentRecords = emptyList()
            )
        }
    }

    fun toggleAwarenessCategory(categoryId: String) {
        _uiState.update {
            it.copy(
                expandedAwarenessId = if (it.expandedAwarenessId == categoryId) null else categoryId
            )
        }
    }
}
