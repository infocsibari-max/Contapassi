package com.example.util

import com.example.model.ContactType
import com.example.model.RubricaContact
import com.example.model.UserProfile
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

data class ContactImportResult(
    val imported: List<RubricaContact>,
    val skippedDuplicates: Int,
    val totalRead: Int
)

object ContactImportParser {

    fun normalizePhone(phone: String): String {
        val digits = phone.filter { it.isDigit() }
        return when {
            digits.startsWith("0039") && digits.length > 6 -> digits.removePrefix("0039")
            digits.startsWith("39") && digits.length >= 11 -> digits.removePrefix("39")
            else -> digits
        }
    }

    fun decodeBytesSmart(bytes: ByteArray): String {
        val utf8 = String(bytes, StandardCharsets.UTF_8)
        return if (utf8.contains('\uFFFD')) {
            String(bytes, Charset.forName("windows-1252"))
        } else {
            utf8
        }
    }

    fun parseAuto(
        rawText: String,
        fileName: String?,
        existingContacts: List<RubricaContact>
    ): ContactImportResult {
        val trimmed = rawText.trim()
        return if (fileName?.endsWith(".vcf", ignoreCase = true) == true ||
            trimmed.contains("BEGIN:VCARD", ignoreCase = true)
        ) {
            parseVCard(trimmed, existingContacts)
        } else {
            parseCsv(trimmed, existingContacts)
        }
    }

    fun parseCsv(
        rawText: String,
        existingContacts: List<RubricaContact>
    ): ContactImportResult {
        val rows = parseRfc4180Csv(rawText)
        if (rows.size < 2) return ContactImportResult(emptyList(), 0, 0)

        val headers = rows.first().map { it.trim() }
        val existingPhones = existingContacts.flatMap {
            listOf(normalizePhone(it.telefono), normalizePhone(it.telefono2))
        }.filter { it.length >= 6 }.toMutableSet()
        val existingEmails = existingContacts.map { it.email.trim().lowercase() }
            .filter { it.isNotBlank() }.toMutableSet()

        val imported = mutableListOf<RubricaContact>()
        var duplicates = 0

        for (rowIdx in 1 until rows.size) {
            val row = rows[rowIdx]
            if (row.all { it.isBlank() }) continue

            var firstName = ""
            var lastName = ""
            var fullName = ""
            var phone1 = ""
            var phone2 = ""
            var email = ""
            var address = ""
            var birthday = ""
            var org = ""
            var notes = ""
            val extras = mutableListOf<String>()

            headers.forEachIndexed { colIdx, header ->
                val value = row.getOrNull(colIdx)?.trim().orEmpty()
                if (value.isBlank()) return@forEachIndexed
                val h = header.lowercase()
                when {
                    h in listOf("first name", "given name", "nome") -> firstName = value
                    h in listOf("last name", "family name", "cognome") -> lastName = value
                    h in listOf("name", "full name", "nome completo", "display name") -> fullName = value
                    h.contains("phone 1") || h == "phone" || h == "telefono" || h.contains("mobile") || h.contains("cell") -> {
                        if (phone1.isBlank()) phone1 = value else if (phone2.isBlank()) phone2 = value else extras.add("$header: $value")
                    }
                    h.contains("phone 2") || h.contains("home phone") || h.contains("work phone") || h == "telefono 2" -> {
                        if (phone2.isBlank()) phone2 = value else if (phone1.isBlank()) phone1 = value else extras.add("$header: $value")
                    }
                    h.contains("e-mail") || h.contains("email") -> {
                        if (email.isBlank()) email = value else extras.add("$header: $value")
                    }
                    h.contains("address") || h.contains("indirizzo") || h.contains("street") -> {
                        address = if (address.isBlank()) value else "$address, $value"
                    }
                    h.contains("birthday") || h.contains("nascita") -> birthday = value
                    h.contains("organization") || h.contains("company") || h.contains("azienda") -> org = value
                    h.contains("notes") || h == "note" -> notes = value
                    else -> extras.add("$header: $value")
                }
            }

            if (firstName.isBlank() && lastName.isBlank() && fullName.isNotBlank()) {
                val parts = fullName.split(Regex("\\s+"), limit = 2)
                firstName = parts.getOrNull(0).orEmpty()
                lastName = parts.getOrNull(1).orEmpty()
            }
            if (firstName.isBlank() && org.isNotBlank()) {
                firstName = org
            }
            if (firstName.isBlank()) {
                firstName = email.substringBefore('@').ifBlank { phone1 }.ifBlank { "Contatto" }
            }

            val normP1 = normalizePhone(phone1)
            val normP2 = normalizePhone(phone2)
            val normEmail = email.trim().lowercase()

            val isDuplicate = (normP1.length >= 6 && existingPhones.contains(normP1)) ||
                (normP2.length >= 6 && existingPhones.contains(normP2)) ||
                (normEmail.isNotBlank() && existingEmails.contains(normEmail))

            if (isDuplicate) {
                duplicates++
                continue
            }

            if (normP1.length >= 6) existingPhones.add(normP1)
            if (normP2.length >= 6) existingPhones.add(normP2)
            if (normEmail.isNotBlank()) existingEmails.add(normEmail)

            val needsCompletion = (phone1.isBlank() && email.isBlank()) || lastName.isBlank()
            imported.add(
                RubricaContact(
                    nome = firstName.take(80),
                    cognome = lastName.take(80),
                    tipo = if (org.isNotBlank() && lastName.isBlank()) ContactType.COMPANY.key else ContactType.PERSON.key,
                    telefono = phone1.take(40),
                    telefono2 = phone2.take(40),
                    email = email.take(120),
                    indirizzo = address.take(200),
                    silos = "In Transito",
                    inTransito = true,
                    daCompletare = needsCompletion,
                    dataNascita = birthday.take(20),
                    note = notes.take(1000),
                    altriCampi = extras.joinToString(" | ").take(500)
                )
            )
        }

        return ContactImportResult(
            imported = imported,
            skippedDuplicates = duplicates,
            totalRead = rows.size - 1
        )
    }

    fun parseVCard(
        rawText: String,
        existingContacts: List<RubricaContact>
    ): ContactImportResult {
        val unfolded = rawText.replace("\r\n ", "").replace("\r\n\t", "").replace("\n ", "").replace("\n\t", "")
        val blocks = unfolded.split(Regex("BEGIN:VCARD", RegexOption.IGNORE_CASE))
            .drop(1)

        val existingPhones = existingContacts.flatMap {
            listOf(normalizePhone(it.telefono), normalizePhone(it.telefono2))
        }.filter { it.length >= 6 }.toMutableSet()
        val existingEmails = existingContacts.map { it.email.trim().lowercase() }
            .filter { it.isNotBlank() }.toMutableSet()

        val imported = mutableListOf<RubricaContact>()
        var duplicates = 0

        for (block in blocks) {
            val lines = block.lines().map { it.trim() }.filter { it.isNotBlank() && !it.equals("END:VCARD", true) }
            var fn = ""
            var firstName = ""
            var lastName = ""
            var phone1 = ""
            var phone2 = ""
            var email = ""
            var address = ""
            var bday = ""
            var org = ""
            var note = ""

            for (line in lines) {
                val colonIdx = line.indexOf(':')
                if (colonIdx <= 0) continue
                val keyPart = line.substring(0, colonIdx).uppercase()
                val value = line.substring(colonIdx + 1).trim()
                val keyBase = keyPart.substringBefore(';')

                when (keyBase) {
                    "FN" -> fn = value
                    "N" -> {
                        val parts = value.split(';')
                        lastName = parts.getOrNull(0).orEmpty()
                        firstName = parts.getOrNull(1).orEmpty()
                    }
                    "TEL" -> {
                        if (phone1.isBlank()) phone1 = value else if (phone2.isBlank()) phone2 = value
                    }
                    "EMAIL" -> if (email.isBlank()) email = value
                    "ADR" -> {
                        val cleaned = value.split(';').filter { it.isNotBlank() }.joinToString(", ")
                        if (address.isBlank()) address = cleaned
                    }
                    "BDAY" -> bday = value.take(10)
                    "ORG" -> org = value.replace(';', ' ').trim()
                    "NOTE" -> note = value
                }
            }

            if (firstName.isBlank() && fn.isNotBlank()) {
                val parts = fn.split(Regex("\\s+"), limit = 2)
                firstName = parts.getOrNull(0).orEmpty()
                if (lastName.isBlank()) lastName = parts.getOrNull(1).orEmpty()
            }
            if (firstName.isBlank()) firstName = org.ifBlank { phone1 }.ifBlank { "Contatto" }

            val normP1 = normalizePhone(phone1)
            val normP2 = normalizePhone(phone2)
            val normEmail = email.trim().lowercase()

            val isDuplicate = (normP1.length >= 6 && existingPhones.contains(normP1)) ||
                (normP2.length >= 6 && existingPhones.contains(normP2)) ||
                (normEmail.isNotBlank() && existingEmails.contains(normEmail))

            if (isDuplicate) {
                duplicates++
                continue
            }
            if (normP1.length >= 6) existingPhones.add(normP1)
            if (normP2.length >= 6) existingPhones.add(normP2)
            if (normEmail.isNotBlank()) existingEmails.add(normEmail)

            imported.add(
                RubricaContact(
                    nome = firstName.take(80),
                    cognome = lastName.take(80),
                    tipo = if (org.isNotBlank() && lastName.isBlank()) ContactType.COMPANY.key else ContactType.PERSON.key,
                    telefono = phone1.take(40),
                    telefono2 = phone2.take(40),
                    email = email.take(120),
                    indirizzo = address.take(200),
                    silos = "In Transito",
                    inTransito = true,
                    daCompletare = phone1.isBlank() && email.isBlank(),
                    dataNascita = bday.take(20),
                    note = note.take(1000)
                )
            )
        }

        return ContactImportResult(imported, duplicates, blocks.size)
    }

    private fun parseRfc4180Csv(text: String): List<List<String>> {
        val firstLine = text.lineSequence().firstOrNull().orEmpty()
        val commaCount = firstLine.count { it == ',' }
        val semiCount = firstLine.count { it == ';' }
        val delimiter = if (semiCount > commaCount) ';' else ','

        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < text.length && text[i + 1] == '"') {
                            field.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        field.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == delimiter -> {
                    currentRow.add(field.toString())
                    field.clear()
                }
                ch == '\r' || ch == '\n' -> {
                    if (ch == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    currentRow.add(field.toString())
                    field.clear()
                    rows.add(currentRow.toList())
                    currentRow.clear()
                }
                else -> field.append(ch)
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            rows.add(currentRow.toList())
        }
        return rows
    }

    fun buildVCardString(profile: UserProfile): String {
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCARD")
        sb.appendLine("VERSION:3.0")
        sb.appendLine("N:${profile.cognome};${profile.nome};;;")
        sb.appendLine("FN:${profile.fullName.ifBlank { "Persona Organizer" }}")
        if (profile.telefono.isNotBlank()) sb.appendLine("TEL;TYPE=CELL:${profile.telefono}")
        if (profile.telefono2.isNotBlank()) sb.appendLine("TEL;TYPE=WORK:${profile.telefono2}")
        if (profile.email.isNotBlank()) sb.appendLine("EMAIL;TYPE=INTERNET:${profile.email}")
        if (profile.email2.isNotBlank()) sb.appendLine("EMAIL;TYPE=WORK:${profile.email2}")
        val addr = listOf(profile.indirizzo, profile.citta, profile.cap).filter { it.isNotBlank() }.joinToString(", ")
        if (addr.isNotBlank()) sb.appendLine("ADR;TYPE=HOME:;;${profile.indirizzo};${profile.citta};;${profile.cap};")
        if (profile.sitoWeb.isNotBlank()) sb.appendLine("URL:${profile.sitoWeb}")
        if (profile.showCfOnCard && profile.codiceFiscale.isNotBlank()) {
            sb.appendLine("NOTE:CF ${profile.codiceFiscale}")
        }
        sb.appendLine("END:VCARD")
        return sb.toString()
    }
}
