package com.wajman.bazaosob.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wajman.bazaosob.domain.Field
import com.wajman.bazaosob.domain.Person
import com.wajman.bazaosob.domain.PersonForm
import com.wajman.bazaosob.domain.PersonValidator
import com.wajman.bazaosob.domain.ValidationResult
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow

private val FormSaver = listSaver<PersonForm, String>(
    save = { listOf(it.firstName, it.lastName, it.birthDate, it.phone, it.email, it.address) },
    restore = { PersonForm(it[0], it[1], it[2], it[3], it[4], it[5]) },
)

@Composable
fun AddPersonScreen(
    saving: Boolean,
    saved: Flow<Unit>,
    backHandler: BackHandlerHolder,
    onSave: (Person) -> Unit,
    onLeave: () -> Unit,
    onSaved: () -> Unit,
) {
    // rememberSaveable: obrót ekranu i zmiana zakładki nie kasują wpisanych danych.
    var form by rememberSaveable(stateSaver = FormSaver) { mutableStateOf(PersonForm()) }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    val errors = if (showErrors) {
        (PersonValidator.validate(form) as? ValidationResult.Invalid)?.errors.orEmpty()
    } else {
        emptyMap()
    }

    LaunchedEffect(saved) { saved.collect { onSaved() } }

    val handleBack: () -> Unit = { if (form.isEmpty) onLeave() else askDiscard = true }
    DisposableEffect(backHandler) {
        backHandler.onBack = handleBack
        onDispose { if (backHandler.onBack === handleBack) backHandler.onBack = null }
    }
    BackHandler(onBack = handleBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FormField(
            label = "Imię",
            tag = "field_first_name",
            value = form.firstName,
            error = errors[Field.FIRST_NAME],
            keyboard = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            onChange = { form = form.copy(firstName = it) },
        )
        FormField(
            label = "Nazwisko",
            tag = "field_last_name",
            value = form.lastName,
            error = errors[Field.LAST_NAME],
            keyboard = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
            ),
            onChange = { form = form.copy(lastName = it) },
        )
        FormField(
            label = "Data urodzenia",
            tag = "field_birth_date",
            value = form.birthDate,
            error = errors[Field.BIRTH_DATE],
            hint = "DD.MM.RRRR",
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            onChange = { form = form.copy(birthDate = it) },
            trailingIcon = {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        showDatePicker = true
                    },
                    modifier = Modifier.testTag("open_calendar"),
                ) {
                    Icon(Icons.Filled.DateRange, contentDescription = "Wybierz datę z kalendarza")
                }
            },
        )
        FormField(
            label = "Numer telefonu",
            tag = "field_phone",
            value = form.phone,
            error = errors[Field.PHONE],
            hint = "9 cyfr albo z kierunkowym, np. +48",
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            onChange = { form = form.copy(phone = it) },
        )
        FormField(
            label = "E-mail",
            tag = "field_email",
            value = form.email,
            error = errors[Field.EMAIL],
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            onChange = { form = form.copy(email = it) },
        )
        FormField(
            label = "Adres",
            tag = "field_address",
            value = form.address,
            error = errors[Field.ADDRESS],
            hint = "Ulica, numer, kod i miasto",
            singleLine = false,
            keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            onChange = { form = form.copy(address = it) },
        )
        Button(
            onClick = {
                focusManager.clearFocus()
                when (val result = PersonValidator.validate(form)) {
                    is ValidationResult.Valid -> onSave(result.person)
                    is ValidationResult.Invalid -> showErrors = true
                }
            },
            enabled = !saving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .heightIn(min = 56.dp)
                .testTag("save_button"),
        ) {
            Text(if (saving) "Zapisywanie…" else "Zapisz")
        }
    }

    if (showDatePicker) {
        BirthDatePicker(
            initial = PersonValidator.parseDate(form.birthDate),
            onPick = {
                form = form.copy(birthDate = PersonValidator.formatDate(it))
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }

    if (askDiscard) {
        AlertDialog(
            onDismissRequest = { askDiscard = false },
            modifier = Modifier.exposeTestTags(),
            title = { Text("Porzucić wpisane dane?") },
            text = { Text("Osoba nie została jeszcze zapisana.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        askDiscard = false
                        onLeave()
                    },
                    modifier = Modifier.testTag("confirm_discard"),
                ) { Text("Porzuć") }
            },
            dismissButton = {
                TextButton(onClick = { askDiscard = false }) { Text("Wróć do edycji") }
            },
        )
    }
}

@Composable
private fun FormField(
    label: String,
    tag: String,
    value: String,
    error: String?,
    keyboard: KeyboardOptions,
    onChange: (String) -> Unit,
    hint: String? = null,
    singleLine: Boolean = true,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val helper = error ?: hint
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = helper?.let { text -> { Text(text) } },
        trailingIcon = trailingIcon,
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4,
        keyboardOptions = keyboard,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDatePicker(
    initial: LocalDate?,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = LocalDate.now()
    val firstYear = today.year - PersonValidator.MAX_AGE_YEARS.toInt()
    val start = initial?.takeIf { it.year >= firstYear && !it.isAfter(today) }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = start?.toUtcMillis(),
        initialDisplayedMonthMillis = (start ?: today.minusYears(25)).toUtcMillis(),
        yearRange = firstYear..today.year,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis <= today.toUtcMillis()
            override fun isSelectableYear(year: Int) = year <= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                enabled = state.selectedDateMillis != null,
                onClick = {
                    state.selectedDateMillis?.let {
                        onPick(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                },
            ) { Text("Wybierz") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Anuluj") } },
    ) {
        DatePicker(state = state)
    }
}

private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
