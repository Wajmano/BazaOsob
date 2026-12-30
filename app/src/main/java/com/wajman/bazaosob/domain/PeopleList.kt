package com.wajman.bazaosob.domain

import java.text.Collator
import java.text.Normalizer
import java.util.Locale

/** Sortowanie po nazwisku i imieniu według polskiego alfabetu (Ł po L, Ż na końcu). */
fun sortPeople(people: List<Person>): List<Person> {
    val collator = Collator.getInstance(Locale("pl", "PL"))
    return people.sortedWith(
        Comparator<Person> { a, b -> collator.compare(a.lastName, b.lastName) }
            .thenComparing { a, b -> collator.compare(a.firstName, b.firstName) }
            .thenBy { it.id },
    )
}

/** Szukanie nie zwraca uwagi na wielkość liter ani polskie znaki. Każde słowo musi pasować. */
fun filterPeople(people: List<Person>, query: String): List<Person> {
    val words = simplify(query).split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty()) return people
    return people.filter { person ->
        val text = simplify("${person.fullName} ${person.phone} ${person.email} ${person.address}")
        words.all { it in text }
    }
}

/** Ta sama osoba: to samo imię, nazwisko, data urodzenia i telefon. */
fun isDuplicate(people: List<Person>, candidate: Person): Boolean = people.any {
    it.firstName.equals(candidate.firstName, ignoreCase = true) &&
        it.lastName.equals(candidate.lastName, ignoreCase = true) &&
        it.birthDate == candidate.birthDate &&
        it.phone.removePrefix("+48") == candidate.phone.removePrefix("+48")
}

private fun simplify(text: String): String =
    Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("""\p{M}+"""), "")
        .replace('ł', 'l')
