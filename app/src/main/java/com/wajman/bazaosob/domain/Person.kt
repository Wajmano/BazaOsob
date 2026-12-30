package com.wajman.bazaosob.domain

import java.time.LocalDate

data class Person(
    val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val phone: String,
    val email: String,
    val address: String,
) {
    val fullName: String get() = "$firstName $lastName"
}

/** Surowe teksty z formularza, dokładnie tak, jak wpisał je użytkownik. */
data class PersonForm(
    val firstName: String = "",
    val lastName: String = "",
    val birthDate: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
) {
    val isEmpty: Boolean
        get() = listOf(firstName, lastName, birthDate, phone, email, address).all { it.isBlank() }
}

enum class Field { FIRST_NAME, LAST_NAME, BIRTH_DATE, PHONE, EMAIL, ADDRESS }
