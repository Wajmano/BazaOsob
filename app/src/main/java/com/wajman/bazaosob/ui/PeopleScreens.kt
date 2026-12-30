package com.wajman.bazaosob.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wajman.bazaosob.domain.Person
import com.wajman.bazaosob.domain.PersonValidator
import com.wajman.bazaosob.domain.filterPeople

@Composable
fun PeopleListScreen(people: List<Person>?, onAdd: () -> Unit) {
    SearchablePeople(
        people = people,
        emptyAction = {
            Button(onClick = onAdd, modifier = Modifier.testTag("empty_add")) { Text("Dodaj osobę") }
        },
    ) { person ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("person_${person.id}"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(person.fullName, style = MaterialTheme.typography.titleMedium)
                Detail("Data urodzenia", PersonValidator.formatDate(person.birthDate))
                Detail("Telefon", person.phone)
                Detail("E-mail", person.email)
                Detail("Adres", person.address)
            }
        }
    }
}

@Composable
fun DeletePersonScreen(people: List<Person>?, onDelete: (Person) -> Unit) {
    var selectedId by rememberSaveable { mutableStateOf<Long?>(null) }
    val selected = people?.find { it.id == selectedId }

    SearchablePeople(people = people) { person ->
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(person.fullName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "ur. ${PersonValidator.formatDate(person.birthDate)}, tel. ${person.phone}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                IconButton(
                    onClick = { selectedId = person.id },
                    modifier = Modifier.testTag("delete_${person.id}"),
                ) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Usuń: ${person.fullName}",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    if (selected != null) {
        AlertDialog(
            onDismissRequest = { selectedId = null },
            modifier = Modifier.exposeTestTags(),
            title = { Text("Usunąć osobę?") },
            text = { Text("${selected.fullName} zniknie z bazy. Tego nie da się cofnąć.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedId = null
                        onDelete(selected)
                    },
                    modifier = Modifier.testTag("confirm_delete"),
                ) { Text("Usuń", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { selectedId = null }) { Text("Anuluj") }
            },
        )
    }
}

/** Wspólna część listy i usuwania: wczytywanie, pusta baza, wyszukiwarka, wyniki. */
@Composable
private fun SearchablePeople(
    people: List<Person>?,
    emptyAction: @Composable () -> Unit = {},
    row: @Composable (Person) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }

    if (people == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    if (people.isEmpty()) {
        Message("Nie ma jeszcze żadnych osób", emptyAction)
        return
    }

    val visible = filterPeople(people, query)
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Szukaj") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Wyczyść wyszukiwanie")
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("search"),
        )
        if (visible.isEmpty()) {
            Message("Brak wyników dla „${query.trim()}”")
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("people_list"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(visible, key = { it.id }) { person -> row(person) }
            }
        }
    }
}

@Composable
private fun Message(text: String, action: @Composable () -> Unit = {}) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.testTag("empty_message"),
        )
        action()
    }
}

@Composable
private fun Detail(label: String, value: String) {
    Text("$label: $value", style = MaterialTheme.typography.bodyMedium)
}
