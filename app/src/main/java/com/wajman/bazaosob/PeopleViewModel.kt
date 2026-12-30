package com.wajman.bazaosob

import android.app.Application
import android.database.SQLException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wajman.bazaosob.data.PersonDatabase
import com.wajman.bazaosob.domain.Person
import com.wajman.bazaosob.domain.isDuplicate
import com.wajman.bazaosob.domain.sortPeople
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PeopleViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PersonDatabase(application)

    /** null oznacza, że dane jeszcze się wczytują. */
    private val _people = MutableStateFlow<List<Person>?>(null)
    val people: StateFlow<List<Person>?> = _people.asStateFlow()

    private val _saving = MutableStateFlow(false)
    val saving: StateFlow<Boolean> = _saving.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    private val _saved = Channel<Unit>(Channel.CONFLATED)
    val saved = _saved.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                _people.value = loadPeople()
            } catch (_: SQLException) {
                _people.value = emptyList()
                _messages.send("Nie udało się wczytać danych")
            }
        }
    }

    fun add(person: Person) {
        // Szybkie podwójne kliknięcie „Zapisz” nie doda osoby dwa razy.
        if (_saving.value) return
        _saving.value = true
        viewModelScope.launch {
            try {
                val current = loadPeople()
                if (isDuplicate(current, person)) {
                    _messages.send("Taka osoba już jest na liście")
                } else {
                    withContext(Dispatchers.IO) { database.insert(person) }
                    _people.value = loadPeople()
                    _saved.send(Unit)
                    _messages.send("Dodano: ${person.fullName}")
                }
            } catch (_: SQLException) {
                _messages.send("Nie udało się zapisać osoby")
            } finally {
                _saving.value = false
            }
        }
    }

    fun delete(person: Person) {
        viewModelScope.launch {
            try {
                val deleted = withContext(Dispatchers.IO) { database.delete(person.id) }
                _people.value = loadPeople()
                if (deleted) _messages.send("Usunięto: ${person.fullName}")
            } catch (_: SQLException) {
                _messages.send("Nie udało się usunąć osoby")
            }
        }
    }

    private suspend fun loadPeople(): List<Person> =
        withContext(Dispatchers.IO) { sortPeople(database.getAll()) }

    override fun onCleared() {
        database.close()
    }
}
