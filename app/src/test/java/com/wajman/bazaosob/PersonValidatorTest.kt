package com.wajman.bazaosob

import com.wajman.bazaosob.domain.Field
import com.wajman.bazaosob.domain.PersonForm
import com.wajman.bazaosob.domain.PersonValidator
import com.wajman.bazaosob.domain.ValidationResult
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonValidatorTest {

    private val today = LocalDate.of(2026, 12, 30)
    private val valid = PersonForm(
        firstName = "Jan",
        lastName = "Kowalski",
        birthDate = "15.03.1998",
        phone = "600 100 200",
        email = "jan.kowalski@example.com",
        address = "ul. Długa 5, 50-001 Wrocław",
    )

    private fun errors(form: PersonForm): Set<Field> =
        when (val result = PersonValidator.validate(form, today)) {
            is ValidationResult.Valid -> emptySet()
            is ValidationResult.Invalid -> result.errors.keys
        }

    @Test
    fun poprawneDaneSaZapisywaneBezZbednychSpacji() {
        val form = valid.copy(firstName = "  Jan ", address = " ul. Długa   5 ")
        val person = (PersonValidator.validate(form, today) as ValidationResult.Valid).person
        assertEquals("Jan", person.firstName)
        assertEquals("ul. Długa 5", person.address)
        assertEquals("600100200", person.phone)
        assertEquals(LocalDate.of(1998, 3, 15), person.birthDate)
    }

    @Test
    fun pustyFormularzMaBladWKazdymPolu() {
        assertEquals(Field.entries.toSet(), errors(PersonForm()))
        assertEquals(Field.entries.toSet(), errors(PersonForm(" ", " ", " ", " ", " ", " ")))
    }

    @Test
    fun imionaZPolskimiZnakamiIMyslnikiemSaPoprawne() {
        listOf("Łucja", "Anna Maria", "Żółć-Źrebak", "O'Connor", "D’Arc", "J. R. Nowak", "Jan Jr.").forEach {
            assertEquals(it, emptySet<Field>(), errors(valid.copy(lastName = it)))
        }
    }

    @Test
    fun imionaZCyframiISymbolamiSaOdrzucane() {
        listOf("Jan3", "123", "-Jan", "Jan-", "Jan@", "😀", "<b>Jan</b>", "a".repeat(51)).forEach {
            assertEquals(it, setOf(Field.FIRST_NAME), errors(valid.copy(firstName = it)))
        }
    }

    @Test
    fun datyWRoznychZapisach() {
        val expected = LocalDate.of(2000, 2, 1)
        listOf("01.02.2000", "1.2.2000", "1-2-2000", "1/2/2000", "01022000", " 01.02.2000 ").forEach {
            assertEquals(it, expected, PersonValidator.parseDate(it))
        }
    }

    @Test
    fun nieistniejaceDatySaOdrzucane() {
        listOf("30.02.2000", "29.02.2023", "32.01.2000", "01.13.2000", "2000", "abc", "1.2.99", "1.2.3.2000").forEach {
            assertNull(it, PersonValidator.parseDate(it))
        }
    }

    @Test
    fun rokPrzestepnyJestObslugiwany() {
        assertEquals(LocalDate.of(2024, 2, 29), PersonValidator.parseDate("29.02.2024"))
    }

    @Test
    fun graniceDatyUrodzenia() {
        assertTrue(errors(valid.copy(birthDate = "30.12.2026")).isEmpty())
        assertEquals(setOf(Field.BIRTH_DATE), errors(valid.copy(birthDate = "31.12.2026")))
        assertTrue(errors(valid.copy(birthDate = "30.12.1896")).isEmpty())
        assertEquals(setOf(Field.BIRTH_DATE), errors(valid.copy(birthDate = "29.12.1896")))
    }

    @Test
    fun numeryTelefonu() {
        assertEquals("600100200", PersonValidator.normalizePhone("600-100-200"))
        assertEquals("+48600100200", PersonValidator.normalizePhone("+48 600 100 200"))
        assertEquals("+48600100200", PersonValidator.normalizePhone("0048600100200"))
        assertEquals("+4915112345678", PersonValidator.normalizePhone("+49 151 12345678"))
        listOf("12345678", "6001002003", "+48 60010020", "+48 6001002000", "abcdefghi", "+", "600 100 20a").forEach {
            assertNull(it, PersonValidator.normalizePhone(it))
        }
    }

    @Test
    fun adresyEmail() {
        listOf("a@b.pl", "jan.kowalski+test@sub.example.com").forEach {
            assertTrue(it, errors(valid.copy(email = it)).isEmpty())
        }
        listOf("jan", "jan@", "@example.com", "jan@example", "jan kowalski@example.com", "jan@@example.com", "jan..k@example.com", "jan@-a.pl").forEach {
            assertEquals(it, setOf(Field.EMAIL), errors(valid.copy(email = it)))
        }
    }

    @Test
    fun adresZamieszkania() {
        listOf("12", "12345", "a".repeat(201)).forEach {
            assertEquals(it, setOf(Field.ADDRESS), errors(valid.copy(address = it)))
        }
    }
}
