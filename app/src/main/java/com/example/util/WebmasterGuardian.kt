package com.example.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.time.LocalTime
import java.time.format.DateTimeFormatter

data class GuardianLogEntry(
    val timestamp: String,
    val level: String,
    val source: String,
    val message: String
)

object WebmasterGuardian {
    private const val SALT = "PO_GB_2026_SALT_#"
    // Default Webmaster PIN: 2026
    private val defaultPinHash = sha256("2026")
    private var overridePinHash: String? = null

    private val _logs = MutableStateFlow<List<GuardianLogEntry>>(
        listOf(
            GuardianLogEntry(
                timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                level = "INFO",
                source = "Guardian",
                message = "Persona Organizer Guardian initialized • Developer: Giovanni Burdi © 2026"
            )
        )
    )
    val logs: StateFlow<List<GuardianLogEntry>> = _logs.asStateFlow()

    fun sha256(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((SALT + pin).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(pin: String, customPinHash: String? = null): Boolean {
        val target = customPinHash?.takeIf { it.isNotBlank() } ?: overridePinHash ?: defaultPinHash
        return sha256(pin.trim()) == target
    }

    fun updatePin(newPin: String) {
        if (newPin.trim().length >= 4) {
            overridePinHash = sha256(newPin.trim())
            log("INFO", "Guardian", "Webmaster PIN updated")
        }
    }

    fun log(level: String, source: String, message: String) {
        val entry = GuardianLogEntry(
            timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
            level = level,
            source = source,
            message = message.take(300)
        )
        _logs.value = (listOf(entry) + _logs.value).take(60)
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }
}
