package com.wajman.bazaosob.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

sealed interface ValidationResult {
    data class Valid(val person: Person) : ValidationResult
    data class Invalid(val errors: Map<Field, String>) : ValidationResult
}

/** Czysta logika bez zależności od Androida, dzięki czemu działa w testach jednostkowych. */
object PersonValidator {

    const val MAX_NAME = 50
    const val MAX_EMAIL = 254
    const val MAX_ADDRESS = 200
    const val MAX_AGE_YEARS = 130L

    private const val REQUIRED = "To pole jest wymagane"

    // STRICT odrzuca daty, których nie ma w kalendarzu, np. 30.02.2000.
    private val dateFormat =
        DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT)

    private val nameRegex = Regex("""\p{L}[\p{L}\p{M}]*(?:(?:[ '’-]|\. ?)[\p{L}\p{M}]+)*\.?""")
    private val emailRegex =
        Regex("""[A-Za-z0-9_%+-]+(?:\.[A-Za-z0-9_%+-]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\.)+[A-Za-z]{2,}""")

    fun validate(form: PersonForm, today: LocalDate = LocalDate.now()): ValidationResult {
        val firstName = squeeze(form.firstName)
        val lastName = squeeze(form.lastName)
        val birthDate = parseDate(form.birthDate)
        val phone = normalizePhone(form.phone)
        val email = form.email.trim()
        val address = squeeze(form.address)

        val errors = buildMap {
            nameError(firstName, "Imię")?.let { put(Field.FIRST_NAME, it) }
            nameError(lastName, "Nazwisko")?.let { put(Field.LAST_NAME, it) }
            when {
                form.birthDate.isBlank() -> put(Field.BIRTH_DATE, REQUIRED)
                birthDate == null -> put(Field.BIRTH_DATE, "Podaj istniejącą datę w formacie DD.MM.RRRR")
                birthDate.isAfter(today) -> put(Field.BIRTH_DATE, "Data nie może być z przyszłości")
                birthDate.isBefore(today.minusYears(MAX_AGE_YEARS)) ->
                    put(Field.BIRTH_DATE, "Data jest zbyt odległa, sprawdź rok")
            }
            when {
                form.phone.isBlank() -> put(Field.PHONE, REQUIRED)
                phone == null -> put(Field.PHONE, "Podaj 9 cyfr albo numer z kierunkowym, np. +48 600 100 200")
            }
            when {
                email.isEmpty() -> put(Field.EMAIL, REQUIRED)
                email.length > MAX_EMAIL || !emailRegex.matches(email) ->
                    put(Field.EMAIL, "Podaj poprawny adres, np. jan@example.com")
            }
            when {
                address.isEmpty() -> put(Field.ADDRESS, REQUIRED)
                address.length > MAX_ADDRESS -> put(Field.ADDRESS, "Maksymalnie $MAX_ADDRESS znaków")
                address.length < 5 || address.none { it.isLetter() } ->
                    put(Field.ADDRESS, "Podaj pełny adres, np. ul. Długa 5, Wrocław")
            }
        }

        if (errors.isNotEmpty() || birthDate == null || phone == null) {
            return ValidationResult.Invalid(errors)
        }
        return ValidationResult.Valid(
            Person(
                firstName = firstName,
                lastName = lastName,
                birthDate = birthDate,
                phone = phone,
                email = email,
                address = address,
            ),
        )
    }

    /** Przyjmuje 01.02.2000, 1-2-2000, 1/2/2000 oraz 01022000. */
    fun parseDate(text: String): LocalDate? {
        val parts = text.trim().split('.', '-', '/', ' ').filter { it.isNotEmpty() }
        val digits = parts.singleOrNull()?.takeIf { it.length == 8 }
        val normalized = when {
            digits != null -> "${digits.take(2)}.${digits.substring(2, 4)}.${digits.drop(4)}"
            parts.size == 3 -> "${parts[0].padStart(2, '0')}.${parts[1].padStart(2, '0')}.${parts[2]}"
            else -> return null
        }
        return try {
            LocalDate.parse(normalized, dateFormat)
        } catch (_: DateTimeParseException) {
            null
        }
    }

    fun formatDate(date: LocalDate): String = date.format(dateFormat)

    /** Zwraca numer bez spacji i myślników albo null, gdy numer jest błędny. */
    fun normalizePhone(text: String): String? {
        var phone = text.filterNot { it.isWhitespace() || it in "-()" }
        if (phone.startsWith("00")) phone = "+" + phone.drop(2)
        val valid = when {
            phone.startsWith("+48") -> Regex("""\+48[0-9]{9}""").matches(phone)
            phone.startsWith("+") -> Regex("""\+[1-9][0-9]{7,14}""").matches(phone)
            else -> Regex("""[1-9][0-9]{8}""").matches(phone)
        }
        return phone.takeIf { valid }
    }

    private fun nameError(name: String, label: String): String? = when {
        name.isEmpty() -> REQUIRED
        name.length > MAX_NAME -> "Maksymalnie $MAX_NAME znaków"
        !nameRegex.matches(name) -> "$label może zawierać tylko litery, spację, myślnik i apostrof"
        else -> null
    }

    private fun squeeze(text: String): String = text.trim().replace(Regex("""\s+"""), " ")
}
