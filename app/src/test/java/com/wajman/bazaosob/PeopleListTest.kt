package com.wajman.bazaosob

import com.wajman.bazaosob.domain.Person
import com.wajman.bazaosob.domain.filterPeople
import com.wajman.bazaosob.domain.isDuplicate
import com.wajman.bazaosob.domain.sortPeople
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PeopleListTest {

    private fun person(id: Long, first: String, last: String, phone: String = "600100200") = Person(
        id = id,
        firstName = first,
        lastName = last,
        birthDate = LocalDate.of(1998, 3, 15),
        phone = phone,
        email = "test@example.com",
        address = "ul. Długa 5, Wrocław",
    )

    private val people = listOf(
        person(1, "Jan", "Żak"),
        person(2, "Zofia", "Łukasik"),
        person(3, "Adam", "Lis"),
        person(4, "Beata", "Mazur"),
        person(5, "Anna", "Łukasik"),
    )

    @Test
    fun sortowanieWedlugPolskiegoAlfabetu() {
        assertEquals(listOf(3L, 5L, 2L, 4L, 1L), sortPeople(people).map { it.id })
    }

    @Test
    fun szukanieBezPolskichZnakowIWielkosciLiter() {
        assertEquals(listOf(2L, 5L), filterPeople(people, "lukasik").map { it.id })
        assertEquals(listOf(1L), filterPeople(people, " ŻAK jan ").map { it.id })
        assertEquals(5, filterPeople(people, "  ").size)
        assertTrue(filterPeople(people, "nie ma").isEmpty())
    }

    @Test
    fun wykrywanieDuplikatow() {
        assertTrue(isDuplicate(people, person(0, "jan", "żak", "+48600100200")))
        assertFalse(isDuplicate(people, person(0, "Jan", "Żak", "700100200")))
        assertFalse(isDuplicate(emptyList(), person(0, "Jan", "Żak")))
    }
}
